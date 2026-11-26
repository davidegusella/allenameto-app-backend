package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.response.PostResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.service.definition.PostService;
import com.palestra.allenamentoapp.service.support.OrdineClassifica;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Bacheca: pubblicazione, elenco, importazione e like dei post. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PostController {

  private final PostService postService;

  @PostMapping("/plans/{id}/publish")
  public ResponseEntity<PostResponseDto> pubblica(@PathVariable Long id) {
    return ResponseEntity.status(HttpStatus.CREATED).body(postService.pubblica(id));
  }

  @GetMapping("/posts/per-te")
  public ResponseEntity<List<PostResponseDto>> perTe() {
    return ResponseEntity.ok(postService.perTe());
  }

  /** Un valore di ordine sconosciuto viene rifiutato con 400 dal GlobalExceptionHandler */
  @GetMapping("/posts/mine")
  public ResponseEntity<List<PostResponseDto>> bacheca(
      @RequestParam(defaultValue = "IMPORTATE") OrdineClassifica ordine) {
    return ResponseEntity.ok(postService.bacheca(ordine));
  }

  @GetMapping("/posts/classifica")
  public ResponseEntity<List<PostResponseDto>> classifica(
      @RequestParam(defaultValue = "PIACIUTE") OrdineClassifica ordine) {
    return ResponseEntity.ok(postService.classifica(ordine));
  }

  @GetMapping("/posts/{id}")
  public ResponseEntity<PostResponseDto> post(@PathVariable Long id) {
    return ResponseEntity.ok(postService.post(id));
  }

  @DeleteMapping("/posts/{id}")
  public ResponseEntity<Void> elimina(@PathVariable Long id) {
    postService.elimina(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping(value = "/posts/{id}/import", params = "!replace")
  public ResponseEntity<SchedaResponseDto> importa(@PathVariable Long id) {
    return ResponseEntity.status(HttpStatus.CREATED).body(postService.importa(id));
  }

  /** Con ?replace=idScheda la copia esistente viene aggiornata invece di crearne una nuova */
  @PostMapping(value = "/posts/{id}/import", params = "replace")
  public ResponseEntity<SchedaResponseDto> sostituisci(@PathVariable Long id, @RequestParam("replace") Long planId) {
    return ResponseEntity.ok(postService.sostituisci(id, planId));
  }

  /** PUT e DELETE sono idempotenti: ripetere la stessa richiesta non cambia il numero di like */
  @PutMapping("/posts/{id}/like")
  public ResponseEntity<PostResponseDto> mettiLike(@PathVariable Long id) {
    return ResponseEntity.ok(postService.mettiLike(id));
  }

  @DeleteMapping("/posts/{id}/like")
  public ResponseEntity<PostResponseDto> togliLike(@PathVariable Long id) {
    return ResponseEntity.ok(postService.togliLike(id));
  }
}
