package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.ExerciseLog;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Storico degli esercizi. Chi chiama questi metodi ha già controllato che l'esercizio sia dell'utente collegato.
 */
public interface ExerciseLogRepository extends JpaRepository<ExerciseLog, Long> {

  Optional<ExerciseLog> findByExerciseIdAndPerformedOn(Long exerciseId, LocalDate performedOn);

  List<ExerciseLog> findTop100ByExerciseIdOrderByPerformedOnDesc(Long exerciseId);

  /** Le ultime sessioni dell'esercizio, riassunte per il Coach AI */
  List<ExerciseLog> findTop3ByExerciseIdOrderByPerformedOnDesc(Long exerciseId);
}
