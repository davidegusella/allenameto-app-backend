package com.palestra.allenamentoapp.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base dei test di integrazione: chiamano le API come l'app, con service e repository reali
 * su un database H2 in memoria condiviso tra i test (per questo gli utenti hanno nomi casuali).
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class TestDiIntegrazione {

  @Autowired protected MockMvc mvc;
  @Autowired protected ObjectMapper json;

  protected ApiDiTest api;

  @BeforeEach
  void preparaApi() {
    api = new ApiDiTest(mvc, json);
  }
}
