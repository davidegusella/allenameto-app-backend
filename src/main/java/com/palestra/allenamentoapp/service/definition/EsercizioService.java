package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.ModificaEsercizioRequestDto;
import com.palestra.allenamentoapp.dto.request.NuovoEsercizioRequestDto;
import com.palestra.allenamentoapp.dto.request.OrdineRequestDto;
import com.palestra.allenamentoapp.dto.response.EsercizioResponseDto;
import com.palestra.allenamentoapp.dto.response.SessioneResponseDto;
import java.util.List;

/** Esercizi delle giornate dell'utente collegato e le loro serie. */
public interface EsercizioService {

  /** Aggiunge l'esercizio in fondo alla giornata, con le serie che partono da ripetizioni minime e carico previsto */
  EsercizioResponseDto aggiungiEsercizio(Long dayId, NuovoEsercizioRequestDto request);

  /**
   * Salva nome, ultimi valori delle serie, recupero e nota; la modalità di carico non cambia.
   * Le serie vanno anche nella sessione di oggi dello storico, creata o aggiornata.
   */
  EsercizioResponseDto modificaEsercizio(Long id, ModificaEsercizioRequestDto request);

  void eliminaEsercizio(Long id);

  /** @param request id di tutti gli esercizi della giornata, nel nuovo ordine */
  void ordinaEsercizi(Long dayId, OrdineRequestDto request);

  /** @return al massimo 100 sessioni dello storico, dalla più recente */
  List<SessioneResponseDto> storico(Long id);
}
