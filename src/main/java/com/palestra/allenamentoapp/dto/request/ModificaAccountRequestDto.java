package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.validation.EmailAccount;
import com.palestra.allenamentoapp.validation.Username;

/**
 * Nuovi username ed email dell'utente collegato.
 *
 * Esempio: { "username": "davide", "email": "davide@example.com" }
 */
public record ModificaAccountRequestDto(@Username String username, @EmailAccount String email) {}
