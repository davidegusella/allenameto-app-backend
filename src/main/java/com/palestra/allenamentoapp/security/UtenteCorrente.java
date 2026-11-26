package com.palestra.allenamentoapp.security;

import com.palestra.allenamentoapp.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Id dell'utente che sta facendo la richiesta, salvato nel SecurityContext da {@link JwtFilter}. */
public final class UtenteCorrente {

  private UtenteCorrente() {}

  /** @throws UnauthorizedException se la richiesta non ha un token valido */
  public static Long id() {
    Authentication autenticazione = SecurityContextHolder.getContext().getAuthentication();
    if (autenticazione != null && autenticazione.getPrincipal() instanceof Long id) {
      return id;
    }
    throw UnauthorizedException.accessoRichiesto();
  }
}
