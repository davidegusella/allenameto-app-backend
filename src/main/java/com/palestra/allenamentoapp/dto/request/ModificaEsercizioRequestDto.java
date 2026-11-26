package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.validation.NomeElemento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Dati per modificare un esercizio: nome, serie con gli ultimi valori, recupero e nota.
 * La modalità di carico non si può cambiare.
 *
 * Esempio: { "name": "Panca piana", "restSeconds": 90, "notes": "...", "sets": [ { "reps": 10, "weight": 20 } ] }
 *
 * @param restSeconds recupero in secondi
 * @param sets tutte le serie nel nuovo ordine: sostituiscono quelle salvate
 */
public record ModificaEsercizioRequestDto(
    @NomeElemento String name,
    @Min(0) @Max(Exercise.RECUPERO_MASSIMO) int restSeconds,
    @NotNull @Size(max = Exercise.LUNGHEZZA_NOTE) String notes,
    // @Valid fa controllare anche i campi di ogni serie della lista
    @NotNull @Size(min = 1, max = Exercise.SERIE_MASSIME) List<@NotNull @Valid SerieRequestDto> sets) {}
