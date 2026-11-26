package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.NomeRequestDto;
import com.palestra.allenamentoapp.dto.request.OrdineRequestDto;
import com.palestra.allenamentoapp.dto.response.GiornataResponseDto;
import com.palestra.allenamentoapp.service.definition.GiornataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Giornate delle schede dell'utente collegato. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GiornataController {

  private final GiornataService giornataService;

  @PostMapping("/plans/{id}/days")
  public ResponseEntity<GiornataResponseDto> aggiungiGiornata(
      @PathVariable Long id, @Valid @RequestBody NomeRequestDto request) {
    return ResponseEntity.ok(giornataService.aggiungiGiornata(id, request));
  }

  @PutMapping("/days/{id}")
  public ResponseEntity<GiornataResponseDto> rinominaGiornata(
      @PathVariable Long id, @Valid @RequestBody NomeRequestDto request) {
    return ResponseEntity.ok(giornataService.rinominaGiornata(id, request));
  }

  @DeleteMapping("/days/{id}")
  public ResponseEntity<Void> eliminaGiornata(@PathVariable Long id) {
    giornataService.eliminaGiornata(id);
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/plans/{id}/day-order")
  public ResponseEntity<Void> ordinaGiornate(@PathVariable Long id, @Valid @RequestBody OrdineRequestDto request) {
    giornataService.ordinaGiornate(id, request);
    return ResponseEntity.ok().build();
  }
}
