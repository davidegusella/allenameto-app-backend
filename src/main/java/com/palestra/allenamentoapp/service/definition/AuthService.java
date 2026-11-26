package com.palestra.allenamentoapp.service.definition;

import com.palestra.allenamentoapp.dto.request.LoginRequestDto;
import com.palestra.allenamentoapp.dto.request.RegistrazioneRequestDto;
import com.palestra.allenamentoapp.dto.request.ReimpostaPasswordRequestDto;
import com.palestra.allenamentoapp.dto.response.AuthResponseDto;
import com.palestra.allenamentoapp.dto.response.UtenteResponseDto;

/** Registrazione, accesso e dati dell'utente collegato. */
public interface AuthService {

  /** @return il token e i dati del nuovo utente, già collegato */
  AuthResponseDto registra(RegistrazioneRequestDto request);

  AuthResponseDto accedi(LoginRequestDto request);

  /**
   * Cambia la password dell'account con questa email, senza chiedere quella attuale.
   *
   * @throws com.palestra.allenamentoapp.exception.ResourceNotFoundException se l'email non è registrata
   * @throws com.palestra.allenamentoapp.exception.BadRequestException se la password è uguale a quella attuale
   */
  void reimpostaPassword(ReimpostaPasswordRequestDto request);

  UtenteResponseDto utenteCollegato();
}
