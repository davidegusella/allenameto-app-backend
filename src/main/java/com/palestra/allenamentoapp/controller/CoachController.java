package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.CoachRequestDto;
import com.palestra.allenamentoapp.dto.response.CoachResponseDto;
import com.palestra.allenamentoapp.service.definition.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Coach AI: l'app invia la conversazione e riceve la risposta alla domanda più recente. */
@RestController
@RequestMapping("/api/coach")
@RequiredArgsConstructor
public class CoachController {

  private final CoachService coachService;

  @PostMapping
  public ResponseEntity<CoachResponseDto> chiedi(@Valid @RequestBody CoachRequestDto request) {
    return ResponseEntity.ok(coachService.chiedi(request));
  }
}
