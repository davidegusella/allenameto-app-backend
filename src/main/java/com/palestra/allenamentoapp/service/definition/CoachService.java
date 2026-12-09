package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.CoachRequestDto;
import com.palestra.allenamentoapp.dto.response.CoachResponseDto;

/**
 * Coach AI: risponde alle domande di allenamento dell'utente collegato con Google Gemini,
 * conoscendo la sua scheda e i suoi progressi. Le conversazioni non vengono salvate.
 */
public interface CoachService {

  /**
   * @return la risposta all'ultima domanda della conversazione
   * @throws com.palestra.allenamentoapp.exception.CoachException se il coach non può rispondere
   *     o l'utente ha finito le domande di oggi
   */
  CoachResponseDto chiedi(CoachRequestDto request);
}
