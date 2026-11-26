package com.palestra.allenamentoapp.chat;

/** Evento di Spring pubblicato dal service: {@code evento} va inviato a {@code utenteId} dopo il salvataggio */
public record NotificaChat(Long utenteId, EventoChat evento) {}
