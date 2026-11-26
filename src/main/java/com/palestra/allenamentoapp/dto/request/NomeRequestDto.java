package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.validation.NomeElemento;

/**
 * Nome di una scheda o di una giornata, usato sia per crearle sia per rinominarle.
 *
 * Esempio: { "name": "Giorno 1" }
 */
public record NomeRequestDto(@NomeElemento String name) {}
