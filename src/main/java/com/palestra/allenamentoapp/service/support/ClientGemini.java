package com.palestra.allenamentoapp.service.support;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.palestra.allenamentoapp.dto.request.MessaggioCoachDto;
import com.palestra.allenamentoapp.exception.CoachException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Client dell'API generateContent di Google Gemini, usata dal Coach AI.
 * La chiave resta sul server (app.gemini.api-key): l'app non parla mai direttamente con Google.
 */
@Component
public class ClientGemini {

  private static final Logger log = LoggerFactory.getLogger(ClientGemini.class);
  private static final String INDIRIZZO = "https://generativelanguage.googleapis.com/v1beta";

  private final RestClient client;
  private final String chiave;
  private final String modello;

  public ClientGemini(
      RestClient.Builder builder,
      @Value("${app.gemini.api-key:}") String chiave,
      @Value("${app.gemini.model:gemini-3.5-flash-lite}") String modello) {
    // Una risposta di Gemini richiede di solito pochi secondi; oltre 40 lascio perdere
    SimpleClientHttpRequestFactory connessione = new SimpleClientHttpRequestFactory();
    connessione.setConnectTimeout(Duration.ofSeconds(10));
    connessione.setReadTimeout(Duration.ofSeconds(40));
    this.client = builder.baseUrl(INDIRIZZO).requestFactory(connessione).build();
    this.chiave = chiave.trim();
    this.modello = modello.trim();
  }

  /**
   * Chiedo a Gemini la prossima risposta della conversazione.
   *
   * @param istruzioni prompt di sistema: chi è il coach e i dati dell'utente
   * @param messaggi conversazione dalla più vecchia; l'ultimo è la domanda dell'utente
   * @return il testo della risposta
   * @throws CoachException se la chiave manca, Gemini non risponde o la quota gratuita è finita
   */
  public String rispondi(String istruzioni, List<MessaggioCoachDto> messaggi) {
    if (chiave.isEmpty()) {
      throw CoachException.nonConfigurato();
    }

    List<Contenuto> conversazione = new ArrayList<>();
    for (MessaggioCoachDto messaggio : messaggi) {
      conversazione.add(Contenuto.di(ruoloGemini(messaggio.ruolo()), messaggio.testo()));
    }
    Richiesta richiesta = new Richiesta(Contenuto.di(null, istruzioni), conversazione);

    Risposta risposta;
    try {
      risposta = client.post()
          .uri("/models/{modello}:generateContent", modello)
          .header("x-goog-api-key", chiave)
          .contentType(MediaType.APPLICATION_JSON)
          .body(richiesta)
          .retrieve()
          .body(Risposta.class);
    } catch (RestClientResponseException e) {
      if (e.getStatusCode().value() == HttpStatus.TOO_MANY_REQUESTS.value()) {
        throw CoachException.quotaEsaurita();
      }
      // Per esempio chiave non valida (400/403) o modello inesistente (404): il dettaglio serve solo nel log
      log.error("Gemini ha risposto {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
      throw CoachException.nonDisponibile();
    } catch (RestClientException e) {
      log.error("Gemini non raggiungibile", e);
      throw CoachException.nonDisponibile();
    }

    return testoDi(risposta);
  }

  /** Gemini chiama "user" chi scrive e "model" chi risponde */
  private static String ruoloGemini(String ruolo) {
    if (MessaggioCoachDto.COACH.equals(ruolo)) {
      return "model";
    }
    return "user";
  }

  /** Unisco le parti di testo della prima risposta proposta */
  private static String testoDi(Risposta risposta) {
    if (risposta == null || risposta.candidates() == null || risposta.candidates().isEmpty()) {
      throw CoachException.rispostaVuota();
    }
    Contenuto contenuto = risposta.candidates().get(0).content();
    if (contenuto == null || contenuto.parts() == null) {
      throw CoachException.rispostaVuota();
    }
    StringBuilder testo = new StringBuilder();
    for (Parte parte : contenuto.parts()) {
      if (parte.text() != null) {
        testo.append(parte.text());
      }
    }
    String pulito = testo.toString().trim();
    if (pulito.isEmpty()) {
      throw CoachException.rispostaVuota();
    }
    return pulito;
  }

  // Forma del JSON di generateContent. NON_NULL: il prompt di sistema non ha un ruolo e non lo invio

  @JsonInclude(JsonInclude.Include.NON_NULL)
  record Richiesta(Contenuto systemInstruction, List<Contenuto> contents) {}

  @JsonInclude(JsonInclude.Include.NON_NULL)
  record Contenuto(String role, List<Parte> parts) {

    static Contenuto di(String ruolo, String testo) {
      return new Contenuto(ruolo, List.of(new Parte(testo)));
    }
  }

  record Parte(String text) {}

  /** Della risposta leggo solo i candidati: Spring ignora gli altri campi */
  record Risposta(List<Candidato> candidates) {}

  record Candidato(Contenuto content) {}
}
