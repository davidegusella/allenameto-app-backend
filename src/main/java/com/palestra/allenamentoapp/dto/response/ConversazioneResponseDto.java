package com.palestra.allenamentoapp.dto.response;

/**
 * Riga dell'elenco delle chat.
 *
 * @param username l'altro utente della chat
 * @param nonLetti messaggi dell'altro ancora da leggere
 * @param lettoDallAltro id dell'ultimo messaggio letto dall'altro: i miei con id minore o uguale hanno la doppia spunta
 */
public record ConversazioneResponseDto(
    String username, MessaggioResponseDto ultimoMessaggio, long nonLetti, long lettoDallAltro) {}
