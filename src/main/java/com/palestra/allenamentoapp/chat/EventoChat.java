package com.palestra.allenamentoapp.chat;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.palestra.allenamentoapp.dto.response.MessaggioResponseDto;

/**
 * Evento inviato sul WebSocket della chat, in JSON con il campo "tipo",
 * per esempio { "tipo": "LETTI", "conPersona": "davide", "finoA": 42 }.
 * Ogni evento è costruito per chi lo riceve: conPersona è l'altro utente visto da lui.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "tipo")
@JsonSubTypes({
  @JsonSubTypes.Type(EventoChat.Nuovo.class),
  @JsonSubTypes.Type(EventoChat.Letti.class),
  @JsonSubTypes.Type(EventoChat.Eliminato.class)
})
public sealed interface EventoChat {

  @JsonTypeName("NUOVO")
  record Nuovo(MessaggioResponseDto messaggio) implements EventoChat {}

  /** L'altro ha letto i messaggi fino a {@code finoA} */
  @JsonTypeName("LETTI")
  record Letti(String conPersona, long finoA) implements EventoChat {}

  @JsonTypeName("ELIMINATO")
  record Eliminato(String conPersona, Long id) implements EventoChat {}
}
