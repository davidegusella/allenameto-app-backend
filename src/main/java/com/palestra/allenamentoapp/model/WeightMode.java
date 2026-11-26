package com.palestra.allenamentoapp.model;

/**
 * Modalità con cui viene registrato il carico di un esercizio.
 * Viene scelta alla creazione dell'esercizio e non cambia più.
 */
public enum WeightMode {
  /** Peso totale, per esempio bilanciere con i dischi */
  TOTAL,
  /** Peso di un solo lato, per esempio i dischi caricati su un lato della macchina */
  PER_SIDE,
  /** Peso di un solo manubrio */
  PER_DUMBBELL
}
