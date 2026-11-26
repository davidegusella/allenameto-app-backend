package com.palestra.allenamentoapp.exception;

import org.springframework.http.HttpStatus;

/** Richiesta che non rispetta le regole dell'applicazione, per esempio ripetizioni massime minori delle minime. */
public class BadRequestException extends ApiException {

  public BadRequestException(String message) {
    super(HttpStatus.BAD_REQUEST, message);
  }
}
