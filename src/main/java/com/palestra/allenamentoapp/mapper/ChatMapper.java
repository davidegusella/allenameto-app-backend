package com.palestra.allenamentoapp.mapper;

import com.palestra.allenamentoapp.dto.response.ConversazioneResponseDto;
import com.palestra.allenamentoapp.dto.response.MessaggioResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaInviataResponseDto;
import com.palestra.allenamentoapp.model.AppUser;
import com.palestra.allenamentoapp.model.Conversazione;
import com.palestra.allenamentoapp.model.Messaggio;
import com.palestra.allenamentoapp.model.SchedaInviata;
import org.springframework.stereotype.Component;

/** Va chiamato dentro una transazione: legge gli username degli utenti */
@Component
public class ChatMapper {

  /** @param conPersona l'altro utente della chat, visto da chi riceve il messaggio */
  public MessaggioResponseDto toDto(Messaggio messaggio, AppUser conPersona) {
    return new MessaggioResponseDto(
        messaggio.getId(),
        conPersona.getUsername(),
        messaggio.getMittente().getUsername(),
        messaggio.getText(),
        toDto(messaggio.getScheda()),
        messaggio.isEliminato(),
        messaggio.getCreatedAt());
  }

  private SchedaInviataResponseDto toDto(SchedaInviata scheda) {
    if (scheda == null) {
      return null;
    }
    return new SchedaInviataResponseDto(scheda.getPlanId(), scheda.getPostId(), scheda.getNome(), scheda.getAutore());
  }

  public ConversazioneResponseDto toDto(Conversazione conversazione, Long idUtente, long nonLetti) {
    AppUser altro = conversazione.interlocutore(idUtente);
    return new ConversazioneResponseDto(
        altro.getUsername(),
        toDto(conversazione.getUltimoMessaggio(), altro),
        nonLetti,
        conversazione.lettoDallAltro(idUtente));
  }
}
