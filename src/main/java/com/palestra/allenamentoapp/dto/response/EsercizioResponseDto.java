package com.palestra.allenamentoapp.dto.response;

import com.palestra.allenamentoapp.model.WeightMode;
import java.util.List;

/**
 * Esercizio di una giornata con le sue serie.
 *
 * @param restSeconds recupero in secondi
 * @param sets serie con gli ultimi valori, in ordine
 */
public record EsercizioResponseDto(
    Long id,
    String name,
    WeightMode weightMode,
    int repsMin,
    int repsMax,
    int restSeconds,
    String notes,
    List<SerieResponseDto> sets) {}
