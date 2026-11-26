package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.CommentoRequestDto;
import com.palestra.allenamentoapp.dto.response.CommentoResponseDto;
import java.util.List;

/** Commenti ai post della bacheca. */
public interface CommentoService {

  /** @return i commenti del post, dal più vecchio */
  List<CommentoResponseDto> commenti(Long postId);

  /** @return il commento scritto dall'utente collegato */
  CommentoResponseDto commenta(Long postId, CommentoRequestDto request);

  /** Elimina un commento dell'utente collegato */
  void elimina(Long commentoId);
}
