package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.WorkoutPost;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Post della bacheca. Le query caricano anche l'autore (@EntityGraph),
 * così gli username arrivano con la stessa query invece che uno alla volta.
 */
public interface WorkoutPostRepository extends JpaRepository<WorkoutPost, Long> {

  /** Per te: i post degli altri, dal più recente */
  @EntityGraph(attributePaths = "author")
  List<WorkoutPost> findTop50ByAuthorIdNotOrderByIdDesc(Long authorId);

  Optional<WorkoutPost> findByIdAndAuthorId(Long id, Long authorId);

  /** @return l'ultima versione pubblicata della scheda */
  Optional<WorkoutPost> findTopBySourcePlanIdOrderByIdDesc(Long sourcePlanId);

  /** Tutte le versioni pubblicate della scheda */
  List<WorkoutPost> findAllBySourcePlanId(Long sourcePlanId);

  List<WorkoutPost> findAllByAuthorId(Long authorId);

  // Classifiche dei post di un autore; a parità di numero prima il post più recente
  @EntityGraph(attributePaths = "author")
  List<WorkoutPost> findTop50ByAuthorIdOrderByImportCountDescIdDesc(Long authorId);

  @EntityGraph(attributePaths = "author")
  List<WorkoutPost> findTop50ByAuthorIdOrderByLikeCountDescIdDesc(Long authorId);

  // Classifiche di tutto il social: solo i post che superano {@code minimo}
  @EntityGraph(attributePaths = "author")
  List<WorkoutPost> findTop100ByImportCountGreaterThanOrderByImportCountDescIdDesc(int minimo);

  @EntityGraph(attributePaths = "author")
  List<WorkoutPost> findTop100ByLikeCountGreaterThanOrderByLikeCountDescIdDesc(int minimo);

  /** L'incremento avviene nel database: due importazioni contemporanee non si sovrascrivono */
  @Modifying
  @Query("update WorkoutPost p set p.importCount = p.importCount + 1 where p.id = :id")
  void aumentaImportazioni(@Param("id") Long id);

  /** Come aumentaImportazioni. clearAutomatically: il post riletto subito dopo ha il numero aggiornato */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update WorkoutPost p set p.likeCount = p.likeCount + 1 where p.id = :id")
  void aumentaLike(@Param("id") Long id);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update WorkoutPost p set p.likeCount = p.likeCount - 1 where p.id = :id")
  void diminuisciLike(@Param("id") Long id);

  // Account eliminato: i post a cui aveva messo like o che aveva importato perdono una persona.
  // Vanno chiamati prima di eliminare i suoi like e le sue importazioni
  @Modifying
  @Query("update WorkoutPost p set p.likeCount = p.likeCount - 1 where p.id in (select l.post.id from PostLike l where l.user.id = :userId)")
  void togliLikeDi(@Param("userId") Long userId);

  @Modifying
  @Query("update WorkoutPost p set p.importCount = p.importCount - 1 where p.id in (select i.post.id from PostImport i where i.user.id = :userId)")
  void togliImportazioniDi(@Param("userId") Long userId);
}
