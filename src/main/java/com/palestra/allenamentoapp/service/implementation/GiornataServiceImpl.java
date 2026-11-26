package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.request.NomeRequestDto;
import com.palestra.allenamentoapp.dto.request.OrdineRequestDto;
import com.palestra.allenamentoapp.dto.response.GiornataResponseDto;
import com.palestra.allenamentoapp.mapper.SchedaMapper;
import com.palestra.allenamentoapp.model.WorkoutDay;
import com.palestra.allenamentoapp.repository.WorkoutDayRepository;
import com.palestra.allenamentoapp.service.definition.GiornataService;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import com.palestra.allenamentoapp.util.OrdineUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Giornate delle schede dell'utente collegato: aggiunta, rinomina, eliminazione e riordino.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class GiornataServiceImpl implements GiornataService {

  private final WorkoutDayRepository dayRepo;
  private final RisorseUtente risorse;
  private final SchedaMapper mapper;

  @Override
  public GiornataResponseDto aggiungiGiornata(Long planId, NomeRequestDto request) {
    WorkoutDay day = risorse.scheda(planId).aggiungiGiornata(request.name());
    // save() serve per avere subito l'id della nuova giornata nella risposta
    return mapper.toDto(dayRepo.save(day));
  }

  @Override
  public GiornataResponseDto rinominaGiornata(Long id, NomeRequestDto request) {
    WorkoutDay day = risorse.giornata(id);
    day.rinomina(request.name());
    return mapper.toDto(day);
  }

  @Override
  public void eliminaGiornata(Long id) {
    WorkoutDay day = risorse.giornata(id);
    // orphanRemoval elimina la giornata tolta dalla lista, cascade = ALL i suoi esercizi e serie
    day.getPlan().getDays().remove(day);
  }

  @Override
  public void ordinaGiornate(Long planId, OrdineRequestDto request) {
    OrdineUtils.riordina(risorse.scheda(planId).getDays(), request.ids());
  }
}
