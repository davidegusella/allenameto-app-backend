package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.response.PostResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.exception.BadRequestException;
import com.palestra.allenamentoapp.exception.ConflictException;
import com.palestra.allenamentoapp.mapper.PostMapper;
import com.palestra.allenamentoapp.mapper.SchedaMapper;
import com.palestra.allenamentoapp.model.PostImport;
import com.palestra.allenamentoapp.model.PostLike;
import com.palestra.allenamentoapp.model.WorkoutPlan;
import com.palestra.allenamentoapp.model.WorkoutPost;
import com.palestra.allenamentoapp.repository.PostCommentRepository.CommentiDelPost;
import com.palestra.allenamentoapp.repository.PostCommentRepository;
import com.palestra.allenamentoapp.repository.PostImportRepository;
import com.palestra.allenamentoapp.repository.PostLikeRepository;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository.CopiaImportata;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository;
import com.palestra.allenamentoapp.repository.WorkoutPostRepository;
import com.palestra.allenamentoapp.security.UtenteCorrente;
import com.palestra.allenamentoapp.service.definition.PostService;
import com.palestra.allenamentoapp.service.support.ContenutoScheda;
import com.palestra.allenamentoapp.service.support.CopiaScheda;
import com.palestra.allenamentoapp.service.support.OrdineClassifica;
import com.palestra.allenamentoapp.service.support.RisorseBacheca;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PostServiceImpl implements PostService {

  private final WorkoutPostRepository postRepo;
  private final PostImportRepository importRepo;
  private final PostLikeRepository likeRepo;
  private final PostCommentRepository commentRepo;
  private final WorkoutPlanRepository planRepo;
  private final RisorseUtente risorse;
  private final RisorseBacheca bacheca;
  private final SchedaMapper schedaMapper;
  private final PostMapper postMapper;
  private final CopiaScheda copiaScheda;

  @Override
  public PostResponseDto pubblica(Long planId) {
    WorkoutPlan plan = risorse.scheda(planId);
    plan.richiediEsercizi("Aggiungi almeno un esercizio prima di pubblicare.");
    SchedaResponseDto scheda = schedaMapper.toDto(plan);
    verificaNonGiaPubblicata(plan, ContenutoScheda.di(scheda));
    String copia = postMapper.contenuto(scheda);
    return perUtente(postRepo.save(WorkoutPost.nuovo(plan.getOwner(), plan.getId(), copia)));
  }

  /**
   * Una scheda uguale a un post esistente non si ripubblica: la bacheca avrebbe due post identici.
   * Si confronta con l'ultima versione della scheda e, per una copia, con il post da cui è stata importata.
   */
  private void verificaNonGiaPubblicata(WorkoutPlan plan, ContenutoScheda contenuto) {
    WorkoutPost ultimaVersione = postRepo.findTopBySourcePlanIdOrderByIdDesc(plan.getId()).orElse(null);
    if (ultimaVersione != null && contenuto.equals(contenutoDi(ultimaVersione))) {
      throw new ConflictException("Hai già pubblicato questa scheda così com'è. Modificala per pubblicare una nuova versione.");
    }
    // Il post da cui è stata importata può essere stato eliminato: in quel caso non c'è nulla da confrontare
    WorkoutPost originale = plan.getImportedPostId() == null ? null : postRepo.findById(plan.getImportedPostId()).orElse(null);
    if (originale != null && contenuto.equals(contenutoDi(originale))) {
      throw new ConflictException("La scheda è uguale a quella di @" + plan.getImportedFrom()
          + " da cui l'hai importata. Modificala prima di pubblicarla.");
    }
  }

  private ContenutoScheda contenutoDi(WorkoutPost post) {
    return ContenutoScheda.di(postMapper.scheda(post));
  }

  @Override
  @Transactional(readOnly = true)
  public List<PostResponseDto> perTe() {
    return perUtente(postRepo.findTop50ByAuthorIdNotOrderByIdDesc(UtenteCorrente.id()));
  }

  @Override
  @Transactional(readOnly = true)
  public List<PostResponseDto> bacheca(OrdineClassifica ordine) {
    return perUtente(ordine.mieiPost(postRepo, UtenteCorrente.id()));
  }

  @Override
  @Transactional(readOnly = true)
  public List<PostResponseDto> classifica(OrdineClassifica ordine) {
    return perUtente(ordine.tutti(postRepo));
  }

  @Override
  @Transactional(readOnly = true)
  public PostResponseDto post(Long postId) {
    return perUtente(bacheca.post(postId));
  }

  @Override
  public SchedaResponseDto importa(Long postId) {
    WorkoutPost post = bacheca.post(postId);
    return collega(post, copiaScheda.nuovaCopia(risorse.riferimentoUtente(), postMapper.scheda(post)));
  }

  @Override
  public SchedaResponseDto sostituisci(Long postId, Long planId) {
    WorkoutPost post = bacheca.post(postId);
    WorkoutPlan plan = risorse.scheda(planId);
    if (!plan.eCopiaDi(post)) {
      throw new BadRequestException("Questa scheda non è una copia del post.");
    }
    SchedaResponseDto originale = postMapper.scheda(post);
    plan.svuota(originale.name());
    copiaScheda.riempi(plan, originale);
    return collega(post, plan);
  }

  @Override
  public void elimina(Long postId) {
    cancella(List.of(bacheca.mioPost(postId)));
  }

  @Override
  public void eliminaDellaScheda(Long planId) {
    cancella(postRepo.findAllBySourcePlanId(planId));
  }

  @Override
  public void eliminaTuttoDellUtente(Long userId) {
    cancella(postRepo.findAllByAuthorId(userId));
    postRepo.togliLikeDi(userId);
    likeRepo.eliminaDellUtente(userId);
    postRepo.togliImportazioniDi(userId);
    importRepo.eliminaDellUtente(userId);
    commentRepo.eliminaDellAutore(userId);
  }

  /**
   * Elimina i post con like, commenti e importazioni. Le righe collegate si eliminano con una query per tabella;
   * i post con deleteAll, che li toglie anche dagli oggetti già letti nella transazione.
   */
  private void cancella(List<WorkoutPost> posts) {
    // Con una lista vuota la clausola "in" delle query non sarebbe valida su tutti i database
    if (posts.isEmpty()) {
      return;
    }
    List<Long> ids = posts.stream().map(WorkoutPost::getId).toList();
    likeRepo.eliminaDeiPost(ids);
    commentRepo.eliminaDeiPost(ids);
    importRepo.eliminaDeiPost(ids);
    postRepo.deleteAll(posts);
  }

  @Override
  public PostResponseDto mettiLike(Long postId) {
    WorkoutPost post = bacheca.post(postId);
    Long userId = UtenteCorrente.id();
    if (post.eDi(userId)) {
      throw new BadRequestException("Non puoi mettere like ai tuoi post.");
    }
    if (!likeRepo.existsByPostIdAndUserId(postId, userId)) {
      likeRepo.save(new PostLike(post, risorse.riferimentoUtente()));
      postRepo.aumentaLike(postId);
    }
    return postAggiornato(postId);
  }

  @Override
  public PostResponseDto togliLike(Long postId) {
    bacheca.post(postId);
    if (likeRepo.togli(postId, UtenteCorrente.id()) > 0) {
      postRepo.diminuisciLike(postId);
    }
    return postAggiornato(postId);
  }

  /** Rilegge il post: dopo l'aggiornamento del contatore l'oggetto letto prima ha il numero vecchio */
  private PostResponseDto postAggiornato(Long postId) {
    return perUtente(bacheca.post(postId));
  }

  private PostResponseDto perUtente(WorkoutPost post) {
    return perUtente(List.of(post)).get(0);
  }

  /**
   * Aggiunge ai post il numero di commenti e quello che dipende dall'utente collegato
   * (like messo, copia già importata) con tre query in tutto, qualunque sia il numero di post.
   */
  private List<PostResponseDto> perUtente(List<WorkoutPost> elenco) {
    // Con una lista vuota la clausola "in" delle query non sarebbe valida su tutti i database
    if (elenco.isEmpty()) {
      return List.of();
    }
    Long userId = UtenteCorrente.id();
    List<Long> postIds = elenco.stream().map(WorkoutPost::getId).toList();
    Set<Long> piaciuti = likeRepo.idPostPiaciuti(userId, postIds);
    Map<Long, Long> commenti = commentRepo.contaPerPost(postIds).stream()
        .collect(Collectors.toMap(CommentiDelPost::getPostId, CommentiDelPost::getTotale));

    List<Long> famiglie = elenco.stream().map(WorkoutPost::getSourcePlanId).filter(Objects::nonNull).distinct().toList();
    Map<Long, CopiaImportata> copie = famiglie.isEmpty()
        ? Map.of()
        // Le copie arrivano dalla più vecchia: a parità di famiglia resta la più recente
        : planRepo.copie(userId, famiglie).stream()
            .collect(Collectors.toMap(CopiaImportata::getSourcePlanId, Function.identity(), (vecchia, nuova) -> nuova));

    return elenco.stream()
        .map(post -> postMapper.toDto(post, commenti.getOrDefault(post.getId(), 0L).intValue(),
            piaciuti.contains(post.getId()), post.getSourcePlanId() == null ? null : copie.get(post.getSourcePlanId())))
        .toList();
  }

  /** Collega al post la copia già riempita con il suo contenuto e conta l'importazione */
  private SchedaResponseDto collega(WorkoutPost post, WorkoutPlan copia) {
    copia.diventaCopiaDi(post);
    planRepo.save(copia);
    registraImportazione(post);
    return schedaMapper.toDto(copia);
  }

  /** La classifica conta le persone: l'autore e chi ha già importato il post non aumentano il contatore */
  private void registraImportazione(WorkoutPost post) {
    Long userId = UtenteCorrente.id();
    if (post.eDi(userId) || importRepo.existsByPostIdAndUserId(post.getId(), userId)) {
      return;
    }
    importRepo.save(new PostImport(post, risorse.riferimentoUtente()));
    postRepo.aumentaImportazioni(post.getId());
  }
}
