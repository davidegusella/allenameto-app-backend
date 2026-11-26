package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.WorkoutPlan;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Schede di allenamento. Le letture filtrano per proprietario: la scheda di un altro utente
 * risulta "non trovata", così non si scopre nemmeno che esiste.
 */
public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {

  /** Schede dell'utente, dalla più recente alla più vecchia (l'id cresce a ogni nuova scheda) */
  List<WorkoutPlan> findAllByOwnerIdOrderByIdDesc(Long ownerId);

  Optional<WorkoutPlan> findByIdAndOwnerId(Long id, Long ownerId);

  /** Coppia (scheda, post): la versione più recente della scheda da cui è stata importata */
  interface NuovaVersione {
    Long getPlanId();

    Long getPostId();
  }

  /** Copia importata dall'utente, con il post da cui viene e la sua famiglia di versioni */
  interface CopiaImportata {
    Long getPlanId();

    Long getPostId();

    Long getSourcePlanId();
  }

  /** @return per ogni copia dell'utente con una versione più recente, l'ultima pubblicata */
  @Query("""
      select pl.id as planId, max(nuovo.id) as postId
      from WorkoutPlan pl, WorkoutPost nuovo
      where pl.owner.id = :ownerId
        and nuovo.sourcePlanId = pl.importedSourcePlanId
        and nuovo.id > pl.importedPostId
      group by pl.id""")
  List<NuovaVersione> nuoveVersioni(@Param("ownerId") Long ownerId);

  /** @return le copie dell'utente che appartengono alle famiglie indicate, dalla più vecchia */
  @Query("""
      select pl.id as planId, pl.importedPostId as postId, pl.importedSourcePlanId as sourcePlanId
      from WorkoutPlan pl
      where pl.owner.id = :ownerId and pl.importedSourcePlanId in :famiglie
      order by pl.id""")
  List<CopiaImportata> copie(@Param("ownerId") Long ownerId, @Param("famiglie") Collection<Long> famiglie);

  /** Un utente ha cambiato username: le copie dei suoi post e delle schede inviate in chat mostrano quello nuovo */
  @Modifying
  @Query("update WorkoutPlan pl set pl.importedFrom = :nuovo where pl.importedFrom = :vecchio")
  void rinominaAutore(@Param("vecchio") String vecchio, @Param("nuovo") String nuovo);
}
