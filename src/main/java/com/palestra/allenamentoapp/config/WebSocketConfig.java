package com.palestra.allenamentoapp.config;

import com.palestra.allenamentoapp.chat.JwtHandshakeInterceptor;
import com.palestra.allenamentoapp.chat.NotificheChat;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket semplice (senza STOMP) con cui il server avvisa l'app degli eventi della chat.
 * Dal browser si collegano solo le origini ammesse da CORS; l'app mobile non invia l'origine.
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

  public static final String INDIRIZZO_CHAT = "/ws/chat";

  private final NotificheChat notifiche;
  private final JwtHandshakeInterceptor autenticazione;

  @Value("${app.cors-origins:}")
  private String origini;

  @Override
  public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
    registry.addHandler(notifiche, INDIRIZZO_CHAT)
        .addInterceptors(autenticazione)
        .setAllowedOriginPatterns(CorsConfig.origini(origini).toArray(String[]::new));
  }
}
