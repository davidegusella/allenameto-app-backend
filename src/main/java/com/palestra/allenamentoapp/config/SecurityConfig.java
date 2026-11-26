package com.palestra.allenamentoapp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.palestra.allenamentoapp.dto.response.ErrorResponseDto;
import com.palestra.allenamentoapp.exception.UnauthorizedException;
import com.palestra.allenamentoapp.security.JwtFilter;
import com.palestra.allenamentoapp.security.JwtService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configurazione di Spring Security.
 *
 * Registrazione, accesso, recupero della password e WebSocket della chat sono aperti a tutti; ogni altra
 * richiesta deve contenere l'header "Authorization: Bearer <token>", letto da {@link JwtFilter}.
 */
@Configuration
public class SecurityConfig {

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService, ObjectMapper json)
      throws Exception {
    return http
        // CSRF protegge i form dei siti con cookie di sessione: qui non ci sono né form né cookie
        .csrf(AbstractHttpConfigurer::disable)
        // Configurazione di CorsConfig
        .cors(Customizer.withDefaults())
        // Nessuna sessione lato server: ogni richiesta porta con sé il token
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            // Le richieste OPTIONS sono i controlli CORS del browser: non contengono il token
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login", "/api/auth/reset-password")
            .permitAll()
            // Il WebSocket della chat verifica il token da sé (JwtHandshakeInterceptor), dall'indirizzo
            .requestMatchers(HttpMethod.GET, WebSocketConfig.INDIRIZZO_CHAT).permitAll()
            // Le pagine di errore interne di Spring non devono chiedere di nuovo l'accesso
            .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
            .anyRequest().authenticated())
        // Senza un token valido rispondo 401 con lo stesso formato JSON degli altri errori
        .exceptionHandling(errori -> errori.authenticationEntryPoint((request, response, ex) -> {
          response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
          response.setContentType("application/json;charset=UTF-8");
          json.writeValue(response.getWriter(),
              ErrorResponseDto.di(HttpStatus.UNAUTHORIZED, UnauthorizedException.ACCESSO_RICHIESTO));
        }))
        .addFilterBefore(new JwtFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
