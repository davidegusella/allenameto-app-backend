package com.palestra.allenamentoapp.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.palestra.allenamentoapp.dto.response.PostResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.model.WorkoutPost;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository.CopiaImportata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Converte i post in DTO e nasconde il formato della copia salvata:
 * la scheda viene salvata come JSON di {@link SchedaResponseDto}.
 *
 * Il JSON viene scritto e letto solo da qui: un errore significa un bug o dati corrotti,
 * quindi diventa IllegalStateException (500, registrato nel log dal GlobalExceptionHandler).
 */
@Component
@RequiredArgsConstructor
public class PostMapper {

  private final ObjectMapper json;

  /**
   * Va chiamato dentro una transazione: legge lo username dell'autore.
   *
   * @param commenti numero di commenti del post
   * @param piaciutoDaMe true se l'utente collegato ha messo like al post
   * @param miaCopia la copia più recente che l'utente collegato ha di questa scheda, altrimenti null
   */
  public PostResponseDto toDto(WorkoutPost post, int commenti, boolean piaciutoDaMe, CopiaImportata miaCopia) {
    Long copiaId = miaCopia == null ? null : miaCopia.getPlanId();
    Long copiaPostId = miaCopia == null ? null : miaCopia.getPostId();
    return new PostResponseDto(post.getId(), post.getAuthor().getUsername(), post.getCreatedAt(),
        post.getImportCount(), post.getLikeCount(), commenti, piaciutoDaMe, copiaId, copiaPostId, scheda(post));
  }

  public String contenuto(SchedaResponseDto scheda) {
    try {
      return json.writeValueAsString(scheda.senzaCollegamenti());
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Impossibile salvare la copia della scheda", e);
    }
  }

  public SchedaResponseDto scheda(WorkoutPost post) {
    try {
      return json.readValue(post.getContent(), SchedaResponseDto.class);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Copia della scheda non leggibile nel post " + post.getId(), e);
    }
  }
}
