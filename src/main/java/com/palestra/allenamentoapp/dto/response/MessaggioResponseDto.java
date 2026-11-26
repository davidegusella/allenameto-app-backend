package com.palestra.allenamentoapp.dto.response;

import java.time.Instant;

/**
 * Messaggio di una chat.
 *
 * @param conPersona username dell'altro utente della chat, visto da chi riceve il messaggio
 * @param mittente username di chi l'ha scritto
 * @param text null se il messaggio è una scheda o il mittente l'ha eliminato
 * @param scheda scheda inviata, altrimenti null
 */
public record MessaggioResponseDto(
    Long id,
    String conPersona,
    String mittente,
    String text,
    SchedaInviataResponseDto scheda,
    boolean eliminato,
    Instant createdAt) {}
