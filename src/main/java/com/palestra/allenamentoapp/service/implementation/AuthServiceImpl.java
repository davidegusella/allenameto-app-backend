package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.request.LoginRequestDto;
import com.palestra.allenamentoapp.dto.request.RegistrazioneRequestDto;
import com.palestra.allenamentoapp.dto.request.ReimpostaPasswordRequestDto;
import com.palestra.allenamentoapp.dto.response.AuthResponseDto;
import com.palestra.allenamentoapp.dto.response.UtenteResponseDto;
import com.palestra.allenamentoapp.exception.ResourceNotFoundException;
import com.palestra.allenamentoapp.exception.UnauthorizedException;
import com.palestra.allenamentoapp.mapper.UtenteMapper;
import com.palestra.allenamentoapp.model.AppUser;
import com.palestra.allenamentoapp.repository.AppUserRepository;
import com.palestra.allenamentoapp.security.JwtService;
import com.palestra.allenamentoapp.service.definition.AuthService;
import com.palestra.allenamentoapp.service.support.CredenzialiUtente;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

  /**
   * Stesso messaggio per email sconosciuta e password sbagliata:
   * così non si scopre quali email sono registrate
   */
  private static final String CREDENZIALI_ERRATE = "Email o password non corretti.";

  private final AppUserRepository userRepo;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final CredenzialiUtente credenziali;
  private final RisorseUtente risorse;
  private final UtenteMapper mapper;

  @Override
  public AuthResponseDto registra(RegistrazioneRequestDto request) {
    String username = CredenzialiUtente.normalizza(request.username());
    String email = CredenzialiUtente.normalizza(request.email());
    credenziali.verificaLiberi(username, email, null);

    AppUser user = userRepo.save(AppUser.nuovo(username, email, passwordEncoder.encode(request.password())));
    return risposta(user);
  }

  @Override
  @Transactional(readOnly = true)
  public AuthResponseDto accedi(LoginRequestDto request) {
    AppUser user = userRepo.findByEmail(CredenzialiUtente.normalizza(request.email()))
        .orElseThrow(() -> new UnauthorizedException(CREDENZIALI_ERRATE));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new UnauthorizedException(CREDENZIALI_ERRATE);
    }
    return risposta(user);
  }

  /**
   * Nessuna verifica dell'identità (email o codice), per scelta: è un progetto personale che non
   * verrà pubblicato. Chi conosce l'email di un account può cambiarne la password; prima di
   * pubblicare l'app va sostituito, per esempio con un codice inviato per email.
   */
  @Override
  public void reimpostaPassword(ReimpostaPasswordRequestDto request) {
    AppUser user = userRepo.findByEmail(CredenzialiUtente.normalizza(request.email()))
        .orElseThrow(() -> new ResourceNotFoundException("Nessun account con questa email."));
    credenziali.cambiaPassword(user, request.password());
  }

  @Override
  @Transactional(readOnly = true)
  public UtenteResponseDto utenteCollegato() {
    return mapper.toDto(risorse.utente());
  }

  private AuthResponseDto risposta(AppUser user) {
    return new AuthResponseDto(jwtService.creaToken(user.getId()), mapper.toDto(user));
  }
}
