package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.PostImport;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostImportRepository extends JpaRepository<PostImport, Long> {

  boolean existsByPostIdAndUserId(Long postId, Long userId);

  @Modifying
  @Query("delete from PostImport x where x.post.id in :postIds")
  void eliminaDeiPost(@Param("postIds") Collection<Long> postIds);

  @Modifying
  @Query("delete from PostImport x where x.user.id = :userId")
  void eliminaDellUtente(@Param("userId") Long userId);
}
