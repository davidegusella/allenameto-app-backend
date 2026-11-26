package com.palestra.allenamentoapp.service.support;

import com.palestra.allenamentoapp.dto.response.EsercizioResponseDto;
import com.palestra.allenamentoapp.dto.response.GiornataResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.dto.response.SerieResponseDto;
import com.palestra.allenamentoapp.model.AppUser;
import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.model.WorkoutDay;
import com.palestra.allenamentoapp.model.WorkoutPlan;
import org.springframework.stereotype.Component;

/** Copia il contenuto di una scheda (da un post o ricevuta in chat) in una scheda dell'utente */
@Component
public class CopiaScheda {

  /** @return una nuova scheda di {@code owner}, non ancora salvata, con il contenuto di {@code originale} */
  public WorkoutPlan nuovaCopia(AppUser owner, SchedaResponseDto originale) {
    WorkoutPlan copia = WorkoutPlan.nuova(owner, originale.name());
    riempi(copia, originale);
    return copia;
  }

  /** Aggiunge a {@code destinazione} giornate, esercizi e serie di {@code originale}, nelle stesse posizioni */
  public void riempi(WorkoutPlan destinazione, SchedaResponseDto originale) {
    for (GiornataResponseDto giornata : originale.days()) {
      WorkoutDay day = destinazione.aggiungiGiornata(giornata.name());
      for (EsercizioResponseDto esercizio : giornata.exercises()) {
        Exercise exercise = day.aggiungiEsercizio(Exercise.nuovo(
            esercizio.name(),
            esercizio.weightMode(),
            esercizio.repsMin(),
            esercizio.repsMax(),
            esercizio.restSeconds(),
            esercizio.notes()));
        for (SerieResponseDto serie : esercizio.sets()) {
          exercise.aggiungiSerie(serie.reps(), serie.weight());
        }
      }
    }
  }
}
