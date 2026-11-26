package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

/**
 * Sessione dello storico: i valori delle serie di un esercizio salvati in un giorno.
 * Esiste al massimo una sessione per esercizio e giorno.
 */
@Entity
@Table(name = "exercise_log")
@Getter
@NoArgsConstructor
public class ExerciseLog {

  /** Il giorno della sessione è quello italiano, non quello UTC del server */
  public static final ZoneId FUSO_ORARIO = ZoneId.of("Europe/Rome");

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "planned_exercise_id")
  private Exercise exercise;

  @Column(nullable = false)
  private LocalDate performedOn;

  /** Le serie di più sessioni si leggono insieme, non una query per sessione */
  @ElementCollection
  @BatchSize(size = 100)
  @CollectionTable(name = "exercise_log_set", joinColumns = @JoinColumn(name = "exercise_log_id"))
  @OrderColumn(name = "position")
  private List<SerieSvolta> sets = new ArrayList<>();

  /** @return la sessione di oggi dell'esercizio, ancora senza serie */
  public static ExerciseLog diOggi(Exercise exercise) {
    ExerciseLog log = new ExerciseLog();
    log.exercise = exercise;
    log.performedOn = oggi();
    return log;
  }

  public static LocalDate oggi() {
    return LocalDate.now(FUSO_ORARIO);
  }

  /** Sostituisce le serie della sessione con i valori attuali dell'esercizio */
  public void registra(List<ExerciseSet> serie) {
    sets.clear();
    serie.stream().map(SerieSvolta::di).forEach(sets::add);
  }
}
