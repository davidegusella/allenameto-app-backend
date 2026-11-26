package com.palestra.allenamentoapp.dto.response;

import java.time.Instant;
import java.util.List;

/**
 * Scheda di allenamento con le sue giornate. È anche il formato della copia salvata in un post.
 *
 * @param createdAt in JSON diventa per esempio "2026-10-17T08:30:00Z"
 * @param importedFrom username dell'autore del post da cui la scheda è stata importata, altrimenti null
 * @param importedPostId post da cui la scheda è stata importata, altrimenti null
 * @param newVersionPostId versione più recente della scheda pubblicata dall'autore, se esiste; solo in GET /plans
 * @param days giornate, in ordine
 */
public record SchedaResponseDto(
    Long id,
    String name,
    Instant createdAt,
    String importedFrom,
    Long importedPostId,
    Long newVersionPostId,
    List<GiornataResponseDto> days) {

  /** @return la scheda senza i collegamenti alle versioni, che non hanno senso nella copia salvata in un post */
  public SchedaResponseDto senzaCollegamenti() {
    return new SchedaResponseDto(id, name, createdAt, importedFrom, null, null, days);
  }
}
