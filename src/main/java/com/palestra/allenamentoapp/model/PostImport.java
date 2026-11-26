package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Una persona ha importato un post. Esiste al massimo una riga per persona e post,
 * così {@link WorkoutPost#getImportCount} conta le persone e non le importazioni ripetute.
 */
@Entity
@Table(name = "post_import")
@Getter
@NoArgsConstructor
public class PostImport {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "post_id")
  private WorkoutPost post;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id")
  private AppUser user;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  public PostImport(WorkoutPost post, AppUser user) {
    this.post = post;
    this.user = user;
    this.createdAt = Instant.now();
  }
}
