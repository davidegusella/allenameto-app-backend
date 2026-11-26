package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.PostLike;
import java.util.Collection;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

  boolean existsByPostIdAndUserId(Long postId, Long userId);

  /** @return le righe cancellate: 0 se la persona non aveva messo like */
  @Modifying
  @Query("delete from PostLike l where l.post.id = :postId and l.user.id = :userId")
  int togli(@Param("postId") Long postId, @Param("userId") Long userId);

  /** @return tra {@code postIds}, quelli a cui la persona ha messo like, con una sola query */
  @Query("select l.post.id from PostLike l where l.user.id = :userId and l.post.id in :postIds")
  Set<Long> idPostPiaciuti(@Param("userId") Long userId, @Param("postIds") Collection<Long> postIds);

  @Modifying
  @Query("delete from PostLike x where x.post.id in :postIds")
  void eliminaDeiPost(@Param("postIds") Collection<Long> postIds);

  @Modifying
  @Query("delete from PostLike x where x.user.id = :userId")
  void eliminaDellUtente(@Param("userId") Long userId);
}
