package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.support.ApiDiTest;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di integrazione della gestione dell'account: username, email, password ed eliminazione.
 */
class AccountFlowTest extends TestDiIntegrazione {

  String nome;
  String token;

  @BeforeEach
  void preparaUtente() throws Exception {
    nome = ApiDiTest.nomeCasuale();
    token = api.token(nome);
  }

  JsonNode modifica(String username, String email, int stato) throws Exception {
    return api.call(token, "PUT", "/account", Map.of("username", username, "email", email), stato);
  }

  @Test
  void usernameAndEmailCanBeChanged() throws Exception {
    String nuovo = ApiDiTest.nomeCasuale();

    JsonNode utente = modifica(nuovo.toUpperCase(), nuovo + "@Example.com", 200);
    assertThat(utente.get("username").asText()).isEqualTo(nuovo);
    assertThat(utente.get("email").asText()).isEqualTo(nuovo + "@example.com");
    assertThat(api.call(token, "GET", "/auth/me", null, 200).get("username").asText()).isEqualTo(nuovo);
    api.accedi(nuovo + "@example.com", ApiDiTest.PASSWORD, 200);
    api.accedi(nome + "@example.com", ApiDiTest.PASSWORD, 401);
  }

  @Test
  void usernameAndEmailOfAnotherUserAreRejected() throws Exception {
    String altro = ApiDiTest.nomeCasuale();
    api.registra(altro);

    assertThat(modifica(altro, nome + "@example.com", 409).get("message").asText()).isEqualTo("Username già in uso.");
    assertThat(modifica(nome, altro + "@example.com", 409).get("message").asText()).isEqualTo("Email già registrata.");
    // I propri valori attuali restano liberi
    modifica(nome, nome + "@example.com", 200);
    modifica("ab", nome + "@example.com", 400);
    modifica(nome, "non-una-email", 400);
    api.call(null, "PUT", "/account", Map.of("username", nome, "email", nome + "@example.com"), 401);
  }

  @Test
  void importedCopiesShowTheNewUsername() throws Exception {
    long postId = api.nuovoPost(token, "Forza");
    String lettore = api.nuovoUtente();
    api.call(lettore, "POST", "/posts/" + postId + "/import", null, 201);

    String nuovo = ApiDiTest.nomeCasuale();
    modifica(nuovo, nome + "@example.com", 200);

    assertThat(api.call(lettore, "GET", "/plans", null, 200).get(0).get("importedFrom").asText()).isEqualTo(nuovo);
    assertThat(api.call(lettore, "GET", "/posts/" + postId, null, 200).get("author").asText()).isEqualTo(nuovo);
  }

  @Test
  void passwordCanBeChanged() throws Exception {
    String email = nome + "@example.com";
    api.call(token, "PUT", "/account/password", Map.of("password", "nuova-password"), 204);

    api.accedi(email, ApiDiTest.PASSWORD, 401);
    api.accedi(email, "nuova-password", 200);
    JsonNode uguale = api.call(token, "PUT", "/account/password", Map.of("password", "nuova-password"), 400);
    assertThat(uguale.get("message").asText()).isEqualTo("La nuova password non può essere uguale a quella attuale.");
    api.call(token, "PUT", "/account/password", Map.of("password", "corta"), 400);
  }

  @Test
  void deletingTheAccountRemovesItsDataAndUpdatesTheOthers() throws Exception {
    long mioPost = api.nuovoPost(token, "Forza");
    Map<String, Object> esercizio = ApiDiTest.modificaEsercizio("Squat", List.of(ApiDiTest.serie(5, 70)));
    api.call(token, "PUT", "/exercises/" + api.primoEsercizio(token), esercizio, 200);

    String altro = api.nuovoUtente();
    long suoPost = api.nuovoPost(altro, "Forza");
    api.call(token, "PUT", "/posts/" + suoPost + "/like", null, 200);
    api.call(token, "POST", "/posts/" + suoPost + "/import", null, 201);
    api.call(token, "POST", "/posts/" + suoPost + "/comments", Map.of("text", "Bella"), 201);
    api.call(altro, "PUT", "/posts/" + mioPost + "/like", null, 200);
    api.call(altro, "POST", "/posts/" + mioPost + "/import", null, 201);
    String nomeAltro = api.call(altro, "GET", "/auth/me", null, 200).get("username").asText();
    api.call(token, "POST", "/chat/" + nomeAltro + "/messaggi", Map.of("text", "Ciao"), 201);
    api.call(altro, "POST", "/chat/" + nome + "/messaggi", Map.of("text", "Ciao a te"), 201);

    api.call(token, "DELETE", "/account", null, 204);

    assertThat(api.call(altro, "GET", "/chat/conversazioni", null, 200)).isEmpty();

    JsonNode post = api.call(altro, "GET", "/posts/" + suoPost, null, 200);
    assertThat(post.get("likeCount").asInt()).isZero();
    assertThat(post.get("importCount").asInt()).isZero();
    assertThat(post.get("commentCount").asInt()).isZero();
    api.call(altro, "GET", "/posts/" + mioPost, null, 404);
    JsonNode copie = api.call(altro, "GET", "/plans", null, 200);
    assertThat(copie.findValuesAsText("importedFrom")).contains(nome);

    api.call(token, "GET", "/auth/me", null, 401);
    api.accedi(nome + "@example.com", ApiDiTest.PASSWORD, 401);
    // Username ed email tornano liberi
    api.registra(nome);
  }
}
