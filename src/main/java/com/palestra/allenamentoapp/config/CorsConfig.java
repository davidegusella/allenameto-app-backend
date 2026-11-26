package com.palestra.allenamentoapp.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configurazione CORS: serve solo quando l'app gira nel browser (Flutter web).
 *
 * L'app mobile non è soggetta a CORS. Le origini ammesse si leggono dalla
 * variabile CORS_ORIGINS, separate da virgola, per esempio "http://localhost:[*]".
 */
@Configuration
public class CorsConfig {

  /** @param origini origini ammesse, separate da virgola (vuoto = nessuna) */
  @Bean
  CorsConfigurationSource corsConfigurationSource(@Value("${app.cors-origins:}") String origini) {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(origini(origini));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("Content-Type", "Authorization"));

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", config);
    return source;
  }

  /** @return le origini ammesse, lette da un testo separato da virgole; usate anche dal WebSocket della chat */
  static List<String> origini(String testo) {
    List<String> origini = new ArrayList<>();
    for (String origine : testo.split(",")) {
      String pulita = origine.trim();
      if (!pulita.isEmpty()) {
        origini.add(pulita);
      }
    }
    return origini;
  }
}
