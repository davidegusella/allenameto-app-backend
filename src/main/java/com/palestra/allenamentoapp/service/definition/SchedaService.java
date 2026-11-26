package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.NomeRequestDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import java.util.List;

/** Schede di allenamento dell'utente collegato. */
public interface SchedaService {

  /** @return le schede dalla più recente, con giornate, esercizi e serie */
  List<SchedaResponseDto> listaSchede();

  SchedaResponseDto creaScheda(NomeRequestDto request);

  SchedaResponseDto rinominaScheda(Long id, NomeRequestDto request);

  /** Elimina la scheda con giornate, esercizi, serie, storico e tutti i post con cui è stata pubblicata */
  void eliminaScheda(Long id);
}
