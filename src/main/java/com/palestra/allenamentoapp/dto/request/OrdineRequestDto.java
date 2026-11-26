package com.palestra.allenamentoapp.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Nuovo ordine delle giornate di una scheda o degli esercizi di una giornata.
 *
 * Esempio: { "ids": [5, 3, 4] } significa che l'elemento 5 diventa il primo.
 *
 * @param ids id di tutti gli elementi, nel nuovo ordine
 */
public record OrdineRequestDto(@NotNull List<@NotNull Long> ids) {}
