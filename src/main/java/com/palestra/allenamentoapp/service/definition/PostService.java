package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.response.PostResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.service.support.OrdineClassifica;
import java.util.List;

/** Bacheca: pubblicazione delle schede come post, importazione, like ed eliminazione. */
public interface PostService {

  /**
   * @param planId scheda dell'utente collegato, con almeno un esercizio in almeno una giornata
   * @return il post con la copia della scheda in questo momento
   */
  PostResponseDto pubblica(Long planId);

  /** @return al massimo 50 post degli altri utenti, dal più recente */
  List<PostResponseDto> perTe();

  /** @return al massimo 50 post dell'utente collegato, nella classifica richiesta */
  List<PostResponseDto> bacheca(OrdineClassifica ordine);

  /** @return al massimo 100 post di tutti gli utenti, compreso quello collegato, nella classifica richiesta */
  List<PostResponseDto> classifica(OrdineClassifica ordine);

  /** @return il post, con like e copia dell'utente collegato */
  PostResponseDto post(Long postId);

  /** @return la nuova scheda dell'utente collegato, copia di quella del post */
  SchedaResponseDto importa(Long postId);

  /**
   * Sostituisce il contenuto di una copia con quello del post: le modifiche fatte alla copia si perdono.
   *
   * @param planId copia dell'utente collegato di una versione della stessa scheda
   * @return la copia aggiornata, con lo stesso id
   * @throws com.palestra.allenamentoapp.exception.BadRequestException se la scheda non è una copia di questa scheda
   */
  SchedaResponseDto sostituisci(Long postId, Long planId);

  /**
   * Elimina un post dell'utente collegato con like, commenti e importazioni; le copie già importate restano.
   *
   * @throws com.palestra.allenamentoapp.exception.ResourceNotFoundException se il post non esiste o è di un altro
   */
  void elimina(Long postId);

  /** Come {@code elimina}, per tutte le versioni pubblicate di una scheda: va chiamato prima di eliminarla */
  void eliminaDellaScheda(Long planId);

  /**
   * Account eliminato: i suoi post come in {@code elimina}, i suoi like, importazioni e commenti,
   * con i contatori dei post degli altri aggiornati. Le copie importate dagli altri restano
   */
  void eliminaTuttoDellUtente(Long userId);

  /**
   * Like dell'utente collegato: un secondo like non conta.
   *
   * @return il post con il numero di like aggiornato
   * @throws com.palestra.allenamentoapp.exception.BadRequestException se il post è dell'utente collegato
   */
  PostResponseDto mettiLike(Long postId);

  /** @return il post con il numero di like aggiornato; togliere un like mai messo non fa nulla */
  PostResponseDto togliLike(Long postId);
}
