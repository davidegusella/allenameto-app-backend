package com.palestra.allenamentoapp.exception;

import org.springframework.http.HttpStatus;

/** Accesso non riuscito (email o password sbagliate) o richiesta senza un utente valido. */
public class UnauthorizedException extends ApiException {

  public static final String ACCESSO_RICHIESTO = "Accesso richiesto.";

  public UnauthorizedException(String message) {
    super(HttpStatus.UNAUTHORIZED, message);
  }

  public static UnauthorizedException accessoRichiesto() {
    return new UnauthorizedException(ACCESSO_RICHIESTO);
  }
}
