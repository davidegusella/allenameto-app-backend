package com.palestra.allenamentoapp.dto.response;

import java.time.Instant;

/**
 * Commento a un post.
 *
 * @param author username di chi l'ha scritto
 */
public record CommentoResponseDto(Long id, String author, String text, Instant createdAt) {}
