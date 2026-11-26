package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.validation.Password;

/**
 * Nuova password dell'utente collegato.
 *
 * Esempio: { "password": "nuova-password" }
 */
public record PasswordRequestDto(@Password String password) {}
