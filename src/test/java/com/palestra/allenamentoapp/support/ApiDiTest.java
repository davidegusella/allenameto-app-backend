package com.palestra.allenamentoapp.support;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Chiamate alle API usate da tutti i test di integrazione: utenti, schede e post di prova
 * e richieste con controllo del codice HTTP.
 */
public class ApiDiTest {

  public static final String PASSWORD = "password-di-prova";

  private final MockMvc mvc;
  private final ObjectMapper json;

  public ApiDiTest(MockMvc mvc, ObjectMapper json) {
    this.mvc = mvc;
    this.json = json;
  }

  /** @return uno username valido e casuale: il database dei test è condiviso tra i test */
  public static String nomeCasuale() {
    return "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
  }

  /**
   * Corpo di un nuovo esercizio: Panca da 3 serie, 8–10 ripetizioni, 20 kg per lato, 120 s di recupero.
   * È modificabile, per cambiare o togliere un campo.
   */
  public static Map<String, Object> nuovoEsercizio(String nome) {
    Map<String, Object> body = new HashMap<>();
    body.put("name", nome);
    body.put("weightMode", "PER_SIDE");
    body.put("setCount", 3);
    body.put("repsMin", 8);
    body.put("repsMax", 10);
    body.put("targetWeight", 20);
    body.put("restSeconds", 120);
    body.put("notes", "Scapole addotte");
    return body;
  }

  /** Corpo di PUT /exercises/{id} con 90 s di recupero e senza note; è modificabile come {@code nuovoEsercizio} */
  public static Map<String, Object> modificaEsercizio(String nome, List<Map<String, Object>> serie) {
    Map<String, Object> body = new HashMap<>();
    body.put("name", nome);
    body.put("restSeconds", 90);
    body.put("notes", "");
    body.put("sets", serie);
    return body;
  }

  public static Map<String, Object> serie(int reps, Number kg) {
    return Map.of("reps", reps, "weight", kg);
  }

  /**
   * @param nome username, usato anche per l'email nome@example.com
   * @return la risposta della registrazione: token e utente
   */
  public JsonNode registra(String nome) throws Exception {
    Map<String, Object> body = Map.of("username", nome, "email", nome + "@example.com", "password", PASSWORD);
    return call(null, "POST", "/auth/register", body, 201);
  }

  /** @return il token del nuovo utente {@code nome} */
  public String token(String nome) throws Exception {
    return registra(nome).get("token").asText();
  }

  /** @return il token di un nuovo utente con nome casuale */
  public String nuovoUtente() throws Exception {
    return token(nomeCasuale());
  }

  public JsonNode accedi(String email, String password, int statoAtteso) throws Exception {
    return call(null, "POST", "/auth/login", Map.of("email", email, "password", password), statoAtteso);
  }

  /** @return l'id di una nuova scheda vuota */
  public long nuovaScheda(String token, String nome) throws Exception {
    return call(token, "POST", "/plans", Map.of("name", nome), 201).get("id").asLong();
  }

  /** @return l'id di una nuova scheda con la giornata di {@code giornataConEsercizio}: si può pubblicare e inviare */
  public long scheda(String token, String nome) throws Exception {
    long id = nuovaScheda(token, nome);
    giornataConEsercizio(token, id, "Giorno 1");
    return id;
  }

  /** @return l'id della nuova giornata */
  public long nuovaGiornata(String token, long schedaId, String nome) throws Exception {
    return call(token, "POST", "/plans/" + schedaId + "/days", Map.of("name", nome), 200).get("id").asLong();
  }

  /** Aggiunge alla scheda una giornata con uno Squat da 1 × 5 × 60 kg, il minimo per poterla pubblicare */
  public long giornataConEsercizio(String token, long schedaId, String nome) throws Exception {
    long giornataId = nuovaGiornata(token, schedaId, nome);
    Map<String, Object> squat = nuovoEsercizio("Squat");
    squat.putAll(Map.of("weightMode", "TOTAL", "setCount", 1, "repsMin", 5, "repsMax", 5, "targetWeight", 60,
        "restSeconds", 90, "notes", ""));
    nuovoEsercizio(token, giornataId, squat);
    return giornataId;
  }

  /** @return l'id del nuovo esercizio */
  public long nuovoEsercizio(String token, long giornataId, Map<String, Object> body) throws Exception {
    return call(token, "POST", "/days/" + giornataId + "/exercises", body, 200).get("id").asLong();
  }

  /** @return l'id del primo esercizio della scheda più recente */
  public long primoEsercizio(String token) throws Exception {
    return call(token, "GET", "/plans", null, 200).get(0).at("/days/0/exercises/0/id").asLong();
  }

  /** @return l'id del post */
  public long pubblica(String token, long schedaId) throws Exception {
    return call(token, "POST", "/plans/" + schedaId + "/publish", null, 201).get("id").asLong();
  }

  /** @return l'id del post di una nuova scheda pubblicabile */
  public long nuovoPost(String token, String nome) throws Exception {
    return pubblica(token, scheda(token, nome));
  }

  /** @return gli id dei post di un elenco (/posts/per-te, /posts/mine...), nello stesso ordine */
  public List<Long> idPost(String token, String path) throws Exception {
    List<Long> id = new ArrayList<>();
    for (JsonNode post : call(token, "GET", path, null, 200)) {
      id.add(post.get("id").asLong());
    }
    return id;
  }

  /** @return gli id dei post dell'elenco {@code path} che sono tra {@code creati}: il database è condiviso con altri test */
  public List<Long> idPostTra(String token, String path, List<Long> creati) throws Exception {
    return idPost(token, path).stream().filter(creati::contains).toList();
  }

  /** @return l'elemento dell'elenco {@code path} con {@code campo} uguale a {@code valore}, un nodo null se non c'è */
  public JsonNode trova(String token, String path, String campo, Object valore) throws Exception {
    for (JsonNode elemento : call(token, "GET", path, null, 200)) {
      if (elemento.get(campo).asText().equals(String.valueOf(valore))) {
        return elemento;
      }
    }
    return json.nullNode();
  }

  /** @return il post {@code postId} dell'elenco {@code path}, un nodo null se non c'è */
  public JsonNode postIn(String token, String path, long postId) throws Exception {
    return trova(token, path, "id", postId);
  }

  /** @return la scheda {@code schedaId} dell'elenco GET /plans, un nodo null se non c'è */
  public JsonNode schedaIn(String token, long schedaId) throws Exception {
    return trova(token, "/plans", "id", schedaId);
  }

  /**
   * @param token token dell'utente, null per una richiesta senza accesso
   * @param path percorso senza il prefisso /api
   * @param body corpo da inviare come JSON, null se non serve
   * @return il JSON della risposta, un nodo null se la risposta è vuota
   */
  public JsonNode call(String token, String method, String path, Object body, int statoAtteso) throws Exception {
    MockHttpServletRequestBuilder richiesta = MockMvcRequestBuilders.request(HttpMethod.valueOf(method), "/api" + path);
    if (token != null) {
      richiesta.header("Authorization", "Bearer " + token);
    }
    if (body != null) {
      richiesta.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
    }

    String risposta = mvc.perform(richiesta)
        .andExpect(status().is(statoAtteso))
        .andReturn()
        .getResponse()
        .getContentAsString();
    return risposta.isEmpty() ? json.nullNode() : json.readTree(risposta);
  }
}
