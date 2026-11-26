package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.Conversazione;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConversazioneRepository extends JpaRepository<Conversazione, Long> {

  Optional<Conversazione> findByUtenteAIdAndUtenteBId(Long utenteAId, Long utenteBId);

  /** @return la chat tra i due utenti, in qualunque ordine siano passati */
  default Optional<Conversazione> traUtenti(Long uno, Long altro) {
    return findByUtenteAIdAndUtenteBId(Math.min(uno, altro), Math.max(uno, altro));
  }

  /** @return le chat dell'utente con almeno un messaggio, dalla più recente */
  @EntityGraph(attributePaths = {"utenteA", "utenteB", "ultimoMessaggio", "ultimoMessaggio.mittente"})
  @Query("""
      select c from Conversazione c
      where (c.utenteA.id = :utenteId or c.utenteB.id = :utenteId) and c.ultimoMessaggio is not null
      order by c.aggiornataIl desc, c.id desc""")
  List<Conversazione> elencoDi(@Param("utenteId") Long utenteId);

  @Modifying
  @Query("delete from Conversazione c where c.utenteA.id = :utenteId or c.utenteB.id = :utenteId")
  void eliminaDellUtente(@Param("utenteId") Long utenteId);
}
