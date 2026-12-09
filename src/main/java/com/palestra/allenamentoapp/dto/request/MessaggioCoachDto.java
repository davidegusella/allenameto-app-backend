package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.model.Messaggio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Un messaggio della conversazione con il Coach AI.
 *
 * @param ruolo "utente" per le domande, "coach" per le risposte già ricevute
 */
public record MessaggioCoachDto(
    @NotBlank @Pattern(regexp = "utente|coach") String ruolo,
    @NotBlank @Size(max = MessaggioCoachDto.LUNGHEZZA_MASSIMA) String testo) {

  public static final String UTENTE = "utente";
  public static final String COACH = "coach";

  /** Le risposte del coach possono essere più lunghe dei messaggi della chat tra utenti */
  public static final int LUNGHEZZA_MASSIMA = Messaggio.LUNGHEZZA_MASSIMA * 8;
}
