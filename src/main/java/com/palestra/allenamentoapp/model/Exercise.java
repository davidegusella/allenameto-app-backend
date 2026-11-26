package com.palestra.allenamentoapp.model;

import com.palestra.allenamentoapp.exception.BadRequestException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

/**
 * Esercizio di una giornata: nome, modalità di carico, ripetizioni previste,
 * recupero e nota, con le sue serie ({@link ExerciseSet}) che contengono gli ultimi valori inseriti.
 *
 * La tabella si chiama ancora planned_exercise: rinominarla richiederebbe
 * una migrazione senza alcun vantaggio.
 */
@Entity
@Table(name = "planned_exercise")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Exercise implements Ordinabile {

  public static final int LUNGHEZZA_NOTE = 4000;
  public static final int RECUPERO_MASSIMO = 7200;
  public static final int SERIE_MASSIME = 50;
  public static final int RIPETIZIONI_MASSIME = 1000;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "day_id")
  private WorkoutDay day;

  @Column(nullable = false, length = WorkoutPlan.LUNGHEZZA_NOME)
  private String name;

  /** Salvato come testo (TOTAL, PER_SIDE...) così il database resta leggibile */
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private WeightMode weightMode;

  /** 0 è il primo esercizio della giornata */
  @Setter
  private int position;

  private int repsMin;
  private int repsMax;

  private int restSeconds;

  @Column(nullable = false, length = LUNGHEZZA_NOTE)
  private String notes = "";

  /** orphanRemoval: per cambiare le serie basta svuotare la lista e riempirla di nuovo */
  @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("position ASC, id ASC")
  @BatchSize(size = 100)
  private List<ExerciseSet> sets = new ArrayList<>();

  /** Serve solo a eliminare lo storico insieme all'esercizio: le sessioni si leggono da ExerciseLogRepository */
  @OneToMany(mappedBy = "exercise", cascade = CascadeType.REMOVE)
  private List<ExerciseLog> storico = new ArrayList<>();

  /**
   * @return un esercizio senza serie, ancora da aggiungere a una giornata con {@link WorkoutDay#aggiungiEsercizio}
   * @throws BadRequestException se le ripetizioni massime sono meno delle minime
   */
  public static Exercise nuovo(
      String name, WeightMode weightMode, int repsMin, int repsMax, int restSeconds, String notes) {
    if (repsMax < repsMin) {
      throw new BadRequestException("Le ripetizioni massime devono essere almeno quelle minime.");
    }
    Exercise exercise = new Exercise();
    exercise.weightMode = weightMode;
    exercise.repsMin = repsMin;
    exercise.repsMax = repsMax;
    exercise.modifica(name, restSeconds, notes);
    return exercise;
  }

  /** La modalità di carico e le ripetizioni previste non cambiano dopo la creazione */
  public void modifica(String nuovoNome, int nuovoRecupero, String nuoveNote) {
    name = nuovoNome.trim();
    restSeconds = nuovoRecupero;
    notes = nuoveNote.trim();
  }

  void collegaA(WorkoutDay giornata, int posizione) {
    day = giornata;
    position = posizione;
  }

  public void aggiungiSerie(int reps, BigDecimal weight) {
    sets.add(ExerciseSet.nuova(this, sets.size(), reps, weight));
  }

  /** Grazie a orphanRemoval JPA elimina dal database le serie tolte */
  public void rimuoviSerie() {
    sets.clear();
  }
}
