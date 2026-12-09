package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.dto.request.MessaggioCoachDto;
import com.palestra.allenamentoapp.exception.CoachException;
import com.palestra.allenamentoapp.service.support.ClientGemini;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Test di integrazione del Coach AI. Gemini è sostituito da un finto client: i test non usano internet
 * né la quota gratuita. Nei test il limite è di 3 domande al giorno (src/test/resources/application.properties).
 */
class CoachFlowTest extends TestDiIntegrazione {

  @MockitoBean ClientGemini gemini;

  String token;

  @BeforeEach
  void preparaUtente() throws Exception {
    token = api.nuovoUtente();
    when(gemini.rispondi(anyString(), anyList())).thenReturn("Aumenta il carico di 2,5 kg.");
  }

  static Map<String, Object> messaggio(String ruolo, String testo) {
    return Map.of("ruolo", ruolo, "testo", testo);
  }

  JsonNode chiedi(List<Map<String, Object>> messaggi, int stato) throws Exception {
    return api.call(token, "POST", "/coach", Map.of("messaggi", messaggi), stato);
  }

  @Test
  void theCoachKnowsThePlanAndTheConversation() throws Exception {
    api.scheda(token, "Forza");
    List<Map<String, Object>> conversazione = List.of(
        messaggio("utente", "Ciao"),
        messaggio("coach", "Ciao! Come posso aiutarti?"),
        messaggio("utente", "Come progredisco nello squat?"));

    JsonNode risposta = chiedi(conversazione, 200);
    assertThat(risposta.get("risposta").asText()).isEqualTo("Aumenta il carico di 2,5 kg.");

    ArgumentCaptor<String> istruzioni = ArgumentCaptor.forClass(String.class);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<MessaggioCoachDto>> messaggi = ArgumentCaptor.forClass(List.class);
    verify(gemini).rispondi(istruzioni.capture(), messaggi.capture());
    assertThat(istruzioni.getValue()).contains("\"Forza\"", "Squat: 5 ripetizioni", "kg totali", "5×60");
    assertThat(messaggi.getValue()).hasSize(3);
    assertThat(messaggi.getValue().get(1).ruolo()).isEqualTo("coach");
  }

  @Test
  void aUserWithoutPlansCanStillAsk() throws Exception {
    chiedi(List.of(messaggio("utente", "Da dove comincio?")), 200);

    ArgumentCaptor<String> istruzioni = ArgumentCaptor.forClass(String.class);
    verify(gemini).rispondi(istruzioni.capture(), anyList());
    assertThat(istruzioni.getValue()).contains("non ha ancora creato schede");
  }

  @Test
  void afterTheDailyLimitTheCoachStops() throws Exception {
    for (int i = 0; i < 3; i++) {
      chiedi(List.of(messaggio("utente", "Domanda " + i)), 200);
    }
    JsonNode errore = chiedi(List.of(messaggio("utente", "Ancora una")), 429);
    assertThat(errore.get("message").asText()).contains("limite di 3 domande");
  }

  @Test
  void aFailedAnswerDoesNotCountTowardsTheLimit() throws Exception {
    when(gemini.rispondi(anyString(), anyList())).thenThrow(CoachException.nonDisponibile());
    for (int i = 0; i < 4; i++) {
      chiedi(List.of(messaggio("utente", "Domanda " + i)), 502);
    }
  }

  @Test
  void invalidConversationsAreRejected() throws Exception {
    chiedi(List.of(), 400);
    chiedi(List.of(messaggio("utente", "Ciao"), messaggio("coach", "Ciao!")), 400);
    chiedi(List.of(messaggio("amico", "Ciao")), 400);
    chiedi(List.of(messaggio("utente", " ")), 400);
    verify(gemini, never()).rispondi(anyString(), anyList());
  }

  @Test
  void onlyLoggedUsersCanAsk() throws Exception {
    api.call(null, "POST", "/coach", Map.of("messaggi", List.of(messaggio("utente", "Ciao"))), 401);
  }
}
