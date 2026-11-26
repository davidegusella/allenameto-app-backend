package com.palestra.allenamentoapp.dto.response;

/**
 * Risposta di registrazione e accesso.
 *
 * L'app salva il token e lo invia in ogni richiesta successiva
 * nell'header "Authorization: Bearer <token>".
 *
 * @param token token JWT, valido per i giorni di app.jwt-expiration-days
 */
public record AuthResponseDto(String token, UtenteResponseDto user) {}
