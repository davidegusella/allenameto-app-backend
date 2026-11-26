package com.palestra.allenamentoapp.util;

import com.palestra.allenamentoapp.exception.BadRequestException;
import com.palestra.allenamentoapp.model.Ordinabile;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ordine degli elementi {@link Ordinabile}: giornate di una scheda ed esercizi di una giornata.
 */
public final class OrdineUtils {

  private OrdineUtils() {}

  /** @return la posizione per un nuovo elemento in fondo: la massima + 1, oppure 0 se la lista è vuota */
  public static int posizioneInFondo(List<? extends Ordinabile> elementi) {
    int risultato = 0;
    for (Ordinabile elemento : elementi) {
      risultato = Math.max(risultato, elemento.getPosition() + 1);
    }
    return risultato;
  }

  /**
   * Assegna a ogni elemento come posizione il suo indice in {@code nuovoOrdine}.
   *
   * @param nuovoOrdine id di tutti gli elementi, ognuno una volta, nel nuovo ordine
   * @throws BadRequestException se mancano elementi, ce ne sono di estranei o ripetuti
   */
  public static void riordina(List<? extends Ordinabile> elementi, List<Long> nuovoOrdine) {
    Set<Long> idAttuali = new HashSet<>();
    for (Ordinabile elemento : elementi) {
      idAttuali.add(elemento.getId());
    }
    Set<Long> idRichiesti = new HashSet<>(nuovoOrdine);
    // Un Set non contiene duplicati: se ha meno elementi della lista, c'erano id ripetuti
    if (idRichiesti.size() != nuovoOrdine.size() || !idRichiesti.equals(idAttuali)) {
      throw new BadRequestException("L'ordine deve contenere tutti gli elementi una sola volta.");
    }

    for (Ordinabile elemento : elementi) {
      elemento.setPosition(nuovoOrdine.indexOf(elemento.getId()));
    }
  }
}
