package com.palestra.allenamentoapp.dto.response;

/** Dati dell'utente collegato. La password non viene mai restituita. */
public record UtenteResponseDto(Long id, String username, String email) {}
