package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.WorkoutDay;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alle giornate delle schede.
 *
 * Le giornate di una scheda si leggono da WorkoutPlan.getDays().
 */
public interface WorkoutDayRepository extends JpaRepository<WorkoutDay, Long> {

  /** Giornata con quell'id, solo se la sua scheda appartiene all'utente (day.plan.owner.id) */
  Optional<WorkoutDay> findByIdAndPlanOwnerId(Long id, Long ownerId);
}
