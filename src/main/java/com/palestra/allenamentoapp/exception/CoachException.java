package com.palestra.allenamentoapp.exception;

import org.springframework.http.HttpStatus;

/**
 * Il Coach AI non può rispondere: chiave di Gemini mancante, servizio non raggiungibile,
 * quota gratuita finita o limite di domande giornaliero dell'utente raggiunto.
 */
public class CoachException extends ApiException {

  public CoachException(HttpStatus status, String message) {
    super(status, message);
  }

  /** Nel file .env del server manca GEMINI_API_KEY */
  public static CoachException nonConfigurato() {
    return new CoachException(HttpStatus.SERVICE_UNAVAILABLE, "Coach AI non configurato sul server.");
  }

  public static CoachException nonDisponibile() {
    return new CoachException(HttpStatus.BAD_GATEWAY, "Il Coach AI non è disponibile in questo momento. Riprova.");
  }

  /** Gemini ha risposto 429: sono finite le richieste gratuite al minuto o al giorno */
  public static CoachException quotaEsaurita() {
    return new CoachException(
        HttpStatus.TOO_MANY_REQUESTS, "Il Coach AI ha ricevuto troppe domande. Riprova tra qualche minuto.");
  }

  public static CoachException limiteGiornaliero(int domande) {
    return new CoachException(HttpStatus.TOO_MANY_REQUESTS,
        "Hai raggiunto il limite di " + domande + " domande al giorno al Coach AI. Riprova domani.");
  }

  /** Gemini non ha restituito testo, per esempio perché ha bloccato la risposta */
  public static CoachException rispostaVuota() {
    return new CoachException(
        HttpStatus.BAD_GATEWAY, "Il Coach AI non è riuscito a rispondere. Prova a riformulare la domanda.");
  }
}
