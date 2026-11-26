package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.model.AppUser;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dati per accedere.
 *
 * Esempio: { "email": "davide@example.com", "password": "una-password" }
 */
public record LoginRequestDto(
    @NotBlank @Size(max = AppUser.LUNGHEZZA_EMAIL) String email,
    @NotBlank @Size(max = AppUser.PASSWORD_MAX) String password) {}
