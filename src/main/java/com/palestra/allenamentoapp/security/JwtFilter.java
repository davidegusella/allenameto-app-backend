package com.palestra.allenamentoapp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro che legge il token JWT di ogni richiesta.
 *
 * Se l'header "Authorization: Bearer <token>" contiene un token valido,
 * salva l'id dell'utente nel SecurityContext: da lì lo leggono i service
 * tramite {@link UtenteCorrente}. Se il token manca o non è valido non fa nulla:
 * sarà SecurityConfig a rispondere 401 per gli indirizzi che richiedono l'accesso.
 *
 * Non è un @Component: lo crea SecurityConfig, altrimenti Spring Boot
 * lo registrerebbe una seconda volta come filtro generico.
 */
public class JwtFilter extends OncePerRequestFilter {

  private static final String PREFISSO = "Bearer ";

  private final JwtService jwtService;

  public JwtFilter(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith(PREFISSO)) {
      Long idUtente = jwtService.leggiIdUtente(header.substring(PREFISSO.length()));
      if (idUtente != null) {
        // Con tre parametri il token di Spring risulta "autenticato"; non ci sono ruoli, quindi la lista è vuota
        var autenticazione = new UsernamePasswordAuthenticationToken(idUtente, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(autenticazione);
      }
    }
    chain.doFilter(request, response);
  }
}
