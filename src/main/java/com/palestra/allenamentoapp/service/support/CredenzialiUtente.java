package com.palestra.allenamentoapp.service.support;

import com.palestra.allenamentoapp.exception.BadRequestException;
import com.palestra.allenamentoapp.exception.ConflictException;
import com.palestra.allenamentoapp.model.AppUser;
import com.palestra.allenamentoapp.repository.AppUserRepository;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Regole comuni di username, email e password, usate da registrazione, recupero e modifica dell'account.
 */
@Component
@RequiredArgsConstructor
public class CredenzialiUtente {

  private final AppUserRepository userRepo;
  private final PasswordEncoder passwordEncoder;

  /**
   * Username ed email si salvano in minuscolo: così "Davide" e "davide"
   * sono lo stesso username e il vincolo UNIQUE del database li considera uguali
   *
   * @return il testo senza spazi iniziali e finali, in minuscolo
   */
  public static String normalizza(String testo) {
    return testo.trim().toLowerCase(Locale.ROOT);
  }

  /**
   * @param username username già normalizzato
   * @param email email già normalizzata
   * @param idUtente utente che cambia i propri dati (i suoi valori attuali sono liberi), null per un nuovo account
   * @throws ConflictException se username o email sono già di un altro utente
   */
  public void verificaLiberi(String username, String email, Long idUtente) {
    if (diUnAltro(userRepo.findByUsername(username), idUtente)) {
      throw new ConflictException("Username già in uso.");
    }
    if (diUnAltro(userRepo.findByEmail(email), idUtente)) {
      throw new ConflictException("Email già registrata.");
    }
  }

  private boolean diUnAltro(Optional<AppUser> trovato, Long idUtente) {
    return trovato.filter(user -> !user.getId().equals(idUtente)).isPresent();
  }

  /** @throws BadRequestException se la password è uguale a quella attuale */
  public void cambiaPassword(AppUser user, String password) {
    if (passwordEncoder.matches(password, user.getPasswordHash())) {
      throw new BadRequestException("La nuova password non può essere uguale a quella attuale.");
    }
    // L'entity è gestita da JPA: la modifica si salva alla fine della transazione
    user.cambiaPasswordHash(passwordEncoder.encode(password));
  }
}
