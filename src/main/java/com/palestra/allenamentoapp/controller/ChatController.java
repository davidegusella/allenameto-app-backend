package com.palestra.allenamentoapp.controller;

import com.palestra.allenamentoapp.dto.request.MessaggioRequestDto;
import com.palestra.allenamentoapp.dto.request.SchedaInChatRequestDto;
import com.palestra.allenamentoapp.dto.response.ConversazioneResponseDto;
import com.palestra.allenamentoapp.dto.response.MessaggioResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.service.definition.ChatService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Chat private: ogni chat si indica con lo username dell'altro utente. Un messaggio è un testo o una scheda inviata.
 * I nuovi messaggi, le letture e le eliminazioni arrivano anche sul WebSocket /ws/chat.
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

  private final ChatService chatService;

  @GetMapping("/conversazioni")
  public ResponseEntity<List<ConversazioneResponseDto>> conversazioni() {
    return ResponseEntity.ok(chatService.conversazioni());
  }

  /** Con uno username che non esiste risponde 404: l'app lo usa per verificare una nuova chat */
  @GetMapping("/{username}/messaggi")
  public ResponseEntity<List<MessaggioResponseDto>> messaggi(
      @PathVariable String username, @RequestParam(required = false) Long prima) {
    return ResponseEntity.ok(chatService.messaggi(username, prima));
  }

  @PostMapping("/{username}/messaggi")
  public ResponseEntity<MessaggioResponseDto> invia(
      @PathVariable String username, @Valid @RequestBody MessaggioRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(chatService.invia(username, request));
  }

  @PostMapping("/{username}/schede")
  public ResponseEntity<MessaggioResponseDto> inviaScheda(
      @PathVariable String username, @Valid @RequestBody SchedaInChatRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(chatService.inviaScheda(username, request));
  }

  /** Solo per le schede personali: un post inviato si apre e si importa da /api/posts/{id} */
  @GetMapping("/messaggi/{id}/scheda")
  public ResponseEntity<SchedaResponseDto> schedaRicevuta(@PathVariable Long id) {
    return ResponseEntity.ok(chatService.schedaRicevuta(id));
  }

  @PostMapping("/messaggi/{id}/import")
  public ResponseEntity<SchedaResponseDto> importaSchedaRicevuta(@PathVariable Long id) {
    return ResponseEntity.status(HttpStatus.CREATED).body(chatService.importaSchedaRicevuta(id));
  }

  @PostMapping("/{username}/letti")
  public ResponseEntity<Void> segnaLetti(@PathVariable String username) {
    chatService.segnaLetti(username);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/messaggi/{id}")
  public ResponseEntity<Void> elimina(@PathVariable Long id) {
    chatService.elimina(id);
    return ResponseEntity.noContent().build();
  }
}
