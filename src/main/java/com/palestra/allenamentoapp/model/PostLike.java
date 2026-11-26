package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Like di una persona a un post. Esiste al massimo una riga per persona e post,
 * così {@link WorkoutPost#getLikeCount} conta le persone.
 */
@Entity
@Table(name = "post_like")
@Getter
@NoArgsConstructor
public class PostLike {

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

  public PostLike(WorkoutPost post, AppUser user) {
    this.post = post;
    this.user = user;
    this.createdAt = Instant.now();
  }
}
