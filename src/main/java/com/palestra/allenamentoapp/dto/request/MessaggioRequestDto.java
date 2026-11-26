package com.palestra.allenamentoapp.dto.request;

import com.palestra.allenamentoapp.model.Messaggio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessaggioRequestDto(@NotBlank @Size(max = Messaggio.LUNGHEZZA_MASSIMA) String text) {}
