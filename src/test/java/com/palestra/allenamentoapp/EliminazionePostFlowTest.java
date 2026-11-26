package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.support.ApiDiTest;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di integrazione dell'eliminazione dei post, da soli o insieme alla scheda: le copie importate restano.
 */
class EliminazionePostFlowTest extends TestDiIntegrazione {

  String autore;
  String tokenAutore;
  String b;
  long schedaId;

  @BeforeEach
  void preparaScheda() throws Exception {
    autore = ApiDiTest.nomeCasuale();
    tokenAutore = api.token(autore);
    b = api.nuovoUtente();
    schedaId = api.scheda(tokenAutore, "Forza");
  }

  void aggiungiGiornata(String nome) throws Exception {
    api.giornataConEsercizio(tokenAutore, schedaId, nome);
  }

  long pubblica() throws Exception {
    return api.pubblica(tokenAutore, schedaId);
  }

  /** @return gli id di tutti gli elenchi: "Per te" di B e le classifiche dell'autore */
  List<Long> idNegliElenchi() throws Exception {
    List<Long> id = new ArrayList<>(api.idPost(b, "/posts/per-te"));
    id.addAll(api.idPost(tokenAutore, "/posts/mine?ordine=IMPORTATE"));
    id.addAll(api.idPost(tokenAutore, "/posts/mine?ordine=PIACIUTE"));
    return id;
  }

  /** B importa il post, mette like e commenta */
  long interazioniDiB(long postId) throws Exception {
    long copiaId = api.call(b, "POST", "/posts/" + postId + "/import", null, 201).get("id").asLong();
    api.call(b, "PUT", "/posts/" + postId + "/like", null, 200);
    api.call(b, "POST", "/posts/" + postId + "/comments", Map.of("text", "Bella"), 201);
    return copiaId;
  }

  void copiaDiBRestata(long copiaId) throws Exception {
    JsonNode copie = api.call(b, "GET", "/plans", null, 200);
    assertThat(copie.size()).isEqualTo(1);
    assertThat(copie.get(0).get("id").asLong()).isEqualTo(copiaId);
    assertThat(copie.get(0).get("importedFrom").asText()).isEqualTo(autore);
  }

  @Test
  void deletingAPostKeepsTheImportedCopies() throws Exception {
    long postId = pubblica();
    long copiaId = interazioniDiB(postId);

    api.call(b, "DELETE", "/posts/" + postId, null, 404);
    api.call(tokenAutore, "DELETE", "/posts/" + postId, null, 204);

    api.call(b, "GET", "/posts/" + postId, null, 404);
    api.call(b, "GET", "/posts/" + postId + "/comments", null, 404);
    assertThat(idNegliElenchi()).doesNotContain(postId);
    copiaDiBRestata(copiaId);
    // La scheda originale dell'autore resta
    assertThat(api.call(tokenAutore, "GET", "/plans", null, 200).size()).isEqualTo(1);
  }

  @Test
  void deletingAPlanDeletesAllItsVersions() throws Exception {
    long primo = pubblica();
    long copiaId = interazioniDiB(primo);
    aggiungiGiornata("Giorno 2");
    long secondo = pubblica();
    api.call(b, "PUT", "/posts/" + secondo + "/like", null, 200);

    api.call(b, "DELETE", "/plans/" + schedaId, null, 404);
    api.call(tokenAutore, "DELETE", "/plans/" + schedaId, null, 204);

    for (long postId : List.of(primo, secondo)) {
      api.call(b, "GET", "/posts/" + postId, null, 404);
      api.call(b, "GET", "/posts/" + postId + "/comments", null, 404);
    }
    assertThat(idNegliElenchi()).doesNotContain(primo, secondo);
    copiaDiBRestata(copiaId);
    assertThat(api.call(tokenAutore, "GET", "/plans", null, 200).size()).isZero();
  }

  @Test
  void aCopyOfADeletedVersionStillSeesTheNewOne() throws Exception {
    long primo = pubblica();
    long copiaId = api.call(b, "POST", "/posts/" + primo + "/import", null, 201).get("id").asLong();
    aggiungiGiornata("Giorno 2");
    long secondo = pubblica();

    api.call(tokenAutore, "DELETE", "/posts/" + primo, null, 204);

    JsonNode copia = api.call(b, "GET", "/plans", null, 200).get(0);
    assertThat(copia.get("id").asLong()).isEqualTo(copiaId);
    assertThat(copia.get("newVersionPostId").asLong()).isEqualTo(secondo);
    assertThat(api.call(b, "GET", "/posts/" + secondo, null, 200).get("myCopyPlanId").asLong()).isEqualTo(copiaId);
    // La copia si può ancora sostituire con la versione nuova
    api.call(b, "POST", "/posts/" + secondo + "/import?replace=" + copiaId, null, 200);
  }

  @Test
  void afterDeletingTheLastVersionTheSamePlanCanBePublishedAgain() throws Exception {
    long postId = pubblica();
    api.call(tokenAutore, "POST", "/plans/" + schedaId + "/publish", null, 409);

    api.call(tokenAutore, "DELETE", "/posts/" + postId, null, 204);
    pubblica();
    api.call(tokenAutore, "DELETE", "/posts/999999", null, 404);
  }
}
