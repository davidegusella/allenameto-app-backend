package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.support.ApiDiTest;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Test del WebSocket della chat su un server vero: autenticazione e arrivo degli eventi.
 */
// Server vero su una porta libera: il WebSocket non passa da MockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatSocketTest extends TestDiIntegrazione {

  @LocalServerPort int porta;

  /** Raccoglie gli eventi ricevuti sul WebSocket */
  static class Eventi extends TextWebSocketHandler {
    final BlockingQueue<String> ricevuti = new LinkedBlockingQueue<>();

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
      ricevuti.add(message.getPayload());
    }
  }

  WebSocketSession collega(String token, Eventi eventi) throws Exception {
    String indirizzo = "ws://localhost:" + porta + "/ws/chat?token=" + token;
    return new StandardWebSocketClient().execute(eventi, indirizzo).get(5, TimeUnit.SECONDS);
  }

  JsonNode prossimo(Eventi eventi) throws Exception {
    String evento = eventi.ricevuti.poll(5, TimeUnit.SECONDS);
    assertThat(evento).as("evento ricevuto sul WebSocket").isNotNull();
    return json.readTree(evento);
  }

  @Test
  void connectionWithoutAValidTokenIsRefused() {
    assertThatThrownBy(() -> collega("non-valido", new Eventi())).isInstanceOf(ExecutionException.class);
  }

  @Test
  void sentMessagesReadsAndDeletionsArePushedToBothUsers() throws Exception {
    String io = ApiDiTest.nomeCasuale();
    String tokenIo = api.token(io);
    String lui = ApiDiTest.nomeCasuale();
    String tokenLui = api.token(lui);
    Eventi mieiEventi = new Eventi();
    Eventi suoiEventi = new Eventi();

    try (WebSocketSession mia = collega(tokenIo, mieiEventi); WebSocketSession sua = collega(tokenLui, suoiEventi)) {
      long id = api.call(tokenIo, "POST", "/chat/" + lui + "/messaggi", Map.of("text", "Ciao"), 201)
          .get("id").asLong();

      JsonNode arrivato = prossimo(suoiEventi);
      assertThat(arrivato.get("tipo").asText()).isEqualTo("NUOVO");
      assertThat(arrivato.get("messaggio").get("text").asText()).isEqualTo("Ciao");
      assertThat(arrivato.get("messaggio").get("conPersona").asText()).isEqualTo(io);
      assertThat(prossimo(mieiEventi).get("messaggio").get("conPersona").asText()).isEqualTo(lui);

      api.call(tokenLui, "POST", "/chat/" + io + "/letti", null, 204);
      JsonNode letti = prossimo(mieiEventi);
      assertThat(letti.get("tipo").asText()).isEqualTo("LETTI");
      assertThat(letti.get("conPersona").asText()).isEqualTo(lui);
      assertThat(letti.get("finoA").asLong()).isEqualTo(id);

      api.call(tokenIo, "DELETE", "/chat/messaggi/" + id, null, 204);
      JsonNode eliminato = prossimo(suoiEventi);
      assertThat(eliminato.get("tipo").asText()).isEqualTo("ELIMINATO");
      assertThat(eliminato.get("conPersona").asText()).isEqualTo(io);
      assertThat(eliminato.get("id").asLong()).isEqualTo(id);
    }
  }
}
