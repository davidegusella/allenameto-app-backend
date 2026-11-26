package com.palestra.allenamentoapp.dto.response;

import java.util.List;

/** Giornata di una scheda con i suoi esercizi, in ordine. */
public record GiornataResponseDto(Long id, String name, List<EsercizioResponseDto> exercises) {}
