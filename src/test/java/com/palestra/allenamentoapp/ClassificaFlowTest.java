package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.palestra.allenamentoapp.support.TestDiIntegrazione;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Test di integrazione della Classifica di tutto il social.
 * Il database è condiviso tra i test: conta solo l'ordine relativo dei post creati qui.
 */
class ClassificaFlowTest extends TestDiIntegrazione {

  /** @return i post di {@code mieiPost} nell'ordine in cui compaiono in classifica */
  List<Long> inClassifica(String token, String ordine, List<Long> mieiPost) throws Exception {
    return api.idPostTra(token, "/posts/classifica?ordine=" + ordine, mieiPost);
  }

  @Test
  void rankingsIncludeEveryAuthorAndSkipZeros() throws Exception {
    String a = api.nuovoUtente();
    String b = api.nuovoUtente();
    String c = api.nuovoUtente();
    long postA = api.nuovoPost(a, "Forza");
    long postB = api.nuovoPost(b, "Forza");
    long senzaNulla = api.nuovoPost(b, "Forza");
    List<Long> creati = List.of(postA, postB, senzaNulla);

    api.call(b, "PUT", "/posts/" + postA + "/like", null, 200);
    api.call(c, "PUT", "/posts/" + postA + "/like", null, 200);
    api.call(a, "PUT", "/posts/" + postB + "/like", null, 200);
    api.call(a, "POST", "/posts/" + postB + "/import", null, 201);

    assertThat(inClassifica(a, "PIACIUTE", creati)).containsExactly(postA, postB);
    assertThat(inClassifica(c, "IMPORTATE", creati)).containsExactly(postB);
    // Senza parametro la classifica è quella dei like
    assertThat(api.idPostTra(c, "/posts/classifica", creati)).containsExactly(postA, postB);

    api.call(a, "GET", "/posts/classifica?ordine=ALTRO", null, 400);
    api.call(null, "GET", "/posts/classifica", null, 401);
  }
}
