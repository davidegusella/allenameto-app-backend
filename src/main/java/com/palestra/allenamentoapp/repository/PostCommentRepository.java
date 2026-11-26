package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.PostComment;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostCommentRepository extends JpaRepository<PostComment, Long> {

  @EntityGraph(attributePaths = "author")
  List<PostComment> findAllByPostIdOrderByIdAsc(Long postId);

  Optional<PostComment> findByIdAndAuthorId(Long id, Long authorId);

  @Modifying
  @Query("delete from PostComment x where x.post.id in :postIds")
  void eliminaDeiPost(@Param("postIds") Collection<Long> postIds);

  @Modifying
  @Query("delete from PostComment x where x.author.id = :authorId")
  void eliminaDellAutore(@Param("authorId") Long authorId);

  interface CommentiDelPost {
    Long getPostId();

    Long getTotale();
  }

  /** @return il numero di commenti di ogni post di {@code postIds} che ne ha almeno uno, con una sola query */
  @Query("select c.post.id as postId, count(c) as totale from PostComment c where c.post.id in :postIds group by c.post.id")
  List<CommentiDelPost> contaPerPost(@Param("postIds") Collection<Long> postIds);
}
