package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.Exercise;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso agli esercizi delle giornate.
 *
 * Gli esercizi di una giornata si leggono da WorkoutDay.getExercises()
 * e le serie di un esercizio da Exercise.getSets().
 */
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

  /** Esercizio con quell'id, solo se la sua scheda appartiene all'utente (exercise.day.plan.owner.id) */
  Optional<Exercise> findByIdAndDayPlanOwnerId(Long id, Long ownerId);
}
