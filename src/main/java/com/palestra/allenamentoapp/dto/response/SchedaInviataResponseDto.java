package com.palestra.allenamentoapp.dto.response;

/**
 * Scheda inviata in un messaggio. Nome e autore sono quelli del momento dell'invio.
 *
 * @param planId scheda personale del mittente, altrimenti null
 * @param postId post inviato, altrimenti null
 */
public record SchedaInviataResponseDto(Long planId, Long postId, String nome, String autore) {}
