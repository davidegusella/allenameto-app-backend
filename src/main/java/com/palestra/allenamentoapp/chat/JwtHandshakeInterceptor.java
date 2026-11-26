package com.palestra.allenamentoapp.chat;

import com.palestra.allenamentoapp.security.JwtService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Accetta la connessione al WebSocket solo con un token valido, passato come /ws/chat?token=...
 * perché dal browser non si possono aggiungere header alla connessione.
 */
@Component
@RequiredArgsConstructor
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

  private static final String ID_UTENTE = "idUtente";

  private final JwtService jwtService;

  /** @return l'id dell'utente salvato all'apertura della connessione */
  public static Long idUtente(WebSocketSession session) {
    return (Long) session.getAttributes().get(ID_UTENTE);
  }

  @Override
  public boolean beforeHandshake(
      ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Map<String, Object> attributi) {
    String token = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst("token");
    Long idUtente = token == null ? null : jwtService.leggiIdUtente(token);
    if (idUtente == null) {
      response.setStatusCode(HttpStatus.UNAUTHORIZED);
      return false;
    }
    attributi.put(ID_UTENTE, idUtente);
    return true;
  }

  @Override
  public void afterHandshake(
      ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Exception exception) {}
}
