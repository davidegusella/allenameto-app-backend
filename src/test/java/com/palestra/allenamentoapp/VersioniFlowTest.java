package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.support.ApiDiTest;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di integrazione delle versioni: copie già importate, versione nuova e sostituzione della copia.
 */
class VersioniFlowTest extends TestDiIntegrazione {

  String tokenAutore;
  String b;
  long schedaId;

  @BeforeEach
  void preparaScheda() throws Exception {
    tokenAutore = api.nuovoUtente();
    b = api.nuovoUtente();
    schedaId = api.nuovaScheda(tokenAutore, "Forza");
    long giornataId = aggiungiGiornata("Giorno 1");
    // Kg con decimali: il confronto fra scheda e post non deve dipendere da come sono scritti (22.5 o 22.50)
    Map<String, Object> panca = ApiDiTest.nuovoEsercizio("Panca");
    panca.putAll(Map.of("setCount", 2, "targetWeight", 22.5, "notes", ""));
    api.nuovoEsercizio(tokenAutore, giornataId, panca);
  }

  long aggiungiGiornata(String nome) throws Exception {
    return api.nuovaGiornata(tokenAutore, schedaId, nome);
  }

  long pubblica() throws Exception {
    return api.pubblica(tokenAutore, schedaId);
  }

  @Test
  void aNewVersionCanReplaceTheOldCopy() throws Exception {
    long primo = pubblica();
    long copiaId = api.call(b, "POST", "/posts/" + primo + "/import", null, 201).get("id").asLong();

    JsonNode visto = api.call(b, "GET", "/posts/" + primo, null, 200);
    assertThat(visto.get("myCopyPlanId").asLong()).isEqualTo(copiaId);
    assertThat(visto.get("myCopyPostId").asLong()).isEqualTo(primo);
    assertThat(api.call(api.nuovoUtente(), "GET", "/posts/" + primo, null, 200).get("myCopyPlanId").isNull()).isTrue();
    assertThat(api.schedaIn(b, copiaId).get("importedPostId").asLong()).isEqualTo(primo);
    assertThat(api.schedaIn(b, copiaId).get("newVersionPostId").isNull()).isTrue();

    // L'autore modifica la scheda e la ripubblica: per B è una versione nuova della sua copia
    api.call(tokenAutore, "PUT", "/plans/" + schedaId, Map.of("name", "Forza v2"), 200);
    aggiungiGiornata("Giorno 2");
    long secondo = pubblica();
    assertThat(api.schedaIn(b, copiaId).get("newVersionPostId").asLong()).isEqualTo(secondo);
    JsonNode nuovo = api.call(b, "GET", "/posts/" + secondo, null, 200);
    assertThat(nuovo.get("myCopyPlanId").asLong()).isEqualTo(copiaId);
    assertThat(nuovo.get("myCopyPostId").asLong()).isEqualTo(primo);
    // La copia salvata nel post non contiene i collegamenti alle versioni
    assertThat(nuovo.at("/plan/importedPostId").isNull()).isTrue();

    JsonNode sostituita = api.call(b, "POST", "/posts/" + secondo + "/import?replace=" + copiaId, null, 200);
    assertThat(sostituita.get("id").asLong()).isEqualTo(copiaId);
    assertThat(sostituita.get("name").asText()).isEqualTo("Forza v2");
    assertThat(sostituita.get("days").size()).isEqualTo(2);
    assertThat(sostituita.get("importedPostId").asLong()).isEqualTo(secondo);

    assertThat(api.call(b, "GET", "/plans", null, 200).size()).isEqualTo(1);
    assertThat(api.schedaIn(b, copiaId).get("newVersionPostId").isNull()).isTrue();
    assertThat(api.call(b, "GET", "/posts/" + secondo, null, 200).get("importCount").asInt()).isEqualTo(1);
    assertThat(api.call(b, "GET", "/posts/" + secondo, null, 200).get("myCopyPostId").asLong()).isEqualTo(secondo);
  }

  @Test
  void importingWithoutReplaceCreatesAnotherCopy() throws Exception {
    long postId = pubblica();
    long primaCopia = api.call(b, "POST", "/posts/" + postId + "/import", null, 201).get("id").asLong();
    long secondaCopia = api.call(b, "POST", "/posts/" + postId + "/import", null, 201).get("id").asLong();

    assertThat(secondaCopia).isNotEqualTo(primaCopia);
    assertThat(api.call(b, "GET", "/plans", null, 200).size()).isEqualTo(2);
    // Il post indica la copia più recente
    assertThat(api.call(b, "GET", "/posts/" + postId, null, 200).get("myCopyPlanId").asLong()).isEqualTo(secondaCopia);
  }

  @Test
  void onlyCopiesOfTheSamePlanCanBeReplaced() throws Exception {
    long postId = pubblica();
    long copiaId = api.call(b, "POST", "/posts/" + postId + "/import", null, 201).get("id").asLong();
    long schedaDiB = api.nuovaScheda(b, "Mia");

    JsonNode errore = api.call(b, "POST", "/posts/" + postId + "/import?replace=" + schedaDiB, null, 400);
    assertThat(errore.get("message").asText()).isEqualTo("Questa scheda non è una copia del post.");
    // La copia di B per un altro utente non esiste
    api.call(api.nuovoUtente(), "POST", "/posts/" + postId + "/import?replace=" + copiaId, null, 404);
    api.call(b, "POST", "/posts/999999/import?replace=" + copiaId, null, 404);
    api.call(b, "GET", "/posts/999999", null, 404);
  }

  @Test
  void anUnchangedPlanCannotBePublishedAgain() throws Exception {
    pubblica();
    JsonNode errore = api.call(tokenAutore, "POST", "/plans/" + schedaId + "/publish", null, 409);
    assertThat(errore.get("message").asText())
        .isEqualTo("Hai già pubblicato questa scheda così com'è. Modificala per pubblicare una nuova versione.");

    // Dopo una modifica la scheda si può pubblicare di nuovo, come versione nuova
    aggiungiGiornata("Giorno 2");
    pubblica();
  }

  @Test
  void anUnchangedImportedCopyCannotBePublished() throws Exception {
    long postId = pubblica();
    long copiaId = api.call(b, "POST", "/posts/" + postId + "/import", null, 201).get("id").asLong();

    JsonNode errore = api.call(b, "POST", "/plans/" + copiaId + "/publish", null, 409);
    assertThat(errore.get("message").asText()).contains("da cui l'hai importata");

    api.call(b, "PUT", "/plans/" + copiaId, Map.of("name", "Forza di B"), 200);
    api.call(b, "POST", "/plans/" + copiaId + "/publish", null, 201);
  }
}
