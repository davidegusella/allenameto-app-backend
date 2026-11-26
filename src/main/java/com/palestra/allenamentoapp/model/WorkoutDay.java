package com.palestra.allenamentoapp.model;

import com.palestra.allenamentoapp.util.OrdineUtils;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

/** Giornata di una scheda (Giorno 1, Giorno 2...), con i suoi esercizi. */
@Entity
@Table(name = "workout_day")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutDay implements Ordinabile {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "plan_id")
  private WorkoutPlan plan;

  @Column(nullable = false, length = WorkoutPlan.LUNGHEZZA_NOME)
  private String name;

  /** 0 è la prima giornata della scheda */
  @Setter
  private int position;

  @OneToMany(mappedBy = "day", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("position ASC, id ASC")
  @BatchSize(size = 100)
  private List<Exercise> exercises = new ArrayList<>();

  /** Si crea solo da {@link WorkoutPlan#aggiungiGiornata} */
  static WorkoutDay nuova(WorkoutPlan plan, String nome, int position) {
    WorkoutDay day = new WorkoutDay();
    day.plan = plan;
    day.rinomina(nome);
    day.position = position;
    return day;
  }

  public void rinomina(String nuovoNome) {
    name = nuovoNome.trim();
  }

  /**
   * Collega l'esercizio a questa giornata e lo mette in fondo.
   *
   * @param exercise esercizio nuovo, creato con {@link Exercise#nuovo}
   * @return lo stesso esercizio
   */
  public Exercise aggiungiEsercizio(Exercise exercise) {
    exercise.collegaA(this, OrdineUtils.posizioneInFondo(exercises));
    exercises.add(exercise);
    return exercise;
  }
}
