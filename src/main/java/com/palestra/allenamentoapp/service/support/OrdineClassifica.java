package com.palestra.allenamentoapp.service.support;

import com.palestra.allenamentoapp.model.WorkoutPost;
import com.palestra.allenamentoapp.repository.WorkoutPostRepository;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Classifiche dei post (pattern Strategy): ogni valore sa quale query usare per la Bacheca,
 * con i soli post dell'utente collegato, e per la Classifica di tutto il social.
 * Per un nuovo ordine basta aggiungere un valore.
 */
public enum OrdineClassifica {
  IMPORTATE(
      WorkoutPostRepository::findTop50ByAuthorIdOrderByImportCountDescIdDesc,
      repo -> repo.findTop100ByImportCountGreaterThanOrderByImportCountDescIdDesc(0)),
  PIACIUTE(
      WorkoutPostRepository::findTop50ByAuthorIdOrderByLikeCountDescIdDesc,
      repo -> repo.findTop100ByLikeCountGreaterThanOrderByLikeCountDescIdDesc(0));

  private final BiFunction<WorkoutPostRepository, Long, List<WorkoutPost>> mieiPost;
  private final Function<WorkoutPostRepository, List<WorkoutPost>> tutti;

  OrdineClassifica(
      BiFunction<WorkoutPostRepository, Long, List<WorkoutPost>> mieiPost,
      Function<WorkoutPostRepository, List<WorkoutPost>> tutti) {
    this.mieiPost = mieiPost;
    this.tutti = tutti;
  }

  /** @return i post dell'autore, anche senza importazioni o like */
  public List<WorkoutPost> mieiPost(WorkoutPostRepository repo, Long authorId) {
    return mieiPost.apply(repo, authorId);
  }

  /** @return i post di tutti gli utenti con almeno un'importazione o un like */
  public List<WorkoutPost> tutti(WorkoutPostRepository repo) {
    return tutti.apply(repo);
  }
}
