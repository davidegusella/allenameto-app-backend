package com.palestra.allenamentoapp;

import static com.palestra.allenamentoapp.support.ApiDiTest.modificaEsercizio;
import static com.palestra.allenamentoapp.support.ApiDiTest.nuovoEsercizio;
import static com.palestra.allenamentoapp.support.ApiDiTest.serie;
import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.repository.ExerciseRepository;
import com.palestra.allenamentoapp.repository.WorkoutDayRepository;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Test di integrazione di schede, giornate, esercizi e serie: creazione, modifica, ordine, accesso. */
class WorkoutFlowTest extends TestDiIntegrazione {

  @Autowired WorkoutDayRepository dayRepo;
  @Autowired ExerciseRepository exerciseRepo;


  /** Token dell'utente usato da {@code call}, nuovo per ogni test */
  String token;

  @BeforeEach
  void registraUtente() throws Exception {
    token = api.nuovoUtente();
  }

  /** Richiesta con il token dell'utente del test */
  JsonNode call(String method, String path, Object body, int statusAtteso) throws Exception {
    return api.call(token, method, path, body, statusAtteso);
  }

  JsonNode callCome(String tokenUtente, String method, String path, Object body, int statusAtteso)
      throws Exception {
    return api.call(tokenUtente, method, path, body, statusAtteso);
  }

  /** La scheda letta dall'elenco GET /plans, come fa l'app; un nodo null se non esiste più */
  JsonNode scheda(long schedaId) throws Exception {
    return api.schedaIn(token, schedaId);
  }

  /** Crea un esercizio, ne modifica serie, recupero e nota, poi elimina esercizio, giornata e scheda */
  @Test
  void exerciseKeepsTheLastValuesOfItsSets() throws Exception {
    long schedaId = api.nuovaScheda(token, "Forza");
    long giornataId = call("POST", "/plans/" + schedaId + "/days", Map.of("name", "Giorno 1"), 200).get("id").asLong();

    // Alla creazione ogni serie parte dalle ripetizioni minime e dal carico previsto
    JsonNode esercizio = call("POST", "/days/" + giornataId + "/exercises", nuovoEsercizio("Panca"), 200);
    long esercizioId = esercizio.get("id").asLong();
    assertThat(esercizio.get("name").asText()).isEqualTo("Panca");
    assertThat(esercizio.get("weightMode").asText()).isEqualTo("PER_SIDE");
    assertThat(esercizio.get("sets").size()).isEqualTo(3);
    assertThat(esercizio.at("/sets/2/number").asInt()).isEqualTo(3);
    assertThat(esercizio.at("/sets/2/reps").asInt()).isEqualTo(8);
    assertThat(esercizio.at("/sets/2/weight").asDouble()).isEqualTo(20);

    // Ultimi valori: le serie inviate sostituiscono quelle salvate (qui da 3 a 2)
    Map<String, Object> modifica =
        modificaEsercizio("Panca piana", List.of(serie(10, 22.5), serie(9, 22.5)));
    modifica.put("notes", "Nota modificata");
    JsonNode modificato = call("PUT", "/exercises/" + esercizioId, modifica, 200);
    assertThat(modificato.get("sets").size()).isEqualTo(2);
    assertThat(modificato.at("/sets/0/reps").asInt()).isEqualTo(10);
    assertThat(modificato.at("/sets/1/weight").asDouble()).isEqualTo(22.5);
    assertThat(modificato.get("restSeconds").asInt()).isEqualTo(90);
    assertThat(modificato.get("notes").asText()).isEqualTo("Nota modificata");
    // Il nome cambia, la modalità di carico no
    assertThat(modificato.get("name").asText()).isEqualTo("Panca piana");
    assertThat(modificato.get("weightMode").asText()).isEqualTo("PER_SIDE");

    // I valori salvati si ritrovano rileggendo la scheda
    assertThat(scheda(schedaId).at("/days/0/exercises/0/sets/0/reps").asInt()).isEqualTo(10);
    // La terza serie, tolta dalla lista, è stata eliminata anche dal database (orphanRemoval)
    assertThat(scheda(schedaId).at("/days/0/exercises/0/sets").size()).isEqualTo(2);

    // Eliminazioni: esercizio, giornata con un esercizio dentro, scheda
    call("DELETE", "/exercises/" + esercizioId, null, 204);
    long squatId = call("POST", "/days/" + giornataId + "/exercises", nuovoEsercizio("Squat"), 200).get("id").asLong();
    call("DELETE", "/days/" + giornataId, null, 204);
    // Eliminando la giornata, la cascata ha eliminato anche il suo esercizio
    assertThat(exerciseRepo.existsById(squatId)).isFalse();
    assertThat(dayRepo.existsById(giornataId)).isFalse();

    // Eliminando la scheda, la cascata elimina anche le sue giornate con i loro esercizi
    long giornata2Id = call("POST", "/plans/" + schedaId + "/days", Map.of("name", "Giorno 2"), 200).get("id").asLong();
    long stacco = call("POST", "/days/" + giornata2Id + "/exercises", nuovoEsercizio("Stacco"), 200).get("id").asLong();
    call("DELETE", "/plans/" + schedaId, null, 204);
    assertThat(scheda(schedaId).isNull()).isTrue();
    assertThat(dayRepo.existsById(giornata2Id)).isFalse();
    assertThat(exerciseRepo.existsById(stacco)).isFalse();
  }

  @Test
  void invalidExercisesAreRejected() throws Exception {
    long schedaId = api.nuovaScheda(token, "Validazione");
    long giornataId = call("POST", "/plans/" + schedaId + "/days", Map.of("name", "Giorno 1"), 200).get("id").asLong();

    // Il carico previsto è obbligatorio
    Map<String, Object> senzaCarico = nuovoEsercizio("Senza carico");
    senzaCarico.remove("targetWeight");
    call("POST", "/days/" + giornataId + "/exercises", senzaCarico, 400);

    // Le ripetizioni massime non possono essere minori delle minime
    Map<String, Object> ripetizioniSbagliate = nuovoEsercizio("Ripetizioni");
    ripetizioniSbagliate.put("repsMax", 5);
    call("POST", "/days/" + giornataId + "/exercises", ripetizioniSbagliate, 400);

    long esercizioId = call("POST", "/days/" + giornataId + "/exercises", nuovoEsercizio("Valido"), 200).get("id").asLong();

    // Almeno una serie, ripetizioni non negative, carico con al massimo 2 decimali
    call("PUT", "/exercises/" + esercizioId, modificaEsercizio("Valido", List.of()), 400);
    call("PUT", "/exercises/" + esercizioId, modificaEsercizio("Valido", List.of(serie(-1, 20))), 400);
    call("PUT", "/exercises/" + esercizioId, modificaEsercizio("Valido", List.of(serie(10, 20.123))), 400);
    // Il nome è obbligatorio anche in modifica
    call("PUT", "/exercises/" + esercizioId, modificaEsercizio(" ", List.of(serie(10, 20))), 400);

    // I valori non sono cambiati
    assertThat(scheda(schedaId).at("/days/0/exercises/0/sets").size()).isEqualTo(3);
  }

  /** Accesso obbligatorio, riordino di giornate ed esercizi, data di creazione delle schede */
  @Test
  void validatesSecurityAndOrdering() throws Exception {
    api.call(null, "GET", "/plans", null, 401);
    call("POST", "/plans", Map.of("name", " "), 400);

    JsonNode plan = call("POST", "/plans", Map.of("name", "Ordine"), 201);
    long schedaId = plan.get("id").asLong();
    assertThat(plan.get("createdAt").isTextual()).isTrue();

    long giornataA = call("POST", "/plans/" + schedaId + "/days", Map.of("name", "A"), 200).get("id").asLong();
    long giornataB = call("POST", "/plans/" + schedaId + "/days", Map.of("name", "B"), 200).get("id").asLong();
    call("PUT", "/plans/" + schedaId + "/day-order", Map.of("ids", List.of(giornataB, giornataA)), 200);
    assertThat(scheda(schedaId).at("/days/0/name").asText()).isEqualTo("B");
    // Un ordine con id ripetuti viene rifiutato
    call("PUT", "/plans/" + schedaId + "/day-order", Map.of("ids", List.of(giornataA, giornataA)), 400);

    long primo = call("POST", "/days/" + giornataA + "/exercises", nuovoEsercizio("Primo"), 200).get("id").asLong();
    long secondo = call("POST", "/days/" + giornataA + "/exercises", nuovoEsercizio("Secondo"), 200).get("id").asLong();
    call("PUT", "/days/" + giornataA + "/exercise-order", Map.of("ids", List.of(secondo, primo)), 200);
    JsonNode riordinata = scheda(schedaId);
    assertThat(riordinata.at("/days/1/exercises/0/name").asText()).isEqualTo("Secondo");

    // Rinominare la scheda non cambia la data di creazione
    JsonNode renamed = call("PUT", "/plans/" + schedaId, Map.of("name", "Ordine rinominata"), 200);
    assertThat(renamed.get("createdAt").asText()).isEqualTo(plan.get("createdAt").asText());

    // La singola scheda si legge solo dall'elenco GET /plans
    call("GET", "/plans/" + schedaId, null, 405);

    // Un esercizio si può solo modificare o eliminare: la GET non è ammessa
    call("GET", "/exercises/" + primo, null, 405);
  }

  /**
   * Ogni utente vede e modifica solo le proprie schede: per un altro utente
   * schede, giornate ed esercizi risultano "non trovati" (404).
   */
  @Test
  void usersSeeOnlyTheirOwnPlans() throws Exception {
    long schedaA = api.nuovaScheda(token, "Scheda di A");
    long giornataA = call("POST", "/plans/" + schedaA + "/days", Map.of("name", "Giorno 1"), 200).get("id").asLong();
    long esercizioA = call("POST", "/days/" + giornataA + "/exercises", nuovoEsercizio("Panca"), 200).get("id").asLong();

    String tokenB = api.nuovoUtente();
    // B non vede la scheda di A nel suo elenco
    assertThat(callCome(tokenB, "GET", "/plans", null, 200).size()).isZero();

    // B non può modificare, riordinare o eliminare nulla di A
    Map<String, Object> nome = Map.of("name", "Rubata");
    Map<String, Object> modifica = modificaEsercizio("X", List.of(serie(1, 1)));
    callCome(tokenB, "PUT", "/plans/" + schedaA, nome, 404);
    callCome(tokenB, "POST", "/plans/" + schedaA + "/days", nome, 404);
    callCome(tokenB, "PUT", "/plans/" + schedaA + "/day-order", Map.of("ids", List.of(giornataA)), 404);
    callCome(tokenB, "PUT", "/days/" + giornataA, nome, 404);
    callCome(tokenB, "POST", "/days/" + giornataA + "/exercises", nuovoEsercizio("Intruso"), 404);
    callCome(tokenB, "PUT", "/days/" + giornataA + "/exercise-order", Map.of("ids", List.of(esercizioA)), 404);
    callCome(tokenB, "PUT", "/exercises/" + esercizioA, modifica, 404);
    callCome(tokenB, "DELETE", "/exercises/" + esercizioA, null, 404);
    callCome(tokenB, "DELETE", "/days/" + giornataA, null, 404);
    callCome(tokenB, "DELETE", "/plans/" + schedaA, null, 404);

    // I dati di A sono rimasti intatti
    JsonNode scheda = scheda(schedaA);
    assertThat(scheda.get("name").asText()).isEqualTo("Scheda di A");
    assertThat(scheda.at("/days/0/name").asText()).isEqualTo("Giorno 1");
    assertThat(scheda.at("/days/0/exercises/0/name").asText()).isEqualTo("Panca");
  }
}
