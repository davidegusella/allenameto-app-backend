package com.palestra.allenamentoapp.exception;

import org.springframework.http.HttpStatus;

/** Risorsa che non esiste o che appartiene a un altro utente. */
public class ResourceNotFoundException extends ApiException {

  public ResourceNotFoundException(String message) {
    super(HttpStatus.NOT_FOUND, message);
  }
}
