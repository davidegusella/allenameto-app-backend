package com.palestra.allenamentoapp.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Errore previsto dall'applicazione: {@link GlobalExceptionHandler} risponde con il suo codice HTTP
 * e mostra il messaggio all'utente.
 */
@Getter
public abstract class ApiException extends RuntimeException {

  private final HttpStatus status;

  protected ApiException(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }
}
