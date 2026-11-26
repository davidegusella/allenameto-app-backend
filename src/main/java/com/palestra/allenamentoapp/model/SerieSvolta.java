package com.palestra.allenamentoapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/**
 * Ripetizioni e kg di una serie in una sessione dello storico ({@link ExerciseLog}).
 */
@Embeddable
public record SerieSvolta(
    @Column(nullable = false) int reps,
    @Column(nullable = false, precision = 8, scale = 2) BigDecimal weight) {

  public static SerieSvolta di(ExerciseSet serie) {
    return new SerieSvolta(serie.getReps(), serie.getWeight());
  }
}
