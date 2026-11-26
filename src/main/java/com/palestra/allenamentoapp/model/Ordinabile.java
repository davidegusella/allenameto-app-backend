package com.palestra.allenamentoapp.model;

/**
 * Elemento con una posizione scelta dall'utente dentro la lista del suo "padre":
 * le giornate di una scheda e gli esercizi di una giornata.
 */
public interface Ordinabile {

  Long getId();

  int getPosition();

  void setPosition(int position);
}
