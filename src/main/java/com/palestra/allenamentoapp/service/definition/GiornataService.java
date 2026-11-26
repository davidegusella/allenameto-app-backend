package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.NomeRequestDto;
import com.palestra.allenamentoapp.dto.request.OrdineRequestDto;
import com.palestra.allenamentoapp.dto.response.GiornataResponseDto;

/** Giornate delle schede dell'utente collegato. */
public interface GiornataService {

  /** @return la nuova giornata, in fondo alla scheda */
  GiornataResponseDto aggiungiGiornata(Long planId, NomeRequestDto request);

  GiornataResponseDto rinominaGiornata(Long id, NomeRequestDto request);

  /** Elimina la giornata con i suoi esercizi */
  void eliminaGiornata(Long id);

  /** @param request id di tutte le giornate della scheda, nel nuovo ordine */
  void ordinaGiornate(Long planId, OrdineRequestDto request);
}
