package com.palestra.allenamentoapp.chat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * WebSocket della chat (/ws/chat): tiene le connessioni aperte di ogni utente (anche più dispositivi)
 * e vi invia gli eventi. Serve solo ad avvisare l'app: i messaggi si inviano con le API REST,
 * quello che arriva dal client viene ignorato.
 */
@Component
public class NotificheChat extends TextWebSocketHandler {

  private static final Logger log = LoggerFactory.getLogger(NotificheChat.class);
  private static final int ATTESA_INVIO_MS = 5_000;
  private static final int CODA_MASSIMA_BYTE = 512 * 1024;

  private final Map<Long, Set<WebSocketSession>> connessioni = new ConcurrentHashMap<>();
  private final ObjectWriter scrittore;

  public NotificheChat(ObjectMapper json) {
    this.scrittore = json.writerFor(EventoChat.class);
  }

  @Override
  public void afterConnectionEstablished(WebSocketSession session) {
    // Il decoratore serializza gli invii: una sessione non accetta due messaggi insieme da thread diversi
    WebSocketSession sicura = new ConcurrentWebSocketSessionDecorator(session, ATTESA_INVIO_MS, CODA_MASSIMA_BYTE);
    connessioni.computeIfAbsent(JwtHandshakeInterceptor.idUtente(session), id -> ConcurrentHashMap.newKeySet())
        .add(sicura);
  }

  @Override
  public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
    connessioni.computeIfPresent(JwtHandshakeInterceptor.idUtente(session), (id, sessioni) -> {
      sessioni.removeIf(s -> s.getId().equals(session.getId()));
      return sessioni.isEmpty() ? null : sessioni;
    });
  }

  /** Invio solo dopo il commit: l'app non riceve mai un messaggio che poi non risulta salvato */
  @TransactionalEventListener
  public void inoltra(NotificaChat notifica) {
    Set<WebSocketSession> sessioni = connessioni.get(notifica.utenteId());
    if (sessioni == null) {
      return;
    }
    TextMessage testo;
    try {
      testo = new TextMessage(scrittore.writeValueAsString(notifica.evento()));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Evento della chat non serializzabile", e);
    }
    for (WebSocketSession sessione : sessioni) {
      try {
        sessione.sendMessage(testo);
      } catch (IOException | RuntimeException e) {
        // Connessione caduta: la chiusura la toglie dall'elenco, l'app recupera ricaricando
        log.debug("Invio sul WebSocket non riuscito", e);
      }
    }
  }
}
