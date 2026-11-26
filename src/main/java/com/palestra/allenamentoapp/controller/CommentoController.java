package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.CommentoRequestDto;
import com.palestra.allenamentoapp.dto.response.CommentoResponseDto;
import com.palestra.allenamentoapp.service.definition.CommentoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Commenti ai post della bacheca. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentoController {

  private final CommentoService commentoService;

  @GetMapping("/posts/{id}/comments")
  public ResponseEntity<List<CommentoResponseDto>> commenti(@PathVariable Long id) {
    return ResponseEntity.ok(commentoService.commenti(id));
  }

  @PostMapping("/posts/{id}/comments")
  public ResponseEntity<CommentoResponseDto> commenta(
      @PathVariable Long id, @Valid @RequestBody CommentoRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(commentoService.commenta(id, request));
  }

  @DeleteMapping("/comments/{id}")
  public ResponseEntity<Void> elimina(@PathVariable Long id) {
    commentoService.elimina(id);
    return ResponseEntity.noContent().build();
  }
}
