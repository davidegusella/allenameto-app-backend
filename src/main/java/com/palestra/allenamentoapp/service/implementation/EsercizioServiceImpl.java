package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.request.ModificaEsercizioRequestDto;
import com.palestra.allenamentoapp.dto.request.NuovoEsercizioRequestDto;
import com.palestra.allenamentoapp.dto.request.OrdineRequestDto;
import com.palestra.allenamentoapp.dto.request.SerieRequestDto;
import com.palestra.allenamentoapp.dto.response.EsercizioResponseDto;
import com.palestra.allenamentoapp.dto.response.SessioneResponseDto;
import com.palestra.allenamentoapp.mapper.SchedaMapper;
import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.model.ExerciseLog;
import com.palestra.allenamentoapp.repository.ExerciseLogRepository;
import com.palestra.allenamentoapp.repository.ExerciseRepository;
import com.palestra.allenamentoapp.service.definition.EsercizioService;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import com.palestra.allenamentoapp.util.OrdineUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Esercizi delle giornate dell'utente collegato e le loro serie.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class EsercizioServiceImpl implements EsercizioService {

  private final ExerciseRepository exerciseRepo;
  private final ExerciseLogRepository logRepo;
  private final RisorseUtente risorse;
  private final SchedaMapper mapper;

  /**
   * Ogni serie parte dalle ripetizioni minime e dal carico previsto.
   * cascade = ALL salva le serie insieme all'esercizio.
   */
  @Override
  public EsercizioResponseDto aggiungiEsercizio(Long dayId, NuovoEsercizioRequestDto request) {
    Exercise exercise = Exercise.nuovo(
        request.name(),
        request.weightMode(),
        request.repsMin(),
        request.repsMax(),
        request.restSeconds(),
        request.notes());
    for (int i = 0; i < request.setCount(); i++) {
      exercise.aggiungiSerie(request.repsMin(), request.targetWeight());
    }
    risorse.giornata(dayId).aggiungiEsercizio(exercise);
    return mapper.toDto(exerciseRepo.save(exercise));
  }

  /**
   * Le serie ricevute sostituiscono tutte quelle salvate; la modalità di carico non cambia.
   * saveAndFlush assegna subito gli id alle nuove serie, che compaiono nella risposta.
   */
  @Override
  public EsercizioResponseDto modificaEsercizio(Long id, ModificaEsercizioRequestDto request) {
    Exercise exercise = risorse.esercizio(id);
    exercise.modifica(request.name(), request.restSeconds(), request.notes());

    exercise.rimuoviSerie();
    for (SerieRequestDto serie : request.sets()) {
      exercise.aggiungiSerie(serie.reps(), serie.weight());
    }
    registraSessione(exercise);
    return mapper.toDto(exerciseRepo.saveAndFlush(exercise));
  }

  /** Più salvataggi nello stesso giorno aggiornano la stessa sessione: correggere un valore non crea doppioni */
  private void registraSessione(Exercise exercise) {
    ExerciseLog sessione = logRepo.findByExerciseIdAndPerformedOn(exercise.getId(), ExerciseLog.oggi())
        .orElseGet(() -> ExerciseLog.diOggi(exercise));
    sessione.registra(exercise.getSets());
    logRepo.save(sessione);
  }

  @Override
  public void eliminaEsercizio(Long id) {
    Exercise exercise = risorse.esercizio(id);
    // orphanRemoval elimina l'esercizio tolto dalla lista, cascade = ALL le sue serie
    exercise.getDay().getExercises().remove(exercise);
  }

  @Override
  public void ordinaEsercizi(Long dayId, OrdineRequestDto request) {
    OrdineUtils.riordina(risorse.giornata(dayId).getExercises(), request.ids());
  }

  @Override
  @Transactional(readOnly = true)
  public List<SessioneResponseDto> storico(Long id) {
    Exercise exercise = risorse.esercizio(id);
    return logRepo.findTop100ByExerciseIdOrderByPerformedOnDesc(exercise.getId()).stream()
        .map(mapper::toDto)
        .toList();
  }
}
