package com.palestra.allenamentoapp.dto.response;

import org.springframework.http.HttpStatus;

/**
 * Corpo di tutte le risposte di errore, per esempio { "error": "NOT_FOUND", "message": "Scheda non trovata: 5" }.
 * L'app mostra all'utente il campo message.
 */
public record ErrorResponseDto(String error, String message) {

  public static ErrorResponseDto di(HttpStatus status, String message) {
    return new ErrorResponseDto(status.name(), message);
  }
}
