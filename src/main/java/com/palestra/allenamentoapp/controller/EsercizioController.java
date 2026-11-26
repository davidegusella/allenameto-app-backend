package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.ModificaEsercizioRequestDto;
import com.palestra.allenamentoapp.dto.request.NuovoEsercizioRequestDto;
import com.palestra.allenamentoapp.dto.request.OrdineRequestDto;
import com.palestra.allenamentoapp.dto.response.EsercizioResponseDto;
import com.palestra.allenamentoapp.dto.response.SessioneResponseDto;
import com.palestra.allenamentoapp.service.definition.EsercizioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Esercizi delle giornate dell'utente collegato, con le loro serie e lo storico. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EsercizioController {

  private final EsercizioService esercizioService;

  @PostMapping("/days/{id}/exercises")
  public ResponseEntity<EsercizioResponseDto> aggiungiEsercizio(
      @PathVariable Long id, @Valid @RequestBody NuovoEsercizioRequestDto request) {
    return ResponseEntity.ok(esercizioService.aggiungiEsercizio(id, request));
  }

  @PutMapping("/exercises/{id}")
  public ResponseEntity<EsercizioResponseDto> modificaEsercizio(
      @PathVariable Long id, @Valid @RequestBody ModificaEsercizioRequestDto request) {
    return ResponseEntity.ok(esercizioService.modificaEsercizio(id, request));
  }

  @GetMapping("/exercises/{id}/history")
  public ResponseEntity<List<SessioneResponseDto>> storico(@PathVariable Long id) {
    return ResponseEntity.ok(esercizioService.storico(id));
  }

  @DeleteMapping("/exercises/{id}")
  public ResponseEntity<Void> eliminaEsercizio(@PathVariable Long id) {
    esercizioService.eliminaEsercizio(id);
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/days/{id}/exercise-order")
  public ResponseEntity<Void> ordinaEsercizi(@PathVariable Long id, @Valid @RequestBody OrdineRequestDto request) {
    esercizioService.ordinaEsercizi(id, request);
    return ResponseEntity.ok().build();
  }
}
