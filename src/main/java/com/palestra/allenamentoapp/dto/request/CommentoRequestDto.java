package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.model.PostComment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Nuovo commento a un post. Esempio: { "text": "Bella scheda!" }
 */
public record CommentoRequestDto(@NotBlank @Size(max = PostComment.LUNGHEZZA_MASSIMA) String text) {}
