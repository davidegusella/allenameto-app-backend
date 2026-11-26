package com.palestra.allenamentoapp.mapper;

import com.palestra.allenamentoapp.dto.response.EsercizioResponseDto;
import com.palestra.allenamentoapp.dto.response.GiornataResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.dto.response.SerieResponseDto;
import com.palestra.allenamentoapp.dto.response.SerieSvoltaResponseDto;
import com.palestra.allenamentoapp.dto.response.SessioneResponseDto;
import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.model.ExerciseLog;
import com.palestra.allenamentoapp.model.ExerciseSet;
import com.palestra.allenamentoapp.model.WorkoutDay;
import com.palestra.allenamentoapp.model.WorkoutPlan;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Converte schede, giornate, esercizi e serie nei DTO restituiti all'app.
 *
 * Le liste dei "figli" (giornate, esercizi, serie) sono lette dalle entity:
 * JPA le carica dal database la prima volta che vengono usate, già ordinate
 * grazie a @OrderBy. Per questo il mapper va chiamato dentro una transazione.
 */
@Component
public class SchedaMapper {

  /** Le serie sono numerate da 1 */
  public EsercizioResponseDto toDto(Exercise exercise) {
    List<SerieResponseDto> serie = new ArrayList<>();
    List<ExerciseSet> righe = exercise.getSets();
    for (int i = 0; i < righe.size(); i++) {
      ExerciseSet riga = righe.get(i);
      serie.add(new SerieResponseDto(riga.getId(), i + 1, riga.getReps(), riga.getWeight()));
    }

    return new EsercizioResponseDto(
        exercise.getId(),
        exercise.getName(),
        exercise.getWeightMode(),
        exercise.getRepsMin(),
        exercise.getRepsMax(),
        exercise.getRestSeconds(),
        exercise.getNotes(),
        serie);
  }

  public GiornataResponseDto toDto(WorkoutDay day) {
    List<EsercizioResponseDto> esercizi = new ArrayList<>();
    for (Exercise exercise : day.getExercises()) {
      esercizi.add(toDto(exercise));
    }
    return new GiornataResponseDto(day.getId(), day.getName(), esercizi);
  }

  /** Senza la versione nuova: vedi {@link #toDto(WorkoutPlan, Long)} */
  public SchedaResponseDto toDto(WorkoutPlan plan) {
    return toDto(plan, null);
  }

  /** @param nuovaVersione id del post con una versione più recente della scheda importata, altrimenti null */
  public SchedaResponseDto toDto(WorkoutPlan plan, Long nuovaVersione) {
    List<GiornataResponseDto> giornate = new ArrayList<>();
    for (WorkoutDay day : plan.getDays()) {
      giornate.add(toDto(day));
    }
    return new SchedaResponseDto(plan.getId(), plan.getName(), plan.getCreatedAt(), plan.getImportedFrom(),
        plan.getImportedPostId(), nuovaVersione, giornate);
  }

  public SessioneResponseDto toDto(ExerciseLog sessione) {
    List<SerieSvoltaResponseDto> serie = sessione.getSets().stream()
        .map(riga -> new SerieSvoltaResponseDto(riga.reps(), riga.weight()))
        .toList();
    return new SessioneResponseDto(sessione.getPerformedOn(), serie);
  }
}
