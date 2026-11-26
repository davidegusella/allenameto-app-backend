package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.model.Messaggio;
import com.palestra.allenamentoapp.support.ApiDiTest;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di integrazione della chat: invio, elenco con anteprima, non letti, pagine, eliminazione e schede inviate.
 */
class ChatFlowTest extends TestDiIntegrazione {

  String io;
  String tokenIo;
  String lui;
  String tokenLui;

  @BeforeEach
  void preparaUtenti() throws Exception {
    io = ApiDiTest.nomeCasuale();
    tokenIo = api.token(io);
    lui = ApiDiTest.nomeCasuale();
    tokenLui = api.token(lui);
  }

  JsonNode scrivi(String token, String a, String testo) throws Exception {
    return api.call(token, "POST", "/chat/" + a + "/messaggi", Map.of("text", testo), 201);
  }

  JsonNode chatCon(String token, String username) throws Exception {
    return api.trova(token, "/chat/conversazioni", "username", username);
  }

  JsonNode inviaScheda(String token, String a, Map<String, Object> body, int stato) throws Exception {
    return api.call(token, "POST", "/chat/" + a + "/schede", body, stato);
  }

  @Test
  void aPersonalPlanIsSentAndTheRecipientSeesAndImportsItsCurrentVersion() throws Exception {
    long schedaId = api.scheda(tokenIo, "Forza");
    JsonNode inviato = inviaScheda(tokenIo, lui, Map.of("planId", schedaId), 201);
    assertThat(inviato.get("text").isNull()).isTrue();
    assertThat(inviato.get("eliminato").asBoolean()).isFalse();
    assertThat(inviato.get("scheda").get("planId").asLong()).isEqualTo(schedaId);
    assertThat(inviato.get("scheda").get("postId").isNull()).isTrue();
    assertThat(inviato.get("scheda").get("nome").asText()).isEqualTo("Forza");
    assertThat(inviato.get("scheda").get("autore").asText()).isEqualTo(io);
    long id = inviato.get("id").asLong();

    JsonNode suaChat = chatCon(tokenLui, io);
    assertThat(suaChat.get("ultimoMessaggio").get("scheda").get("nome").asText()).isEqualTo("Forza");
    assertThat(suaChat.get("nonLetti").asLong()).isEqualTo(1);

    // Il messaggio è un collegamento: dopo l'invio si vede la scheda com'è adesso
    api.call(tokenIo, "PUT", "/plans/" + schedaId, Map.of("name", "Forza v2"), 200);
    JsonNode ricevuta = api.call(tokenLui, "GET", "/chat/messaggi/" + id + "/scheda", null, 200);
    assertThat(ricevuta.get("name").asText()).isEqualTo("Forza v2");
    assertThat(ricevuta.get("days")).hasSize(1);
    api.call(tokenIo, "GET", "/chat/messaggi/" + id + "/scheda", null, 200);

    JsonNode copia = api.call(tokenLui, "POST", "/chat/messaggi/" + id + "/import", null, 201);
    assertThat(copia.get("id").asLong()).isNotEqualTo(schedaId);
    assertThat(copia.get("name").asText()).isEqualTo("Forza v2");
    assertThat(copia.get("importedFrom").asText()).isEqualTo(io);
    assertThat(copia.get("importedPostId").isNull()).isTrue();
    assertThat(copia.get("days").get(0).get("exercises").get(0).get("name").asText()).isEqualTo("Squat");
    JsonNode suoi = api.call(tokenLui, "GET", "/plans", null, 200);
    assertThat(suoi).hasSize(1);
    assertThat(suoi.get(0).get("id").asLong()).isEqualTo(copia.get("id").asLong());

    JsonNode giaMia = api.call(tokenIo, "POST", "/chat/messaggi/" + id + "/import", null, 400);
    assertThat(giaMia.get("message").asText()).isEqualTo("Questa scheda è già tua.");
  }

  @Test
  void aDeletedPlanCanNoLongerBeOpenedOrImported() throws Exception {
    long schedaId = api.scheda(tokenIo, "Da eliminare");
    long id = inviaScheda(tokenIo, lui, Map.of("planId", schedaId), 201).get("id").asLong();
    api.call(tokenIo, "DELETE", "/plans/" + schedaId, null, 204);

    String avviso = "Questa scheda di allenamento non può più essere usata perché è stata eliminata.";
    assertThat(api.call(tokenLui, "GET", "/chat/messaggi/" + id + "/scheda", null, 404).get("message").asText())
        .isEqualTo(avviso);
    assertThat(api.call(tokenLui, "POST", "/chat/messaggi/" + id + "/import", null, 404).get("message").asText())
        .isEqualTo(avviso);
    // Il messaggio resta in chat con nome e autore
    assertThat(chatCon(tokenLui, io).get("ultimoMessaggio").get("scheda").get("nome").asText()).isEqualTo("Da eliminare");
  }

  @Test
  void aPostIsSentAsALinkToThePost() throws Exception {
    String tokenAutore = api.nuovoUtente();
    long postId = api.nuovoPost(tokenAutore, "Ipertrofia");
    String autore = api.call(tokenAutore, "GET", "/auth/me", null, 200).get("username").asText();

    JsonNode inviato = inviaScheda(tokenIo, lui, Map.of("postId", postId), 201);
    assertThat(inviato.get("scheda").get("postId").asLong()).isEqualTo(postId);
    assertThat(inviato.get("scheda").get("planId").isNull()).isTrue();
    assertThat(inviato.get("scheda").get("nome").asText()).isEqualTo("Ipertrofia");
    assertThat(inviato.get("scheda").get("autore").asText()).isEqualTo(autore);
    // Un post si apre e si importa dalla bacheca, non dal messaggio
    api.call(tokenLui, "GET", "/chat/messaggi/" + inviato.get("id").asLong() + "/scheda", null, 404);
  }

  @Test
  void invalidPlansAreNotSent() throws Exception {
    long vuota = api.nuovaScheda(tokenIo, "Vuota");
    assertThat(inviaScheda(tokenIo, lui, Map.of("planId", vuota), 400).get("message").asText())
        .isEqualTo("Aggiungi almeno un esercizio prima di inviare la scheda.");
    long suaScheda = api.scheda(tokenLui, "Sua");
    inviaScheda(tokenIo, lui, Map.of("planId", suaScheda), 404);
    inviaScheda(tokenIo, lui, Map.of("postId", Long.MAX_VALUE), 404);
    inviaScheda(tokenIo, lui, Map.of(), 400);
    inviaScheda(tokenIo, lui, Map.of("planId", vuota, "postId", 1), 400);
    assertThat(chatCon(tokenIo, lui).isNull()).isTrue();
  }

  @Test
  void deletingASentPlanRemovesItAndOtherUsersCannotOpenIt() throws Exception {
    long id = inviaScheda(tokenIo, lui, Map.of("planId", api.scheda(tokenIo, "Segreta")), 201).get("id").asLong();
    String tokenTerzo = api.nuovoUtente();
    api.call(tokenTerzo, "GET", "/chat/messaggi/" + id + "/scheda", null, 404);
    api.call(tokenTerzo, "POST", "/chat/messaggi/" + id + "/import", null, 404);

    api.call(tokenIo, "DELETE", "/chat/messaggi/" + id, null, 204);
    JsonNode ultimo = chatCon(tokenLui, io).get("ultimoMessaggio");
    assertThat(ultimo.get("eliminato").asBoolean()).isTrue();
    assertThat(ultimo.get("scheda").isNull()).isTrue();
    api.call(tokenLui, "GET", "/chat/messaggi/" + id + "/scheda", null, 404);
  }

  @Test
  void messagesReachTheOtherUserWithPreviewAndUnreadCount() throws Exception {
    assertThat(api.call(tokenIo, "GET", "/chat/" + lui + "/messaggi", null, 200)).isEmpty();
    assertThat(chatCon(tokenIo, lui).isNull()).isTrue();

    JsonNode inviato = scrivi(tokenIo, lui.toUpperCase(), "  Ciao!  ");
    assertThat(inviato.get("text").asText()).isEqualTo("Ciao!");
    assertThat(inviato.get("mittente").asText()).isEqualTo(io);
    assertThat(inviato.get("conPersona").asText()).isEqualTo(lui);
    scrivi(tokenIo, lui, "Ti va di allenarci?");

    JsonNode suaChat = chatCon(tokenLui, io);
    assertThat(suaChat.get("ultimoMessaggio").get("text").asText()).isEqualTo("Ti va di allenarci?");
    assertThat(suaChat.get("ultimoMessaggio").get("conPersona").asText()).isEqualTo(io);
    assertThat(suaChat.get("nonLetti").asLong()).isEqualTo(2);
    assertThat(chatCon(tokenIo, lui).get("nonLetti").asLong()).isZero();
    assertThat(chatCon(tokenIo, lui).get("lettoDallAltro").asLong()).isZero();

    JsonNode messaggi = api.call(tokenLui, "GET", "/chat/" + io + "/messaggi", null, 200);
    assertThat(messaggi.findValuesAsText("text")).containsExactly("Ti va di allenarci?", "Ciao!");

    api.call(tokenLui, "POST", "/chat/" + io + "/letti", null, 204);
    assertThat(chatCon(tokenLui, io).get("nonLetti").asLong()).isZero();
    assertThat(chatCon(tokenIo, lui).get("lettoDallAltro").asLong()).isEqualTo(messaggi.get(0).get("id").asLong());
  }

  @Test
  void theListStartsFromTheMostRecentChat() throws Exception {
    String terzo = ApiDiTest.nomeCasuale();
    api.registra(terzo);
    scrivi(tokenIo, lui, "Primo");
    scrivi(tokenIo, terzo, "Secondo");

    JsonNode elenco = api.call(tokenIo, "GET", "/chat/conversazioni", null, 200);
    assertThat(elenco.findValuesAsText("username")).containsExactly(terzo, lui);

    scrivi(tokenLui, io, "Risposta");
    elenco = api.call(tokenIo, "GET", "/chat/conversazioni", null, 200);
    assertThat(elenco.findValuesAsText("username")).containsExactly(lui, terzo);
  }

  @Test
  void historyIsLoadedInPagesOfThirty() throws Exception {
    for (int i = 1; i <= 35; i++) {
      scrivi(tokenIo, lui, "Messaggio " + i);
    }

    JsonNode prima = api.call(tokenLui, "GET", "/chat/" + io + "/messaggi", null, 200);
    assertThat(prima).hasSize(30);
    assertThat(prima.get(0).get("text").asText()).isEqualTo("Messaggio 35");
    long piuVecchio = prima.get(29).get("id").asLong();

    JsonNode seconda = api.call(tokenLui, "GET", "/chat/" + io + "/messaggi?prima=" + piuVecchio, null, 200);
    assertThat(seconda.findValuesAsText("text"))
        .containsExactly("Messaggio 5", "Messaggio 4", "Messaggio 3", "Messaggio 2", "Messaggio 1");
  }

  @Test
  void onlyTheSenderDeletesAMessageAndItStaysAsPlaceholder() throws Exception {
    long id = scrivi(tokenIo, lui, "Ops").get("id").asLong();

    api.call(tokenLui, "DELETE", "/chat/messaggi/" + id, null, 404);
    api.call(tokenIo, "DELETE", "/chat/messaggi/" + id, null, 204);

    JsonNode ultimo = chatCon(tokenLui, io);
    assertThat(ultimo.get("ultimoMessaggio").get("eliminato").asBoolean()).isTrue();
    assertThat(ultimo.get("ultimoMessaggio").get("text").isNull()).isTrue();
    assertThat(ultimo.get("nonLetti").asLong()).isZero();
  }

  @Test
  void invalidRecipientsAndTextsAreRefused() throws Exception {
    JsonNode inesistente = api.call(tokenIo, "GET", "/chat/" + ApiDiTest.nomeCasuale() + "/messaggi", null, 404);
    assertThat(inesistente.get("message").asText()).startsWith("Utente non trovato");
    JsonNode aMeStesso = api.call(tokenIo, "POST", "/chat/" + io + "/messaggi", Map.of("text", "Ciao"), 400);
    assertThat(aMeStesso.get("message").asText()).isEqualTo("Non puoi scrivere a te stesso.");
    api.call(tokenIo, "GET", "/chat/" + io + "/messaggi", null, 400);

    api.call(tokenIo, "POST", "/chat/" + lui + "/messaggi", Map.of("text", "   "), 400);
    String troppoLungo = "a".repeat(Messaggio.LUNGHEZZA_MASSIMA + 1);
    api.call(tokenIo, "POST", "/chat/" + lui + "/messaggi", Map.of("text", troppoLungo), 400);
    scrivi(tokenIo, lui, "a".repeat(Messaggio.LUNGHEZZA_MASSIMA));
    api.call(null, "GET", "/chat/conversazioni", null, 401);
  }

  @Test
  void otherUsersDoNotSeeTheChat() throws Exception {
    scrivi(tokenIo, lui, "Solo per te");
    String tokenTerzo = api.nuovoUtente();

    assertThat(api.call(tokenTerzo, "GET", "/chat/conversazioni", null, 200)).isEmpty();
    long id = chatCon(tokenLui, io).get("ultimoMessaggio").get("id").asLong();
    api.call(tokenTerzo, "DELETE", "/chat/messaggi/" + id, null, 404);
  }
}
