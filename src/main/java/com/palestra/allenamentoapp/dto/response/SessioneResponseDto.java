package com.palestra.allenamentoapp.dto.response;

import java.time.LocalDate;
import java.util.List;

/**
 * Sessione dello storico di un esercizio.
 *
 * @param date giorno della sessione, per esempio "2026-11-25"
 * @param sets serie salvate quel giorno, in ordine
 */
public record SessioneResponseDto(LocalDate date, List<SerieSvoltaResponseDto> sets) {}
