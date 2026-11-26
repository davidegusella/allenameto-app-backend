package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.chat.EventoChat;
import com.palestra.allenamentoapp.chat.NotificaChat;
import com.palestra.allenamentoapp.dto.request.MessaggioRequestDto;
import com.palestra.allenamentoapp.dto.request.SchedaInChatRequestDto;
import com.palestra.allenamentoapp.dto.response.ConversazioneResponseDto;
import com.palestra.allenamentoapp.dto.response.MessaggioResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.exception.BadRequestException;
import com.palestra.allenamentoapp.exception.ResourceNotFoundException;
import com.palestra.allenamentoapp.mapper.ChatMapper;
import com.palestra.allenamentoapp.mapper.PostMapper;
import com.palestra.allenamentoapp.mapper.SchedaMapper;
import com.palestra.allenamentoapp.model.AppUser;
import com.palestra.allenamentoapp.model.Conversazione;
import com.palestra.allenamentoapp.model.Messaggio;
import com.palestra.allenamentoapp.model.SchedaInviata;
import com.palestra.allenamentoapp.model.WorkoutPlan;
import com.palestra.allenamentoapp.model.WorkoutPost;
import com.palestra.allenamentoapp.repository.ConversazioneRepository;
import com.palestra.allenamentoapp.repository.MessaggioRepository.NonLettiDellaChat;
import com.palestra.allenamentoapp.repository.MessaggioRepository;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository;
import com.palestra.allenamentoapp.security.UtenteCorrente;
import com.palestra.allenamentoapp.service.definition.ChatService;
import com.palestra.allenamentoapp.service.support.CopiaScheda;
import com.palestra.allenamentoapp.service.support.RisorseBacheca;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatServiceImpl implements ChatService {

  private static final int MESSAGGI_PER_PAGINA = 30;
  private static final String SCHEDA_ELIMINATA =
      "Questa scheda di allenamento non può più essere usata perché è stata eliminata.";

  private final ConversazioneRepository conversazioneRepo;
  private final MessaggioRepository messaggioRepo;
  private final RisorseUtente risorse;
  private final ChatMapper mapper;
  private final ApplicationEventPublisher eventi;
  private final RisorseBacheca bacheca;
  private final WorkoutPlanRepository planRepo;
  private final SchedaMapper schedaMapper;
  private final PostMapper postMapper;
  private final CopiaScheda copiaScheda;

  @Override
  @Transactional(readOnly = true)
  public List<ConversazioneResponseDto> conversazioni() {
    Long mioId = UtenteCorrente.id();
    Map<Long, Long> nonLetti = messaggioRepo.nonLetti(mioId).stream()
        .collect(Collectors.toMap(NonLettiDellaChat::getConversazioneId, NonLettiDellaChat::getTotale));
    return conversazioneRepo.elencoDi(mioId).stream()
        .map(chat -> mapper.toDto(chat, mioId, nonLetti.getOrDefault(chat.getId(), 0L)))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<MessaggioResponseDto> messaggi(String username, Long primaDi) {
    AppUser altro = interlocutore(username);
    PageRequest pagina = PageRequest.of(0, MESSAGGI_PER_PAGINA);
    long limite = primaDi == null ? Long.MAX_VALUE : primaDi;
    return conversazioneRepo.traUtenti(UtenteCorrente.id(), altro.getId())
        .map(chat -> messaggioRepo.findByConversazioneIdAndIdLessThanOrderByIdDesc(chat.getId(), limite, pagina))
        .orElse(List.of())
        .stream()
        .map(messaggio -> mapper.toDto(messaggio, altro))
        .toList();
  }

  @Override
  public MessaggioResponseDto invia(String username, MessaggioRequestDto request) {
    String testo = request.text().trim();
    return consegna(username, (chat, io) -> Messaggio.nuovo(chat, io, testo));
  }

  @Override
  public MessaggioResponseDto inviaScheda(String username, SchedaInChatRequestDto request) {
    SchedaInviata scheda = request.planId() != null ? schedaPersonale(request.planId()) : post(request.postId());
    return consegna(username, (chat, io) -> Messaggio.conScheda(chat, io, scheda));
  }

  private SchedaInviata schedaPersonale(Long planId) {
    WorkoutPlan plan = risorse.scheda(planId);
    plan.richiediEsercizi("Aggiungi almeno un esercizio prima di inviare la scheda.");
    return SchedaInviata.della(plan);
  }

  private SchedaInviata post(Long postId) {
    WorkoutPost post = bacheca.post(postId);
    return SchedaInviata.delPost(post, postMapper.scheda(post).name());
  }

  /** Salva il messaggio creato da {@code nuovo} nella chat con {@code username} (che nasce col primo messaggio) e lo notifica */
  private MessaggioResponseDto consegna(String username, BiFunction<Conversazione, AppUser, Messaggio> nuovo) {
    AppUser altro = interlocutore(username);
    AppUser io = risorse.utente();
    Conversazione chat = conversazioneRepo.traUtenti(io.getId(), altro.getId())
        .orElseGet(() -> conversazioneRepo.save(Conversazione.nuova(io, altro)));
    Messaggio messaggio = messaggioRepo.save(nuovo.apply(chat, io));
    chat.registra(messaggio);

    MessaggioResponseDto perMe = mapper.toDto(messaggio, altro);
    notifica(altro, new EventoChat.Nuovo(mapper.toDto(messaggio, io)));
    // Anche al mittente: lo vedono subito gli altri suoi dispositivi
    notifica(io, new EventoChat.Nuovo(perMe));
    return perMe;
  }

  @Override
  @Transactional(readOnly = true)
  public SchedaResponseDto schedaRicevuta(Long messaggioId) {
    return schedaMapper.toDto(schedaDelMessaggio(messaggioScheda(messaggioId)));
  }

  @Override
  public SchedaResponseDto importaSchedaRicevuta(Long messaggioId) {
    Messaggio messaggio = messaggioScheda(messaggioId);
    if (messaggio.eDi(UtenteCorrente.id())) {
      throw new BadRequestException("Questa scheda è già tua.");
    }
    SchedaResponseDto originale = schedaMapper.toDto(schedaDelMessaggio(messaggio));
    WorkoutPlan copia = copiaScheda.nuovaCopia(risorse.riferimentoUtente(), originale);
    copia.ricevutaDa(messaggio.getMittente().getUsername());
    return schedaMapper.toDto(planRepo.save(copia));
  }

  /** @return il messaggio {@code messaggioId} di una chat dell'utente, se contiene una scheda personale */
  private Messaggio messaggioScheda(Long messaggioId) {
    return messaggioRepo.dellaChatDi(messaggioId, UtenteCorrente.id())
        .filter(messaggio -> messaggio.getScheda() != null && messaggio.getScheda().ePersonale())
        .orElseThrow(() -> messaggioNonTrovato(messaggioId));
  }

  /** La scheda è del mittente: se l'ha eliminata il messaggio non si può più usare */
  private WorkoutPlan schedaDelMessaggio(Messaggio messaggio) {
    return planRepo.findByIdAndOwnerId(messaggio.getScheda().getPlanId(), messaggio.getMittente().getId())
        .orElseThrow(() -> new ResourceNotFoundException(SCHEDA_ELIMINATA));
  }

  @Override
  public void segnaLetti(String username) {
    AppUser altro = interlocutore(username);
    Long mioId = UtenteCorrente.id();
    conversazioneRepo.traUtenti(mioId, altro.getId())
        .filter(chat -> chat.segnaLetto(mioId))
        .ifPresent(chat -> notifica(altro, new EventoChat.Letti(chat.interlocutore(altro.getId()).getUsername(),
            chat.lettoDa(mioId))));
  }

  @Override
  public void elimina(Long messaggioId) {
    Long mioId = UtenteCorrente.id();
    Messaggio messaggio = messaggioRepo.findByIdAndMittenteId(messaggioId, mioId)
        .orElseThrow(() -> messaggioNonTrovato(messaggioId));
    if (messaggio.isEliminato()) {
      return;
    }
    messaggio.elimina();

    Conversazione chat = messaggio.getConversazione();
    AppUser altro = chat.interlocutore(mioId);
    notifica(altro, new EventoChat.Eliminato(messaggio.getMittente().getUsername(), messaggioId));
    notifica(messaggio.getMittente(), new EventoChat.Eliminato(altro.getUsername(), messaggioId));
  }

  @Override
  public void eliminaTuttoDellUtente(Long userId) {
    messaggioRepo.eliminaDelleChatDi(userId);
    conversazioneRepo.eliminaDellUtente(userId);
  }

  private static ResourceNotFoundException messaggioNonTrovato(Long id) {
    return new ResourceNotFoundException("Messaggio non trovato: " + id);
  }

  /** @return l'utente {@code username}, che deve essere diverso da chi scrive */
  private AppUser interlocutore(String username) {
    AppUser altro = risorse.utentePerUsername(username);
    if (altro.getId().equals(UtenteCorrente.id())) {
      throw new BadRequestException("Non puoi scrivere a te stesso.");
    }
    return altro;
  }

  private void notifica(AppUser destinatario, EventoChat evento) {
    eventi.publishEvent(new NotificaChat(destinatario.getId(), evento));
  }
}
