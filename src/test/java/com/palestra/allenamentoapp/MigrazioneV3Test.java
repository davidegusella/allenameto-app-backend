package com.palestra.allenamentoapp;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

/**
 * Migrazione V3 su un database che contiene già dati, come succede sul database vero quando si aggiorna il backend:
 * un database H2 vuoto portato alla versione 2, con un esercizio del catalogo da 3 serie e una sessione.
 */
class MigrazioneV3Test {

  private static final String URL = "jdbc:h2:mem:migrazione_v3;MODE=MySQL;DB_CLOSE_DELAY=-1";

  @Test
  void v3CopiesNamesAndCreatesTheSets() throws Exception {
    Flyway.configure().dataSource(URL, "sa", "").target("2").load().migrate();

    try (Connection connessione = DriverManager.getConnection(URL, "sa", "");
        Statement sql = connessione.createStatement()) {
      sql.execute("INSERT INTO exercise_catalog (id, name, weight_mode, deleted) VALUES (1, 'Panca', 'PER_SIDE', FALSE)");
      sql.execute("INSERT INTO workout_plan (id, name) VALUES (1, 'Forza')");
      sql.execute("INSERT INTO workout_day (id, plan_id, name, position) VALUES (1, 1, 'Giorno 1', 0)");
      sql.execute("INSERT INTO planned_exercise (id, day_id, exercise_id, position, set_count, reps_min, reps_max,"
          + " target_weight, rest_seconds, notes) VALUES (1, 1, 1, 0, 3, 8, 10, 20.00, 120, 'Nota')");
      sql.execute("INSERT INTO workout_session (id, session_key, source_day_id, plan_name, day_name, date, created_at,"
          + " notes) VALUES (1, '1:2026-10-01', 1, 'Forza', 'Giorno 1', DATE '2026-10-01', CURRENT_TIMESTAMP, '')");

      // Solo fino alla V3: la V4 elimina tutte le schede e non lascerebbe nulla da controllare
      Flyway.configure().dataSource(URL, "sa", "").target("3").load().migrate();

      // Nome e modalità di carico sono stati copiati dal catalogo
      ResultSet esercizio = sql.executeQuery("SELECT name, weight_mode, notes FROM planned_exercise WHERE id = 1");
      assertThat(esercizio.next()).isTrue();
      assertThat(esercizio.getString("name")).isEqualTo("Panca");
      assertThat(esercizio.getString("weight_mode")).isEqualTo("PER_SIDE");
      assertThat(esercizio.getString("notes")).isEqualTo("Nota");

      // Sono state create 3 serie con le ripetizioni minime e il carico previsto
      ResultSet serie = sql.executeQuery(
          "SELECT COUNT(*), MIN(reps), MAX(weight), MAX(position) FROM planned_set WHERE planned_exercise_id = 1");
      assertThat(serie.next()).isTrue();
      assertThat(serie.getInt(1)).isEqualTo(3);
      assertThat(serie.getInt(2)).isEqualTo(8);
      assertThat(serie.getDouble(3)).isEqualTo(20);
      assertThat(serie.getInt(4)).isEqualTo(2);

      // Le tabelle delle sessioni e del catalogo non esistono più
      ResultSet tabelle = sql.executeQuery("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME IN"
          + " ('WORKOUT_SESSION', 'PERFORMED_EXERCISE', 'PERFORMED_SET', 'EXERCISE_CATALOG', 'NUMERI_SERIE')");
      assertThat(tabelle.next()).isTrue();
      assertThat(tabelle.getInt(1)).isZero();
    }
  }
}
