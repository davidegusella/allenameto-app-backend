package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.ModificaAccountRequestDto;
import com.palestra.allenamentoapp.dto.request.PasswordRequestDto;
import com.palestra.allenamentoapp.dto.response.UtenteResponseDto;

/** Account dell'utente collegato. */
public interface AccountService {

  /**
   * @return i dati aggiornati; il token resta valido
   * @throws com.palestra.allenamentoapp.exception.ConflictException se username o email sono di un altro utente
   */
  UtenteResponseDto modifica(ModificaAccountRequestDto request);

  /** @throws com.palestra.allenamentoapp.exception.BadRequestException se la password è uguale a quella attuale */
  void cambiaPassword(PasswordRequestDto request);

  /**
   * Elimina l'account con schede, storico, post, like, importazioni e commenti.
   * Le copie che gli altri hanno importato dai suoi post restano.
   */
  void elimina();
}
