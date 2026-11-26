package com.palestra.allenamentoapp.repository;

import com.palestra.allenamentoapp.model.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso agli utenti registrati.
 *
 * Username ed email sono salvati in minuscolo: chi chiama questi metodi
 * deve passare i valori già in minuscolo.
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

  Optional<AppUser> findByEmail(String email);

  Optional<AppUser> findByUsername(String username);
}
