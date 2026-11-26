package com.palestra.allenamentoapp;

import static com.palestra.allenamentoapp.support.ApiDiTest.PASSWORD;
import static com.palestra.allenamentoapp.support.ApiDiTest.nomeCasuale;
import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.repository.AppUserRepository;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Test di integrazione di registrazione, accesso e token.
 */
class AuthFlowTest extends TestDiIntegrazione {

  @Autowired AppUserRepository userRepo;


  JsonNode registra(String username, String email, String password, int statusAtteso) throws Exception {
    return api.call(null, "POST", "/auth/register",
        Map.of("username", username, "email", email, "password", password), statusAtteso);
  }

  @Test
  void registerLoginAndMe() throws Exception {
    String nome = nomeCasuale();

    // Username ed email vengono salvati in minuscolo
    JsonNode registrato = registra(nome.toUpperCase(), nome.toUpperCase() + "@Example.com", PASSWORD, 201);
    assertThat(registrato.get("token").asText()).isNotBlank();
    assertThat(registrato.at("/user/username").asText()).isEqualTo(nome);
    assertThat(registrato.at("/user/email").asText()).isEqualTo(nome + "@example.com");
    // La password non viene mai restituita, nemmeno cifrata
    assertThat(registrato.toString()).doesNotContain(PASSWORD).doesNotContain("password");

    String hash = userRepo.findByEmail(nome + "@example.com").orElseThrow().getPasswordHash();
    assertThat(hash).startsWith("$2").isNotEqualTo(PASSWORD);

    String token = api.accedi(nome.toUpperCase() + "@example.com", PASSWORD, 200).get("token").asText();
    assertThat(api.call(token, "GET", "/auth/me", null, 200).get("username").asText()).isEqualTo(nome);
  }

  @Test
  void wrongCredentialsAreRejected() throws Exception {
    String nome = nomeCasuale();
    api.registra(nome);

    // Stesso messaggio per password sbagliata ed email sconosciuta
    JsonNode sbagliata = api.accedi(nome + "@example.com", "un-altra-password", 401);
    JsonNode sconosciuta = api.accedi("nessuno-" + nome + "@example.com", PASSWORD, 401);
    assertThat(sbagliata.get("message").asText()).isEqualTo("Email o password non corretti.");
    assertThat(sconosciuta.get("message").asText()).isEqualTo(sbagliata.get("message").asText());
  }

  @Test
  void duplicatesAreRejected() throws Exception {
    String nome = nomeCasuale();
    api.registra(nome);

    JsonNode username = registra(nome.toUpperCase(), "altra-" + nome + "@example.com", PASSWORD, 409);
    assertThat(username.get("message").asText()).isEqualTo("Username già in uso.");

    JsonNode email = registra(nomeCasuale(), nome.toUpperCase() + "@EXAMPLE.COM", PASSWORD, 409);
    assertThat(email.get("message").asText()).isEqualTo("Email già registrata.");
  }

  @Test
  void invalidRegistrationsAreRejected() throws Exception {
    String nome = nomeCasuale();
    registra("ab", nome + "@example.com", PASSWORD, 400);
    registra("con spazio", nome + "@example.com", PASSWORD, 400);
    registra(nome, "non-una-email", PASSWORD, 400);
    registra(nome, nome + "@example.com", "corta", 400);
    assertThat(userRepo.findByUsername(nome)).isEmpty();
  }

  @Test
  void missingOrInvalidTokensAreRejected() throws Exception {
    api.call(null, "GET", "/auth/me", null, 401);
    api.call("non-un-token", "GET", "/plans", null, 401);

    // Un token valido con un carattere della firma cambiato non viene accettato
    String token = api.nuovoUtente();
    char ultimo = token.charAt(token.length() - 1);
    String manomesso = token.substring(0, token.length() - 1) + (ultimo == 'A' ? 'B' : 'A');
    api.call(manomesso, "GET", "/plans", null, 401);
  }

  @Test
  void passwordCanBeResetWithTheEmail() throws Exception {
    String nome = nomeCasuale();
    api.registra(nome);
    String email = nome + "@example.com";
    String nuova = "nuova-password-123";

    // Funziona senza token, anche con l'email in maiuscolo
    api.call(null, "POST", "/auth/reset-password", Map.of("email", email.toUpperCase(), "password", nuova), 204);

    api.accedi(email, PASSWORD, 401);
    api.accedi(email, nuova, 200);
  }

  @Test
  void invalidPasswordResetsAreRejected() throws Exception {
    String nome = nomeCasuale();
    api.registra(nome);
    String email = nome + "@example.com";

    JsonNode sconosciuta = api.call(null, "POST", "/auth/reset-password",
        Map.of("email", nomeCasuale() + "@example.com", "password", "nuova-password-123"), 404);
    assertThat(sconosciuta.get("message").asText()).isEqualTo("Nessun account con questa email.");
    JsonNode uguale = api.call(null, "POST", "/auth/reset-password", Map.of("email", email, "password", PASSWORD), 400);
    assertThat(uguale.get("message").asText()).isEqualTo("La nuova password non può essere uguale a quella attuale.");
    api.call(null, "POST", "/auth/reset-password", Map.of("email", email, "password", "corta"), 400);
    api.call(null, "POST", "/auth/reset-password", Map.of("email", "non-una-email", "password", "nuova-password-123"), 400);
  }
}
