package com.palestra.allenamentoapp.service.support;

import com.palestra.allenamentoapp.exception.ResourceNotFoundException;
import com.palestra.allenamentoapp.model.PostComment;
import com.palestra.allenamentoapp.model.WorkoutPost;
import com.palestra.allenamentoapp.repository.PostCommentRepository;
import com.palestra.allenamentoapp.repository.WorkoutPostRepository;
import com.palestra.allenamentoapp.security.UtenteCorrente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Unico punto in cui i service leggono post e commenti della bacheca.
 * I post sono visibili a tutti; un commento si può modificare solo se è dell'utente collegato.
 */
@Component
@RequiredArgsConstructor
public class RisorseBacheca {

  private final WorkoutPostRepository postRepo;
  private final PostCommentRepository commentRepo;

  public WorkoutPost post(Long id) {
    return postRepo.findById(id).orElseThrow(() -> postNonTrovato(id));
  }

  /** Il post di un altro risulta "non trovato" (404), come le risorse di {@link RisorseUtente} */
  public WorkoutPost mioPost(Long id) {
    return postRepo.findByIdAndAuthorId(id, UtenteCorrente.id()).orElseThrow(() -> postNonTrovato(id));
  }

  private static ResourceNotFoundException postNonTrovato(Long id) {
    return new ResourceNotFoundException("Post non trovato: " + id);
  }

  /** Il commento di un altro risulta "non trovato" (404), come le risorse di {@link RisorseUtente} */
  public PostComment mioCommento(Long id) {
    return commentRepo.findByIdAndAuthorId(id, UtenteCorrente.id())
        .orElseThrow(() -> new ResourceNotFoundException("Commento non trovato: " + id));
  }
}
