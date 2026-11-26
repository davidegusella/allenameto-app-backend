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
 * Test di integrazione della bacheca: pubblicazione, importazione, "Per te" e classifiche.
 */
class PostFlowTest extends TestDiIntegrazione {

  String autore;
  String tokenAutore;

  @BeforeEach
  void preparaAutore() throws Exception {
    autore = ApiDiTest.nomeCasuale();
    tokenAutore = api.token(autore);
  }

  /** @return l'id di una scheda dell'autore con una giornata e una Panca da 2 serie (10 × 20 e 8 × 22,5 kg) */
  long schedaConPanca(String nome) throws Exception {
    long schedaId = api.nuovaScheda(tokenAutore, nome);
    long giornataId = api.nuovaGiornata(tokenAutore, schedaId, "Giorno 1");
    long esercizioId = api.nuovoEsercizio(tokenAutore, giornataId, ApiDiTest.nuovoEsercizio("Panca"));
    Map<String, Object> modifica =
        ApiDiTest.modificaEsercizio("Panca", List.of(ApiDiTest.serie(10, 20), ApiDiTest.serie(8, 22.5)));
    modifica.putAll(Map.of("restSeconds", 120, "notes", "Scapole addotte"));
    api.call(tokenAutore, "PUT", "/exercises/" + esercizioId, modifica, 200);
    return schedaId;
  }

  long pubblica(long schedaId) throws Exception {
    return api.pubblica(tokenAutore, schedaId);
  }

  JsonNode post(String token, long postId) throws Exception {
    return api.postIn(token, "/posts/per-te", postId);
  }

  @Test
  void publishedPlanIsAFixedCopyThatOthersCanImport() throws Exception {
    long schedaId = schedaConPanca("Forza");
    long postId = pubblica(schedaId);

    String tokenLettore = api.nuovoUtente();
    JsonNode inBacheca = post(tokenLettore, postId);
    assertThat(inBacheca.get("author").asText()).isEqualTo(autore);
    assertThat(inBacheca.get("importCount").asInt()).isZero();
    assertThat(inBacheca.at("/plan/name").asText()).isEqualTo("Forza");
    assertThat(inBacheca.at("/plan/days/0/exercises/0/sets/1/weight").asDouble()).isEqualTo(22.5);

    // Le modifiche successive alla scheda originale non cambiano il post
    api.call(tokenAutore, "PUT", "/plans/" + schedaId, Map.of("name", "Forza v2"), 200);
    assertThat(post(tokenLettore, postId).at("/plan/name").asText()).isEqualTo("Forza");

    JsonNode importata = api.call(tokenLettore, "POST", "/posts/" + postId + "/import", null, 201);
    assertThat(importata.get("id").asLong()).isNotEqualTo(schedaId);
    assertThat(importata.get("importedFrom").asText()).isEqualTo(autore);
    assertThat(importata.at("/days/0/name").asText()).isEqualTo("Giorno 1");
    JsonNode panca = importata.at("/days/0/exercises/0");
    assertThat(panca.get("name").asText()).isEqualTo("Panca");
    assertThat(panca.get("weightMode").asText()).isEqualTo("PER_SIDE");
    assertThat(panca.get("restSeconds").asInt()).isEqualTo(120);
    assertThat(panca.get("notes").asText()).isEqualTo("Scapole addotte");
    assertThat(panca.at("/sets/0/reps").asInt()).isEqualTo(10);
    assertThat(panca.at("/sets/1/weight").asDouble()).isEqualTo(22.5);

    // La copia è una scheda del lettore, che può modificarla come le altre
    JsonNode schedeLettore = api.call(tokenLettore, "GET", "/plans", null, 200);
    assertThat(schedeLettore.size()).isEqualTo(1);
    api.call(tokenLettore, "PUT", "/plans/" + importata.get("id").asLong(), Map.of("name", "Mia"), 200);
    // e l'originale dell'autore non cambia
    assertThat(api.call(tokenAutore, "GET", "/plans", null, 200).get(0).get("name").asText()).isEqualTo("Forza v2");
  }

  @Test
  void rankingShowsOnlyMyPostsAndCountsEachPersonOnce() throws Exception {
    long primo = pubblica(schedaConPanca("Primo"));
    long secondo = pubblica(schedaConPanca("Secondo"));
    long maiImportato = pubblica(schedaConPanca("Mai importato"));
    List<Long> idDelTest = List.of(primo, secondo, maiImportato);

    String b = api.nuovoUtente();
    String c = api.nuovoUtente();
    api.call(b, "POST", "/posts/" + primo + "/import", null, 201);
    api.call(b, "POST", "/posts/" + primo + "/import", null, 201);
    api.call(c, "POST", "/posts/" + primo + "/import", null, 201);
    api.call(b, "POST", "/posts/" + secondo + "/import", null, 201);
    // L'autore che importa il proprio post non conta
    api.call(tokenAutore, "POST", "/posts/" + secondo + "/import", null, 201);

    assertThat(post(b, primo).get("importCount").asInt()).isEqualTo(2);
    assertThat(post(b, secondo).get("importCount").asInt()).isEqualTo(1);
    // La classifica contiene solo i post dell'autore, anche quelli mai importati
    assertThat(api.idPostTra(tokenAutore, "/posts/mine?ordine=IMPORTATE", idDelTest)).containsExactly(primo, secondo, maiImportato);
    assertThat(api.idPostTra(tokenAutore, "/posts/mine", idDelTest)).containsExactly(primo, secondo, maiImportato);
    assertThat(api.idPostTra(b, "/posts/mine?ordine=IMPORTATE", idDelTest)).isEmpty();
  }

  @Test
  void perTeShowsOnlyOthersPostsNewestFirst() throws Exception {
    long primo = pubblica(schedaConPanca("Primo"));
    long secondo = pubblica(schedaConPanca("Secondo"));
    List<Long> idDelTest = List.of(primo, secondo);

    assertThat(api.idPostTra(api.nuovoUtente(), "/posts/per-te", idDelTest)).containsExactly(secondo, primo);
    assertThat(api.idPostTra(tokenAutore, "/posts/per-te", idDelTest)).isEmpty();
  }

  @Test
  void invalidRequestsAreRejected() throws Exception {
    long schedaId = schedaConPanca("Mia");
    String altro = api.nuovoUtente();

    api.call(altro, "POST", "/plans/" + schedaId + "/publish", null, 404);

    // Senza esercizi la scheda non si pubblica, anche se ha delle giornate
    long vuota = api.nuovaScheda(tokenAutore, "Vuota");
    JsonNode errore = api.call(tokenAutore, "POST", "/plans/" + vuota + "/publish", null, 400);
    assertThat(errore.get("message").asText()).isEqualTo("Aggiungi almeno un esercizio prima di pubblicare.");
    api.nuovaGiornata(tokenAutore, vuota, "Giorno 1");
    api.call(tokenAutore, "POST", "/plans/" + vuota + "/publish", null, 400);

    api.call(altro, "POST", "/posts/999999/import", null, 404);
    api.call(altro, "GET", "/posts/mine?ordine=boh", null, 400);
    api.call(null, "GET", "/posts/per-te", null, 401);
    api.call(null, "GET", "/posts/mine", null, 401);
  }
}
