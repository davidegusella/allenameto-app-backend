package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.request.CoachRequestDto;
import com.palestra.allenamentoapp.dto.request.MessaggioCoachDto;
import com.palestra.allenamentoapp.dto.response.CoachResponseDto;
import com.palestra.allenamentoapp.exception.BadRequestException;
import com.palestra.allenamentoapp.exception.CoachException;
import com.palestra.allenamentoapp.model.ExerciseLog;
import com.palestra.allenamentoapp.security.UtenteCorrente;
import com.palestra.allenamentoapp.service.definition.CoachService;
import com.palestra.allenamentoapp.service.support.ClientGemini;
import com.palestra.allenamentoapp.service.support.ContestoCoach;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Non è transazionale: la risposta di Gemini richiede qualche secondo e non tengo aperta una transazione
 * per tutto quel tempo. I dati dell'utente li legge {@link ContestoCoach} nella sua transazione.
 */
@Service
public class CoachServiceImpl implements CoachService {

  static final String ISTRUZIONI = """
      Sei il Coach AI di un'app per tenere il diario degli allenamenti in palestra.
      Rispondi sempre in italiano, in modo chiaro, pratico e conciso: poche frasi o un breve elenco.
      Dai consigli su allenamento, tecnica degli esercizi, progressione dei carichi, recupero,
      organizzazione della scheda e alimentazione sportiva di base.
      Non fare diagnosi mediche e non consigliare farmaci: se l'utente parla di dolore o infortuni,
      suggerisci di rivolgersi a un medico o a un fisioterapista.
      Se la domanda non riguarda l'allenamento o il benessere, spiega gentilmente che puoi aiutare solo su questi temi.
      Quando sono utili, usa i dati dell'utente riportati qui sotto e cita i suoi esercizi.
      Scrivi testo semplice senza Markdown: niente asterischi, niente titoli con #; per gli elenchi usa il trattino.

      DATI DELL'UTENTE
      """;

  private final ClientGemini gemini;
  private final ContestoCoach contesto;
  private final int domandeAlGiorno;

  /**
   * Domande già fatte oggi da ogni utente. Sta in memoria: al riavvio del server i conteggi ripartono,
   * cosa accettabile per un limite che serve solo a non esaurire la quota gratuita
   */
  private final Map<Long, DomandeDelGiorno> domande = new ConcurrentHashMap<>();

  record DomandeDelGiorno(LocalDate giorno, int totale) {}

  public CoachServiceImpl(
      ClientGemini gemini, ContestoCoach contesto, @Value("${app.coach.domande-al-giorno:30}") int domandeAlGiorno) {
    this.gemini = gemini;
    this.contesto = contesto;
    this.domandeAlGiorno = domandeAlGiorno;
  }

  @Override
  public CoachResponseDto chiedi(CoachRequestDto request) {
    List<MessaggioCoachDto> messaggi = request.messaggi();
    MessaggioCoachDto ultimo = messaggi.get(messaggi.size() - 1);
    if (!MessaggioCoachDto.UTENTE.equals(ultimo.ruolo())) {
      throw new BadRequestException("L'ultimo messaggio deve essere una domanda dell'utente.");
    }

    Long utenteId = UtenteCorrente.id();
    LocalDate oggi = ExerciseLog.oggi();
    if (domandeDiOggi(utenteId, oggi) >= domandeAlGiorno) {
      throw CoachException.limiteGiornaliero(domandeAlGiorno);
    }

    String risposta = gemini.rispondi(ISTRUZIONI + contesto.descrivi(utenteId), messaggi);
    // Conto la domanda solo se il coach ha risposto: un errore di Gemini non consuma il limite
    registraDomanda(utenteId, oggi);
    return new CoachResponseDto(risposta);
  }

  private int domandeDiOggi(Long utenteId, LocalDate oggi) {
    DomandeDelGiorno fatte = domande.get(utenteId);
    if (fatte == null || !fatte.giorno().equals(oggi)) {
      return 0;
    }
    return fatte.totale();
  }

  /** compute aggiorna il conteggio in modo atomico anche con più richieste insieme dello stesso utente */
  private void registraDomanda(Long utenteId, LocalDate oggi) {
    domande.compute(utenteId, (id, fatte) -> {
      if (fatte == null || !fatte.giorno().equals(oggi)) {
        return new DomandeDelGiorno(oggi, 1);
      }
      return new DomandeDelGiorno(oggi, fatte.totale() + 1);
    });
  }
}
