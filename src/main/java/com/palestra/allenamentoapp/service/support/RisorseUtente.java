package com.palestra.allenamentoapp.service.support;

import com.palestra.allenamentoapp.exception.ResourceNotFoundException;
import com.palestra.allenamentoapp.exception.UnauthorizedException;
import com.palestra.allenamentoapp.model.AppUser;
import com.palestra.allenamentoapp.model.Exercise;
import com.palestra.allenamentoapp.model.WorkoutDay;
import com.palestra.allenamentoapp.model.WorkoutPlan;
import com.palestra.allenamentoapp.repository.AppUserRepository;
import com.palestra.allenamentoapp.repository.ExerciseRepository;
import com.palestra.allenamentoapp.repository.WorkoutDayRepository;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository;
import com.palestra.allenamentoapp.security.UtenteCorrente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Unico punto in cui i service leggono schede, giornate ed esercizi dell'utente collegato.
 *
 * Le risorse di un altro utente risultano "non trovate" (404), così non si scopre nemmeno che esistono.
 */
@Component
@RequiredArgsConstructor
public class RisorseUtente {

  private final AppUserRepository userRepo;
  private final WorkoutPlanRepository planRepo;
  private final WorkoutDayRepository dayRepo;
  private final ExerciseRepository exerciseRepo;

  public WorkoutPlan scheda(Long id) {
    return planRepo.findByIdAndOwnerId(id, UtenteCorrente.id())
        .orElseThrow(() -> new ResourceNotFoundException("Scheda non trovata: " + id));
  }

  public WorkoutDay giornata(Long id) {
    return dayRepo.findByIdAndPlanOwnerId(id, UtenteCorrente.id())
        .orElseThrow(() -> new ResourceNotFoundException("Giornata non trovata: " + id));
  }

  public Exercise esercizio(Long id) {
    return exerciseRepo.findByIdAndDayPlanOwnerId(id, UtenteCorrente.id())
        .orElseThrow(() -> new ResourceNotFoundException("Esercizio non trovato: " + id));
  }

  /** @return l'utente con lo username indicato, in qualunque combinazione di maiuscole */
  public AppUser utentePerUsername(String username) {
    return userRepo.findByUsername(CredenzialiUtente.normalizza(username))
        .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: " + username));
  }

  /**
   * Se l'utente del token non esiste più (account eliminato o database svuotato) risponde 401:
   * l'app cancella il token e torna alla pagina di accesso
   */
  public AppUser utente() {
    return userRepo.findById(UtenteCorrente.id()).orElseThrow(UnauthorizedException::accessoRichiesto);
  }

  /**
   * @return un riferimento all'utente collegato, senza leggerlo dal database:
   *     basta per impostare una chiave esterna
   */
  public AppUser riferimentoUtente() {
    return userRepo.getReferenceById(UtenteCorrente.id());
  }
}
