package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.validation.EmailAccount;
import com.palestra.allenamentoapp.validation.Password;
import com.palestra.allenamentoapp.validation.Username;

/**
 * Dati per creare un nuovo account.
 *
 * Esempio: { "username": "davide", "email": "davide@example.com", "password": "una-password" }
 */
public record RegistrazioneRequestDto(@Username String username, @EmailAccount String email, @Password String password) {}
