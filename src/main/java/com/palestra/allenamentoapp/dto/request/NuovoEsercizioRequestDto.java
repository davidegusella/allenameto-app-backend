package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.model.WeightMode;
import com.palestra.allenamentoapp.validation.Carico;
import com.palestra.allenamentoapp.validation.NomeElemento;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Dati per aggiungere un nuovo esercizio a una giornata.
 *
 * Esempio: { "name": "Panca piana", "weightMode": "PER_SIDE", "setCount": 3, "repsMin": 8,
 *            "repsMax": 10, "targetWeight": 20, "restSeconds": 120, "notes": "..." }
 *
 * @param setCount numero di serie da creare
 * @param targetWeight carico di partenza di ogni serie
 * @param restSeconds recupero in secondi
 */
public record NuovoEsercizioRequestDto(
    @NomeElemento String name,
    @NotNull WeightMode weightMode,
    @Min(1) @Max(Exercise.SERIE_MASSIME) int setCount,
    @Min(1) @Max(Exercise.RIPETIZIONI_MASSIME) int repsMin,
    @Min(1) @Max(Exercise.RIPETIZIONI_MASSIME) int repsMax,
    @Carico BigDecimal targetWeight,
    @Min(0) @Max(Exercise.RECUPERO_MASSIMO) int restSeconds,
    @NotNull @Size(max = Exercise.LUNGHEZZA_NOTE) String notes) {}
