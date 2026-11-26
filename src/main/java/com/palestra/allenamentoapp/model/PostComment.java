package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Commento a un post della bacheca. Lo può eliminare solo chi l'ha scritto.
 */
@Entity
@Table(name = "post_comment")
@Getter
@NoArgsConstructor
public class PostComment {

  public static final int LUNGHEZZA_MASSIMA = 500;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "post_id")
  private WorkoutPost post;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "author_id")
  private AppUser author;

  @Column(name = "comment_text", nullable = false, length = LUNGHEZZA_MASSIMA)
  private String text;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  public static PostComment nuovo(WorkoutPost post, AppUser author, String text) {
    PostComment commento = new PostComment();
    commento.post = post;
    commento.author = author;
    commento.text = text;
    commento.createdAt = Instant.now();
    return commento;
  }
}
