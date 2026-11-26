package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.LoginRequestDto;
import com.palestra.allenamentoapp.dto.request.RegistrazioneRequestDto;
import com.palestra.allenamentoapp.dto.request.ReimpostaPasswordRequestDto;
import com.palestra.allenamentoapp.dto.response.AuthResponseDto;
import com.palestra.allenamentoapp.dto.response.UtenteResponseDto;
import com.palestra.allenamentoapp.service.definition.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Registrazione, accesso e dati dell'utente collegato.
 * register, login e reset-password sono aperti a tutti (vedi SecurityConfig); me richiede il token.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<AuthResponseDto> registra(@Valid @RequestBody RegistrazioneRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.registra(request));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponseDto> accedi(@Valid @RequestBody LoginRequestDto request) {
    return ResponseEntity.ok(authService.accedi(request));
  }

  /** "Password dimenticata?": nuova password per l'account con questa email, senza token */
  @PostMapping("/reset-password")
  public ResponseEntity<Void> reimpostaPassword(@Valid @RequestBody ReimpostaPasswordRequestDto request) {
    authService.reimpostaPassword(request);
    return ResponseEntity.noContent().build();
  }

  /** L'app lo chiama all'avvio per controllare che il token salvato sia ancora valido */
  @GetMapping("/me")
  public ResponseEntity<UtenteResponseDto> utenteCollegato() {
    return ResponseEntity.ok(authService.utenteCollegato());
  }
}
