package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Post della bacheca: copia fissa di una scheda nel momento in cui è stata pubblicata.
 * Le modifiche successive alla scheda originale non cambiano il post.
 */
@Entity
@Table(name = "workout_post")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutPost {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "author_id")
  private AppUser author;

  /**
   * Scheda in JSON (vedi PostMapper). LONGTEXT perché una scheda grande supera i limiti di VARCHAR.
   * Niente @Lob: H2 in modalità MySQL riporta LONGTEXT come VARCHAR e la validazione dello schema fallirebbe
   */
  @Column(nullable = false, columnDefinition = "LONGTEXT")
  private String content;

  /**
   * Persone diverse che hanno importato il post (vedi PostImport).
   * Si aumenta solo con WorkoutPostRepository.aumentaImportazioni, che evita aggiornamenti persi
   */
  @Column(nullable = false)
  private int importCount;

  /** Persone diverse che hanno messo like (vedi PostLike); cambia solo con aumentaLike e diminuisciLike */
  @Column(nullable = false)
  private int likeCount;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  /**
   * Scheda dell'autore da cui nasce il post: i post con lo stesso valore sono versioni della stessa scheda.
   * È un id e non una relazione perché l'autore può eliminare la scheda (vedi V7__versioni.sql)
   */
  private Long sourcePlanId;

  /** @param content copia della scheda in JSON, preparata da {@link com.palestra.allenamentoapp.mapper.PostMapper} */
  public static WorkoutPost nuovo(AppUser author, Long sourcePlanId, String content) {
    WorkoutPost post = new WorkoutPost();
    post.author = author;
    post.sourcePlanId = sourcePlanId;
    post.content = content;
    post.createdAt = Instant.now();
    return post;
  }

  public boolean eDi(Long userId) {
    return author.getId().equals(userId);
  }
}
