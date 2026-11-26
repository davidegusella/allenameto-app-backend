package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Utente registrato. Ogni utente vede e modifica solo le proprie schede.
 *
 * La tabella si chiama app_user e non user perché "user" è una parola riservata
 * in alcuni database.
 */
@Entity
@Table(name = "app_user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppUser {

  public static final int LUNGHEZZA_USERNAME = 30;
  public static final int LUNGHEZZA_EMAIL = 254;

  /** BCrypt usa al massimo 72 byte: con 64 caratteri la password resta entro il limite */
  public static final int PASSWORD_MIN = 8;
  public static final int PASSWORD_MAX = 64;
  public static final String PASSWORD_REGOLA = "da " + PASSWORD_MIN + " a " + PASSWORD_MAX + " caratteri";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** Nome pubblico, unico, salvato in minuscolo (per esempio "davide") */
  @Column(nullable = false, length = LUNGHEZZA_USERNAME, unique = true)
  private String username;

  /** Email usata per accedere, unica, salvata in minuscolo */
  @Column(nullable = false, length = LUNGHEZZA_EMAIL, unique = true)
  private String email;

  /** Password cifrata con BCrypt: la password vera non viene mai salvata */
  @Column(nullable = false, length = 100)
  private String passwordHash;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  /** Username ed email vanno passati già normalizzati (vedi CredenzialiUtente) */
  public static AppUser nuovo(String username, String email, String passwordHash) {
    AppUser user = new AppUser();
    user.username = username;
    user.email = email;
    user.passwordHash = passwordHash;
    user.createdAt = Instant.now();
    return user;
  }

  public void cambiaUsername(String nuovo) {
    username = nuovo;
  }

  public void cambiaEmail(String nuova) {
    email = nuova;
  }

  public void cambiaPasswordHash(String nuovo) {
    passwordHash = nuovo;
  }
}
