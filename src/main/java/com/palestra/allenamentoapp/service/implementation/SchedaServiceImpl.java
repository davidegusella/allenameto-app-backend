package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.request.NomeRequestDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.mapper.SchedaMapper;
import com.palestra.allenamentoapp.model.WorkoutPlan;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository.NuovaVersione;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository;
import com.palestra.allenamentoapp.security.UtenteCorrente;
import com.palestra.allenamentoapp.service.definition.PostService;
import com.palestra.allenamentoapp.service.definition.SchedaService;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Schede dell'utente collegato: elenco, creazione, rinomina ed eliminazione (con i suoi post).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class SchedaServiceImpl implements SchedaService {

  private final WorkoutPlanRepository planRepo;
  private final PostService postService;
  private final RisorseUtente risorse;
  private final SchedaMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public List<SchedaResponseDto> listaSchede() {
    // readOnly ma comunque transazionale: il mapper carica giornate, esercizi e serie
    Long userId = UtenteCorrente.id();
    Map<Long, Long> nuoveVersioni = planRepo.nuoveVersioni(userId).stream()
        .collect(Collectors.toMap(NuovaVersione::getPlanId, NuovaVersione::getPostId));
    return planRepo.findAllByOwnerIdOrderByIdDesc(userId).stream()
        .map(plan -> mapper.toDto(plan, nuoveVersioni.get(plan.getId())))
        .toList();
  }

  @Override
  public SchedaResponseDto creaScheda(NomeRequestDto request) {
    WorkoutPlan plan = planRepo.save(WorkoutPlan.nuova(risorse.riferimentoUtente(), request.name()));
    return mapper.toDto(plan);
  }

  @Override
  public SchedaResponseDto rinominaScheda(Long id, NomeRequestDto request) {
    WorkoutPlan plan = risorse.scheda(id);
    // La scheda letta nella transazione è gestita da JPA: la modifica si salva senza save()
    plan.rinomina(request.name());
    return mapper.toDto(plan);
  }

  @Override
  public void eliminaScheda(Long id) {
    WorkoutPlan plan = risorse.scheda(id);
    // cascade = ALL elimina anche giornate, esercizi e serie; i post della scheda vanno eliminati a parte
    postService.eliminaDellaScheda(plan.getId());
    planRepo.delete(plan);
  }
}
