package com.palestra.allenamentoapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Punto di avvio del backend.
 *
 * UserDetailsServiceAutoConfiguration è esclusa: gli utenti sono nel database e accedono con il token JWT
 * (vedi {@link com.palestra.allenamentoapp.security.JwtFilter}), non con l'utente in memoria di Spring.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class AllenamentoAppApplication {

  public static void main(String[] args) {
    SpringApplication.run(AllenamentoAppApplication.class, args);
  }
}
