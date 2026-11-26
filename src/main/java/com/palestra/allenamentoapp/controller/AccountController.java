package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.ModificaAccountRequestDto;
import com.palestra.allenamentoapp.dto.request.PasswordRequestDto;
import com.palestra.allenamentoapp.dto.response.UtenteResponseDto;
import com.palestra.allenamentoapp.service.definition.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Account dell'utente collegato: username ed email, password ed eliminazione. */
@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

  private final AccountService accountService;

  @PutMapping
  public ResponseEntity<UtenteResponseDto> modifica(@Valid @RequestBody ModificaAccountRequestDto request) {
    return ResponseEntity.ok(accountService.modifica(request));
  }

  @PutMapping("/password")
  public ResponseEntity<Void> cambiaPassword(@Valid @RequestBody PasswordRequestDto request) {
    accountService.cambiaPassword(request);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping
  public ResponseEntity<Void> elimina() {
    accountService.elimina();
    return ResponseEntity.noContent().build();
  }
}
