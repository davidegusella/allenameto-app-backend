package com.palestra.allenamentoapp.exception;

import org.springframework.http.HttpStatus;

/** Dato che deve essere unico e che è già usato, per esempio uno username, o operazione già fatta. */
public class ConflictException extends ApiException {

  public ConflictException(String message) {
    super(HttpStatus.CONFLICT, message);
  }
}
