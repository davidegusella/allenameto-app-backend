package com.palestra.allenamentoapp.dto.response;

import java.time.Instant;

/**
 * Post della bacheca.
 *
 * @param author username di chi l'ha pubblicato
 * @param createdAt data di pubblicazione
 * @param importCount persone diverse che l'hanno importato
 * @param likeCount persone diverse che hanno messo like
 * @param commentCount numero di commenti
 * @param likedByMe true se l'utente collegato ha messo like
 * @param myCopyPlanId la copia più recente che l'utente collegato ha di questa scheda (di qualsiasi versione), altrimenti null
 * @param myCopyPostId il post da cui viene quella copia: uguale a id se è questa versione
 * @param plan copia della scheda al momento della pubblicazione
 */
public record PostResponseDto(Long id, String author, Instant createdAt, int importCount, int likeCount, int commentCount,
    boolean likedByMe, Long myCopyPlanId, Long myCopyPostId, SchedaResponseDto plan) {}
