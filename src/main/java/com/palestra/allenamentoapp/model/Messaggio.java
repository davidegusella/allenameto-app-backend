package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Messaggio di una chat: un testo oppure una scheda inviata (vedi {@link SchedaInviata}).
 * Il mittente lo può eliminare per tutti: resta in chat senza contenuto, come segnaposto "Messaggio eliminato".
 */
@Entity
@Table(name = "messaggio")
@Getter
@NoArgsConstructor
public class Messaggio {

  public static final int LUNGHEZZA_MASSIMA = 1000;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "conversazione_id")
  private Conversazione conversazione;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "mittente_id")
  private AppUser mittente;

  @Column(name = "testo", length = LUNGHEZZA_MASSIMA)
  private String text;

  @Embedded
  private SchedaInviata scheda;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  public static Messaggio nuovo(Conversazione conversazione, AppUser mittente, String text) {
    Messaggio messaggio = di(conversazione, mittente);
    messaggio.text = text;
    return messaggio;
  }

  public static Messaggio conScheda(Conversazione conversazione, AppUser mittente, SchedaInviata scheda) {
    Messaggio messaggio = di(conversazione, mittente);
    messaggio.scheda = scheda;
    return messaggio;
  }

  private static Messaggio di(Conversazione conversazione, AppUser mittente) {
    Messaggio messaggio = new Messaggio();
    messaggio.conversazione = conversazione;
    messaggio.mittente = mittente;
    messaggio.createdAt = Instant.now();
    return messaggio;
  }

  public boolean eDi(Long userId) {
    return mittente.getId().equals(userId);
  }

  public boolean isEliminato() {
    return text == null && scheda == null;
  }

  public void elimina() {
    text = null;
    scheda = null;
  }
}
