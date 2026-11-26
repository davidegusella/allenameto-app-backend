package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.validation.EmailAccount;
import com.palestra.allenamentoapp.validation.Password;

/**
 * Nuova password per l'account con questa email ("Password dimenticata?").
 *
 * Esempio: { "email": "davide@example.com", "password": "nuova-password" }
 */
public record ReimpostaPasswordRequestDto(@EmailAccount String email, @Password String password) {}
