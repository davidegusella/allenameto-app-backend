package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.Messaggio;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessaggioRepository extends JpaRepository<Messaggio, Long> {

  /** @return una pagina di messaggi più vecchi di {@code primaDi}, dal più recente */
  @EntityGraph(attributePaths = "mittente")
  List<Messaggio> findByConversazioneIdAndIdLessThanOrderByIdDesc(Long conversazioneId, Long primaDi, Pageable pagina);

  @EntityGraph(attributePaths = {"mittente", "conversazione.utenteA", "conversazione.utenteB"})
  Optional<Messaggio> findByIdAndMittenteId(Long id, Long mittenteId);

  /** @return il messaggio, se fa parte di una chat dell'utente */
  @EntityGraph(attributePaths = {"mittente", "conversazione.utenteA", "conversazione.utenteB"})
  @Query("""
      select m from Messaggio m
      where m.id = :id and (m.conversazione.utenteA.id = :utenteId or m.conversazione.utenteB.id = :utenteId)""")
  Optional<Messaggio> dellaChatDi(@Param("id") Long id, @Param("utenteId") Long utenteId);

  interface NonLettiDellaChat {
    Long getConversazioneId();

    Long getTotale();
  }

  /**
   * @return per ogni chat dell'utente con messaggi da leggere, quanti messaggi dell'altro sono più recenti
   *     dell'ultimo letto (esclusi gli eliminati), con una sola query
   */
  @Query("""
      select c.id as conversazioneId, count(m) as totale from Messaggio m join m.conversazione c
      where (c.utenteA.id = :utenteId or c.utenteB.id = :utenteId)
        and m.mittente.id <> :utenteId and (m.text is not null or m.scheda.nome is not null)
        and m.id > case when c.utenteA.id = :utenteId then c.lettoDaA else c.lettoDaB end
      group by c.id""")
  List<NonLettiDellaChat> nonLetti(@Param("utenteId") Long utenteId);

  @Modifying
  @Query("""
      delete from Messaggio m where m.conversazione.id in
        (select c.id from Conversazione c where c.utenteA.id = :utenteId or c.utenteB.id = :utenteId)""")
  void eliminaDelleChatDi(@Param("utenteId") Long utenteId);
}
