package com.palestra.allenamentoapp.service.support;

import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.model.ExerciseLog;
import com.palestra.allenamentoapp.model.ExerciseSet;
import com.palestra.allenamentoapp.model.SerieSvolta;
import com.palestra.allenamentoapp.model.WeightMode;
import com.palestra.allenamentoapp.model.WorkoutDay;
import com.palestra.allenamentoapp.model.WorkoutPlan;
import com.palestra.allenamentoapp.repository.ExerciseLogRepository;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Riassunto in testo semplice della scheda più recente dell'utente, con le serie attuali e le ultime sessioni
 * di ogni esercizio: il Coach AI lo riceve nel prompt per dare consigli personalizzati.
 */
@Component
@RequiredArgsConstructor
public class ContestoCoach {

  /** Oltre questo numero di esercizi il riassunto si ferma, per restare dentro la quota gratuita di Gemini */
  static final int ESERCIZI_MASSIMI = 40;

  private final WorkoutPlanRepository planRepo;
  private final ExerciseLogRepository logRepo;

  /** Le giornate e gli esercizi si caricano solo quando servono: leggo tutto dentro una transazione */
  @Transactional(readOnly = true)
  public String descrivi(Long utenteId) {
    List<WorkoutPlan> schede = planRepo.findAllByOwnerIdOrderByIdDesc(utenteId);
    if (schede.isEmpty()) {
      return "L'utente non ha ancora creato schede di allenamento nell'app.";
    }

    WorkoutPlan scheda = schede.get(0);
    StringBuilder testo = new StringBuilder();
    testo.append("Scheda più recente dell'utente: \"").append(scheda.getName()).append("\"\n");
    if (schede.size() > 1) {
      testo.append("Altre schede: ").append(nomiDi(schede.subList(1, schede.size()))).append("\n");
    }

    int esercizi = 0;
    for (WorkoutDay giornata : scheda.getDays()) {
      testo.append("\nGiornata \"").append(giornata.getName()).append("\":\n");
      for (Exercise esercizio : giornata.getExercises()) {
        if (esercizi == ESERCIZI_MASSIMI) {
          testo.append("(altri esercizi non riportati)\n");
          return testo.toString();
        }
        descriviEsercizio(esercizio, testo);
        esercizi++;
      }
    }
    return testo.toString();
  }

  private static String nomiDi(List<WorkoutPlan> schede) {
    List<String> nomi = new ArrayList<>();
    for (WorkoutPlan scheda : schede) {
      nomi.add("\"" + scheda.getName() + "\"");
    }
    return String.join(", ", nomi);
  }

  /**
   * Aggiungo una riga come "- Panca: 8-10 ripetizioni, recupero 120 s, kg per lato. Serie attuali: 10×20, 8×20"
   * e sotto le ultime sessioni dello storico
   */
  private void descriviEsercizio(Exercise esercizio, StringBuilder testo) {
    testo.append("- ").append(esercizio.getName()).append(": ");
    testo.append(ripetizioni(esercizio)).append(" ripetizioni, recupero ").append(esercizio.getRestSeconds());
    testo.append(" s, ").append(modalitaCarico(esercizio.getWeightMode())).append(".");

    List<String> serie = new ArrayList<>();
    for (ExerciseSet set : esercizio.getSets()) {
      serie.add(set.getReps() + "×" + kg(set.getWeight()));
    }
    if (!serie.isEmpty()) {
      testo.append(" Serie attuali (ripetizioni×kg): ").append(String.join(", ", serie)).append(".");
    }
    if (!esercizio.getNotes().isBlank()) {
      testo.append(" Note: ").append(esercizio.getNotes().replace('\n', ' '));
    }
    testo.append("\n");

    for (ExerciseLog sessione : logRepo.findTop3ByExerciseIdOrderByPerformedOnDesc(esercizio.getId())) {
      List<String> svolte = new ArrayList<>();
      for (SerieSvolta svolta : sessione.getSets()) {
        svolte.add(svolta.reps() + "×" + kg(svolta.weight()));
      }
      testo.append("  sessione del ").append(sessione.getPerformedOn()).append(": ");
      testo.append(String.join(", ", svolte)).append("\n");
    }
  }

  private static String ripetizioni(Exercise esercizio) {
    if (esercizio.getRepsMin() == esercizio.getRepsMax()) {
      return String.valueOf(esercizio.getRepsMin());
    }
    return esercizio.getRepsMin() + "-" + esercizio.getRepsMax();
  }

  private static String modalitaCarico(WeightMode modalita) {
    return switch (modalita) {
      case TOTAL -> "kg totali";
      case PER_SIDE -> "kg per lato";
      case PER_DUMBBELL -> "kg per manubrio";
    };
  }

  /** 20.50 diventa "20.5" e 60.00 diventa "60" */
  private static String kg(BigDecimal peso) {
    return peso.stripTrailingZeros().toPlainString();
  }
}
