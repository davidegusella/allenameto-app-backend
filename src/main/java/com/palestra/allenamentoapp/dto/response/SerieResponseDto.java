package com.palestra.allenamentoapp.dto.response;

import java.math.BigDecimal;

/**
 * Serie di un esercizio con gli ultimi valori inseriti.
 *
 * @param number numero della serie, da 1 in su
 */
public record SerieResponseDto(Long id, int number, int reps, BigDecimal weight) {}
