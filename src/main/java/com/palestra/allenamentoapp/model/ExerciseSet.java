package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Serie di un esercizio con gli ultimi valori inseriti: ripetizioni e kg.
 *
 * Alla creazione dell'esercizio ogni serie parte dalle ripetizioni minime
 * e dal carico previsto; poi contiene i valori salvati per ultimi.
 */
@Entity
@Table(name = "planned_set")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExerciseSet {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "planned_exercise_id")
  private Exercise exercise;

  /** 0 è la prima serie */
  private int position;

  private int reps;

  /** BigDecimal evita gli errori di arrotondamento dei double (20.5 resta 20.5) */
  @Column(nullable = false, precision = 8, scale = 2)
  private BigDecimal weight;

  /** Si crea solo da {@link Exercise#aggiungiSerie} */
  static ExerciseSet nuova(Exercise exercise, int position, int reps, BigDecimal weight) {
    ExerciseSet serie = new ExerciseSet();
    serie.exercise = exercise;
    serie.position = position;
    serie.reps = reps;
    serie.weight = weight;
    return serie;
  }
}
