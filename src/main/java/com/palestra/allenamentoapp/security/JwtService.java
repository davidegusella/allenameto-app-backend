package com.palestra.allenamentoapp.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Crea e verifica i token JWT usati per riconoscere l'utente collegato.
 *
 * Il token contiene solo l'id dell'utente (nel campo "sub") e la scadenza,
 * ed è firmato con la chiave app.jwt-secret di application.properties: senza la chiave nessuno
 * può creare un token valido o modificarne uno esistente.
 */
@Service
public class JwtService {

  private static final int BYTE_MINIMI = 32;

  private final SecretKey chiave;
  private final Duration durata;

  /**
   * @param segreto chiave segreta in base64, almeno 32 byte (app.jwt-secret)
   * @param giorniValidita giorni di validità di un token
   * @throws IllegalArgumentException se la chiave non è valida (il server non parte)
   */
  public JwtService(
      @Value("${app.jwt-secret}") String segreto, @Value("${app.jwt-expiration-days}") long giorniValidita) {
    byte[] byteChiave;
    try {
      byteChiave = Decoders.BASE64.decode(segreto);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("app.jwt-secret deve essere un testo in base64.", e);
    }
    if (byteChiave.length < BYTE_MINIMI) {
      throw new IllegalArgumentException(
          "app.jwt-secret deve contenere almeno " + BYTE_MINIMI + " byte. Generalo con: openssl rand -base64 48");
    }
    this.chiave = Keys.hmacShaKeyFor(byteChiave);
    this.durata = Duration.ofDays(giorniValidita);
  }

  /** @return il token firmato, valido per i giorni impostati */
  public String creaToken(Long idUtente) {
    Instant adesso = Instant.now();
    return Jwts.builder()
        .subject(idUtente.toString())
        .issuedAt(Date.from(adesso))
        .expiration(Date.from(adesso.plus(durata)))
        .signWith(chiave)
        .compact();
  }

  /**
   * Verifica firma e scadenza del token e ne legge l'id dell'utente.
   *
   * @param token token ricevuto nell'header Authorization, senza "Bearer "
   * @return l'id dell'utente, oppure null se il token è scaduto, manomesso o non valido
   */
  public Long leggiIdUtente(String token) {
    try {
      String subject = Jwts.parser().verifyWith(chiave).build().parseSignedClaims(token).getPayload().getSubject();
      return Long.valueOf(subject);
    } catch (JwtException | IllegalArgumentException e) {
      // IllegalArgumentException comprende anche NumberFormatException (subject non numerico)
      return null;
    }
  }
}
