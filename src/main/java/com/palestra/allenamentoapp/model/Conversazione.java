package com.palestra.allenamentoapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Chat privata tra due utenti.
 *
 * La coppia è salvata in ordine di id (utenteA ha l'id minore), così ne esiste una sola per coppia.
 * I metodi pubblici ricevono l'id di uno dei due e nascondono questa distinzione.
 */
@Entity
@Table(name = "conversazione")
@Getter
@NoArgsConstructor
public class Conversazione {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "utente_a_id")
  private AppUser utenteA;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "utente_b_id")
  private AppUser utenteB;

  /** Null finché non c'è il primo messaggio: la chat non compare negli elenchi */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "ultimo_messaggio_id")
  private Messaggio ultimoMessaggio;

  @Column(nullable = false)
  private Instant aggiornataIl;

  @Column(name = "letto_da_a", nullable = false)
  private long lettoDaA;

  @Column(name = "letto_da_b", nullable = false)
  private long lettoDaB;

  public static Conversazione nuova(AppUser uno, AppUser altro) {
    Conversazione conversazione = new Conversazione();
    boolean inOrdine = uno.getId() < altro.getId();
    conversazione.utenteA = inOrdine ? uno : altro;
    conversazione.utenteB = inOrdine ? altro : uno;
    conversazione.aggiornataIl = Instant.now();
    return conversazione;
  }

  /** @return l'altro utente della chat, visto da {@code idUtente} */
  public AppUser interlocutore(Long idUtente) {
    return eUtenteA(idUtente) ? utenteB : utenteA;
  }

  /** Il messaggio diventa l'ultimo della chat; chi lo scrive lo ha già letto */
  public void registra(Messaggio messaggio) {
    ultimoMessaggio = messaggio;
    aggiornataIl = messaggio.getCreatedAt();
    segnaLetto(messaggio.getMittente().getId());
  }

  /** @return true se {@code idUtente} aveva messaggi non letti, ora segnati come letti */
  public boolean segnaLetto(Long idUtente) {
    long ultimo = ultimoMessaggio == null ? 0 : ultimoMessaggio.getId();
    if (lettoDa(idUtente) == ultimo) {
      return false;
    }
    if (eUtenteA(idUtente)) {
      lettoDaA = ultimo;
    } else {
      lettoDaB = ultimo;
    }
    return true;
  }

  /** @return l'id dell'ultimo messaggio letto da {@code idUtente} */
  public long lettoDa(Long idUtente) {
    return eUtenteA(idUtente) ? lettoDaA : lettoDaB;
  }

  /** @return l'id dell'ultimo messaggio letto dall'altro utente, per le spunte di {@code idUtente} */
  public long lettoDallAltro(Long idUtente) {
    return eUtenteA(idUtente) ? lettoDaB : lettoDaA;
  }

  private boolean eUtenteA(Long idUtente) {
    return utenteA.getId().equals(idUtente);
  }
}
