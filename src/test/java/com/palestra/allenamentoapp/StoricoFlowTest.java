package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.model.ExerciseLog;
import com.palestra.allenamentoapp.support.ApiDiTest;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di integrazione dello storico degli esercizi.
 */
class StoricoFlowTest extends TestDiIntegrazione {

  String token;
  long schedaId;
  long esercizioId;

  @BeforeEach
  void preparaEsercizio() throws Exception {
    token = api.nuovoUtente();
    schedaId = api.scheda(token, "Forza");
    esercizioId = api.primoEsercizio(token);
  }

  JsonNode salva(String tokenUtente, long id, List<Map<String, Object>> serie, int stato) throws Exception {
    return api.call(tokenUtente, "PUT", "/exercises/" + id, ApiDiTest.modificaEsercizio("Squat", serie), stato);
  }

  JsonNode storico() throws Exception {
    return api.call(token, "GET", "/exercises/" + esercizioId + "/history", null, 200);
  }

  @Test
  void aNewExerciseHasNoHistory() throws Exception {
    assertThat(storico().size()).isZero();
  }

  @Test
  void savesOfTheSameDayUpdateOneSession() throws Exception {
    salva(token, esercizioId, List.of(ApiDiTest.serie(5, 60)), 200);
    salva(token, esercizioId, List.of(ApiDiTest.serie(6, 62.5), ApiDiTest.serie(4, 65)), 200);

    JsonNode sessioni = storico();
    assertThat(sessioni.size()).isEqualTo(1);
    JsonNode oggi = sessioni.get(0);
    assertThat(oggi.get("date").asText()).isEqualTo(ExerciseLog.oggi().toString());
    assertThat(oggi.get("sets").size()).isEqualTo(2);
    assertThat(oggi.get("sets").get(0).get("reps").asInt()).isEqualTo(6);
    assertThat(oggi.get("sets").get(0).get("weight").decimalValue()).isEqualByComparingTo("62.5");
    assertThat(oggi.get("sets").get(1).get("weight").decimalValue()).isEqualByComparingTo("65");
  }

  @Test
  void historyOfAnotherUserIsNotFound() throws Exception {
    String altro = api.nuovoUtente();
    api.call(altro, "GET", "/exercises/" + esercizioId + "/history", null, 404);
    salva(altro, esercizioId, List.of(ApiDiTest.serie(5, 60)), 404);
    api.call(null, "GET", "/exercises/" + esercizioId + "/history", null, 401);
  }

  @Test
  void deletingTheExerciseDeletesItsHistory() throws Exception {
    salva(token, esercizioId, List.of(ApiDiTest.serie(5, 60)), 200);
    api.call(token, "DELETE", "/exercises/" + esercizioId, null, 204);
    api.call(token, "GET", "/exercises/" + esercizioId + "/history", null, 404);
  }

  @Test
  void replacingAnImportedCopyStartsAnEmptyHistory() throws Exception {
    long postId = api.pubblica(token, schedaId);
    String lettore = api.nuovoUtente();
    JsonNode copia = api.call(lettore, "POST", "/posts/" + postId + "/import", null, 201);
    long esercizioCopia = copia.get("days").get(0).get("exercises").get(0).get("id").asLong();
    salva(lettore, esercizioCopia, List.of(ApiDiTest.serie(5, 80)), 200);

    JsonNode sostituita = api.call(lettore, "POST", "/posts/" + postId + "/import?replace=" + copia.get("id").asLong(), null, 200);
    long nuovoEsercizio = sostituita.get("days").get(0).get("exercises").get(0).get("id").asLong();
    assertThat(api.call(lettore, "GET", "/exercises/" + nuovoEsercizio + "/history", null, 200).size()).isZero();
  }

  @Test
  void deletingThePlanDeletesTheHistoryOfItsExercises() throws Exception {
    salva(token, esercizioId, List.of(ApiDiTest.serie(5, 60)), 200);
    api.call(token, "DELETE", "/plans/" + schedaId, null, 204);
    api.call(token, "GET", "/exercises/" + esercizioId + "/history", null, 404);
  }
}
