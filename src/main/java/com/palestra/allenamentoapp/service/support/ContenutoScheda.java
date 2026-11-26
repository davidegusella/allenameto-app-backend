package com.palestra.allenamentoapp.service.support;

import com.palestra.allenamentoapp.dto.response.EsercizioResponseDto;
import com.palestra.allenamentoapp.dto.response.GiornataResponseDto;
import com.palestra.allenamentoapp.dto.response.SchedaResponseDto;
import com.palestra.allenamentoapp.dto.response.SerieResponseDto;
import com.palestra.allenamentoapp.model.WeightMode;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Ciò che si vede di una scheda, senza id e date: due schede con lo stesso contenuto sono uguali
 * anche se sono copie diverse. I record confrontano da soli tutti i campi con equals.
 */
public record ContenutoScheda(String nome, List<Giornata> giornate) {

  public record Giornata(String nome, List<Esercizio> esercizi) {}

  public record Esercizio(
      String nome, WeightMode carico, int repsMin, int repsMax, int recupero, String note, List<Serie> serie) {}

  /** BigDecimal.equals considera anche i decimali (20 diverso da 20.00): li tolgo prima di confrontare */
  public record Serie(int reps, BigDecimal kg) {
    public Serie {
      kg = kg == null ? null : kg.stripTrailingZeros();
    }
  }

  public static ContenutoScheda di(SchedaResponseDto scheda) {
    return new ContenutoScheda(scheda.name(), scheda.days().stream().map(ContenutoScheda::giornata).toList());
  }

  private static Giornata giornata(GiornataResponseDto giornata) {
    return new Giornata(giornata.name(), giornata.exercises().stream().map(ContenutoScheda::esercizio).toList());
  }

  private static Esercizio esercizio(EsercizioResponseDto esercizio) {
    List<Serie> serie = esercizio.sets().stream().map(ContenutoScheda::serie).toList();
    // Note vuote e note assenti si vedono allo stesso modo
    return new Esercizio(esercizio.name(), esercizio.weightMode(), esercizio.repsMin(), esercizio.repsMax(),
        esercizio.restSeconds(), Objects.requireNonNullElse(esercizio.notes(), ""), serie);
  }

  private static Serie serie(SerieResponseDto serie) {
    return new Serie(serie.reps(), serie.weight());
  }
}
