package com.palestra.allenamentoapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Scheda inviata in un messaggio: collegamento a una scheda personale del mittente ({@code planId})
 * oppure a un post ({@code postId}). Sono numeri e non relazioni: scheda e post possono essere eliminati.
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SchedaInviata {

  @Column(name = "scheda_id")
  private Long planId;

  @Column(name = "post_id")
  private Long postId;

  @Column(name = "scheda_nome", length = WorkoutPlan.LUNGHEZZA_NOME)
  private String nome;

  @Column(name = "scheda_autore", length = AppUser.LUNGHEZZA_USERNAME)
  private String autore;

  private SchedaInviata(Long planId, Long postId, String nome, String autore) {
    this.planId = planId;
    this.postId = postId;
    this.nome = nome;
    this.autore = autore;
  }

  public static SchedaInviata della(WorkoutPlan plan) {
    return new SchedaInviata(plan.getId(), null, plan.getName(), plan.getOwner().getUsername());
  }

  /** @param nome nome della scheda salvata nel post */
  public static SchedaInviata delPost(WorkoutPost post, String nome) {
    return new SchedaInviata(null, post.getId(), nome, post.getAuthor().getUsername());
  }

  public boolean ePersonale() {
    return planId != null;
  }
}
