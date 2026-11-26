package com.palestra.allenamentoapp.model;

import com.palestra.allenamentoapp.exception.BadRequestException;
import com.palestra.allenamentoapp.util.OrdineUtils;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

/** Scheda di allenamento di un utente, composta da più giornate ({@link WorkoutDay}). */
@Entity
@Table(name = "workout_plan")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutPlan {

  public static final int LUNGHEZZA_NOME = 120;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "owner_id")
  private AppUser owner;

  @Column(nullable = false, length = LUNGHEZZA_NOME)
  private String name;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  /**
   * Username di chi ha pubblicato il post o inviato in chat la scheda copiata; null se creata dall'utente.
   * È testo e non una chiave esterna: resta anche se il post non esiste più
   */
  @Column(length = AppUser.LUNGHEZZA_USERNAME)
  private String importedFrom;

  /**
   * Post da cui la scheda è stata importata e sua famiglia di versioni (WorkoutPost.sourcePlanId).
   * Sono numeri e non relazioni: il post può essere eliminato e la copia resta
   */
  private Long importedPostId;
  private Long importedSourcePlanId;

  /**
   * orphanRemoval: una giornata tolta dalla lista viene eliminata dal database.
   * BatchSize: le giornate di più schede si leggono insieme, non una query per scheda
   */
  @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("position ASC, id ASC")
  @BatchSize(size = 100)
  private List<WorkoutDay> days = new ArrayList<>();

  /** @return una nuova scheda vuota, creata adesso */
  public static WorkoutPlan nuova(AppUser owner, String name) {
    WorkoutPlan plan = new WorkoutPlan();
    plan.owner = owner;
    plan.rinomina(name);
    plan.createdAt = Instant.now();
    return plan;
  }

  public void rinomina(String nuovoNome) {
    name = nuovoNome.trim();
  }

  /** @return la nuova giornata, aggiunta in fondo */
  public WorkoutDay aggiungiGiornata(String nome) {
    WorkoutDay day = WorkoutDay.nuova(this, nome, OrdineUtils.posizioneInFondo(days));
    days.add(day);
    return day;
  }

  /** @throws BadRequestException con {@code messaggio} se nessuna giornata ha almeno un esercizio */
  public void richiediEsercizi(String messaggio) {
    if (days.stream().allMatch(day -> day.getExercises().isEmpty())) {
      throw new BadRequestException(messaggio);
    }
  }

  /** Collega la scheda al post da cui è stata copiata */
  public void diventaCopiaDi(WorkoutPost post) {
    importedFrom = post.getAuthor().getUsername();
    importedPostId = post.getId();
    importedSourcePlanId = post.getSourcePlanId();
  }

  /** La scheda è una copia di quella inviata in chat da {@code mittente}: niente post né versioni */
  public void ricevutaDa(String mittente) {
    importedFrom = mittente;
  }

  /** @return true se la scheda è una copia di una versione della stessa scheda di {@code post} */
  public boolean eCopiaDi(WorkoutPost post) {
    return post.getSourcePlanId() != null && post.getSourcePlanId().equals(importedSourcePlanId);
  }

  /**
   * Toglie tutte le giornate (orphanRemoval elimina anche esercizi e serie) e cambia il nome,
   * per riempire la scheda con un contenuto nuovo.
   */
  public void svuota(String nuovoNome) {
    days.clear();
    rinomina(nuovoNome);
  }
}
