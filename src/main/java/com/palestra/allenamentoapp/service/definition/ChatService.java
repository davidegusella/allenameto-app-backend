package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.MessaggioRequestDto;
import com.palestra.allenamentoapp.dto.request.SchedaInChatRequestDto;
import com.palestra.allenamentoapp.dto.response.ConversazioneResponseDto;
import com.palestra.allenamentoapp.dto.response.MessaggioResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import java.util.List;

/**
 * Chat private tra due utenti, indicate dallo username dell'altro. Gli eventi arrivano anche sul WebSocket.
 */
public interface ChatService {

  /** @return le chat dell'utente collegato con almeno un messaggio, dalla più recente */
  List<ConversazioneResponseDto> conversazioni();

  /**
   * @param primaDi id del messaggio più vecchio già caricato, null per gli ultimi
   * @return una pagina di messaggi, dal più recente; vuota se la chat non è ancora iniziata
   */
  List<MessaggioResponseDto> messaggi(String username, Long primaDi);

  /** @return il messaggio inviato; la chat nasce con il primo messaggio */
  MessaggioResponseDto invia(String username, MessaggioRequestDto request);

  /** @return il messaggio con la scheda personale o il post indicato, che deve avere almeno un esercizio */
  MessaggioResponseDto inviaScheda(String username, SchedaInChatRequestDto request);

  /** @return la versione attuale della scheda personale inviata nel messaggio, per i due utenti della chat */
  SchedaResponseDto schedaRicevuta(Long messaggioId);

  /** @return la copia, tra le schede del destinatario, della scheda personale inviata nel messaggio */
  SchedaResponseDto importaSchedaRicevuta(Long messaggioId);

  /** Segna come letti i messaggi della chat con {@code username} */
  void segnaLetti(String username);

  /** Elimina per tutti un messaggio dell'utente collegato */
  void elimina(Long messaggioId);

  /** Elimina le chat dell'utente con tutti i loro messaggi, prima di eliminarne l'account */
  void eliminaTuttoDellUtente(Long userId);
}
