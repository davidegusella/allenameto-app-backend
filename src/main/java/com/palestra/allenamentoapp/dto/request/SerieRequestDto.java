package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.validation.Carico;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Valori di una serie: ripetizioni fatte e kg sollevati.
 *
 * @param reps ripetizioni (0 è un valore valido)
 * @param weight carico, al massimo 2 decimali
 */
public record SerieRequestDto(
    @NotNull @Min(0) @Max(Exercise.RIPETIZIONI_MASSIME) Integer reps,
    @Carico BigDecimal weight) {}
