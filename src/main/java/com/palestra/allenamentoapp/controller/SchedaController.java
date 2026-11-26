package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.NomeRequestDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.service.definition.SchedaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Schede di allenamento dell'utente collegato. */
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class SchedaController {

  private final SchedaService schedaService;

  @GetMapping
  public ResponseEntity<List<SchedaResponseDto>> listaSchede() {
    return ResponseEntity.ok(schedaService.listaSchede());
  }

  @PostMapping
  public ResponseEntity<SchedaResponseDto> creaScheda(@Valid @RequestBody NomeRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(schedaService.creaScheda(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<SchedaResponseDto> rinominaScheda(
      @PathVariable Long id, @Valid @RequestBody NomeRequestDto request) {
    return ResponseEntity.ok(schedaService.rinominaScheda(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminaScheda(@PathVariable Long id) {
    schedaService.eliminaScheda(id);
    return ResponseEntity.noContent().build();
  }
}
