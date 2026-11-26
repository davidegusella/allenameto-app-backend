package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.palestra.allenamentoapp.model.PostComment;
import com.palestra.allenamentoapp.support.ApiDiTest;
import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di integrazione di like, commenti e classifica "Più piaciute".
 */
class SocialFlowTest extends TestDiIntegrazione {

  String autore;
  String tokenAutore;

  @BeforeEach
  void preparaAutore() throws Exception {
    autore = ApiDiTest.nomeCasuale();
    tokenAutore = api.token(autore);
  }

  long nuovoPost(String nome) throws Exception {
    return api.nuovoPost(tokenAutore, nome);
  }

  JsonNode inBacheca(String token, long postId) throws Exception {
    return api.postIn(token, "/posts/per-te", postId);
  }

  JsonNode like(String token, String method, long postId) throws Exception {
    return api.call(token, method, "/posts/" + postId + "/like", null, 200);
  }

  @Test
  void likesCountEachPersonOnce() throws Exception {
    long postId = nuovoPost("Forza");
    String b = api.nuovoUtente();
    String c = api.nuovoUtente();

    JsonNode dopoLike = like(b, "PUT", postId);
    assertThat(dopoLike.get("likeCount").asInt()).isEqualTo(1);
    assertThat(dopoLike.get("likedByMe").asBoolean()).isTrue();
    assertThat(like(b, "PUT", postId).get("likeCount").asInt()).isEqualTo(1);

    assertThat(inBacheca(b, postId).get("likedByMe").asBoolean()).isTrue();
    assertThat(inBacheca(c, postId).get("likedByMe").asBoolean()).isFalse();
    assertThat(inBacheca(c, postId).get("likeCount").asInt()).isEqualTo(1);

    JsonNode dopoTolto = like(b, "DELETE", postId);
    assertThat(dopoTolto.get("likeCount").asInt()).isZero();
    assertThat(dopoTolto.get("likedByMe").asBoolean()).isFalse();
    // Togliere un like mai messo non porta il numero sotto zero
    assertThat(like(c, "DELETE", postId).get("likeCount").asInt()).isZero();
  }

  @Test
  void rankingByLikesShowsOnlyMyPosts() throws Exception {
    long primo = nuovoPost("Primo");
    long secondo = nuovoPost("Secondo");
    long senzaLike = nuovoPost("Senza like");
    String b = api.nuovoUtente();
    String c = api.nuovoUtente();
    like(b, "PUT", primo);
    like(b, "PUT", secondo);
    like(c, "PUT", secondo);

    assertThat(api.idPost(tokenAutore, "/posts/mine?ordine=PIACIUTE")).containsExactly(secondo, primo, senzaLike);
    assertThat(api.idPost(b, "/posts/mine?ordine=PIACIUTE")).doesNotContain(primo, secondo, senzaLike);
  }

  @Test
  void invalidLikesAreRejected() throws Exception {
    long postId = nuovoPost("Mia");

    JsonNode errore = api.call(tokenAutore, "PUT", "/posts/" + postId + "/like", null, 400);
    assertThat(errore.get("message").asText()).isEqualTo("Non puoi mettere like ai tuoi post.");
    api.call(tokenAutore, "PUT", "/posts/999999/like", null, 404);
    api.call(tokenAutore, "DELETE", "/posts/999999/like", null, 404);
    api.call(null, "PUT", "/posts/" + postId + "/like", null, 401);
  }

  @Test
  void commentsCanBeDeletedOnlyByTheirAuthor() throws Exception {
    long postId = nuovoPost("Forza");
    String nomeB = ApiDiTest.nomeCasuale();
    String b = api.token(nomeB);
    String c = api.nuovoUtente();
    String percorso = "/posts/" + postId + "/comments";

    JsonNode primo = api.call(b, "POST", percorso, Map.of("text", "  Bella scheda!  "), 201);
    api.call(tokenAutore, "POST", percorso, Map.of("text", "Grazie"), 201);

    JsonNode commenti = api.call(tokenAutore, "GET", percorso, null, 200);
    assertThat(commenti.size()).isEqualTo(2);
    assertThat(commenti.get(0).get("author").asText()).isEqualTo(nomeB);
    assertThat(commenti.get(0).get("text").asText()).isEqualTo("Bella scheda!");
    assertThat(commenti.get(1).get("author").asText()).isEqualTo(autore);
    assertThat(api.call(c, "GET", "/posts/" + postId, null, 200).get("commentCount").asInt()).isEqualTo(2);
    assertThat(inBacheca(c, postId).get("commentCount").asInt()).isEqualTo(2);

    long primoId = primo.get("id").asLong();
    api.call(c, "DELETE", "/comments/" + primoId, null, 404);
    api.call(tokenAutore, "DELETE", "/comments/" + primoId, null, 404);
    api.call(b, "DELETE", "/comments/" + primoId, null, 204);

    JsonNode rimasti = api.call(b, "GET", percorso, null, 200);
    assertThat(rimasti.size()).isEqualTo(1);
    assertThat(rimasti.get(0).get("text").asText()).isEqualTo("Grazie");
    assertThat(inBacheca(c, postId).get("commentCount").asInt()).isEqualTo(1);
  }

  @Test
  void invalidCommentsAreRejected() throws Exception {
    long postId = nuovoPost("Forza");
    String percorso = "/posts/" + postId + "/comments";

    api.call(tokenAutore, "POST", percorso, Map.of("text", "   "), 400);
    api.call(tokenAutore, "POST", percorso, Map.of("text", "a".repeat(PostComment.LUNGHEZZA_MASSIMA + 1)), 400);
    api.call(tokenAutore, "POST", percorso, Map.of("text", "a".repeat(PostComment.LUNGHEZZA_MASSIMA)), 201);
    api.call(tokenAutore, "GET", "/posts/999999/comments", null, 404);
    api.call(tokenAutore, "POST", "/posts/999999/comments", Map.of("text", "Ciao"), 404);
    api.call(tokenAutore, "DELETE", "/comments/999999", null, 404);
    api.call(null, "GET", percorso, null, 401);
  }
}
