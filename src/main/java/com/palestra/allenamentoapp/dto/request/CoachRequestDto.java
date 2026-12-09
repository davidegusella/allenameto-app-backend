package com.palestra.allenamentoapp.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * La conversazione con il Coach AI, dalla più vecchia: il server non la salva, quindi l'app la invia
 * tutta a ogni domanda. L'ultimo messaggio è la nuova domanda dell'utente.
 */
public record CoachRequestDto(
    @NotEmpty @Size(max = CoachRequestDto.MESSAGGI_MASSIMI) List<@Valid MessaggioCoachDto> messaggi) {

  public static final int MESSAGGI_MASSIMI = 20;
}
