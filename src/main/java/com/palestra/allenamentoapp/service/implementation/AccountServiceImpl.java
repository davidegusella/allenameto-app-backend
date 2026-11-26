package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.request.ModificaAccountRequestDto;
import com.palestra.allenamentoapp.dto.request.PasswordRequestDto;
import com.palestra.allenamentoapp.dto.response.UtenteResponseDto;
import com.palestra.allenamentoapp.mapper.UtenteMapper;
import com.palestra.allenamentoapp.model.AppUser;
import com.palestra.allenamentoapp.repository.AppUserRepository;
import com.palestra.allenamentoapp.repository.WorkoutPlanRepository;
import com.palestra.allenamentoapp.service.definition.AccountService;
import com.palestra.allenamentoapp.service.definition.ChatService;
import com.palestra.allenamentoapp.service.definition.PostService;
import com.palestra.allenamentoapp.service.support.CredenzialiUtente;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

  private final AppUserRepository userRepo;
  private final WorkoutPlanRepository planRepo;
  private final PostService postService;
  private final ChatService chatService;
  private final CredenzialiUtente credenziali;
  private final RisorseUtente risorse;
  private final UtenteMapper mapper;

  @Override
  public UtenteResponseDto modifica(ModificaAccountRequestDto request) {
    AppUser user = risorse.utente();
    String username = CredenzialiUtente.normalizza(request.username());
    String email = CredenzialiUtente.normalizza(request.email());
    credenziali.verificaLiberi(username, email, user.getId());

    // I post sono legati all'autore e mostrano subito il nuovo username; le copie salvano il nome come testo
    if (!username.equals(user.getUsername())) {
      planRepo.rinominaAutore(user.getUsername(), username);
      user.cambiaUsername(username);
    }
    user.cambiaEmail(email);
    return mapper.toDto(user);
  }

  @Override
  public void cambiaPassword(PasswordRequestDto request) {
    credenziali.cambiaPassword(risorse.utente(), request.password());
  }

  @Override
  public void elimina() {
    AppUser user = risorse.utente();
    postService.eliminaTuttoDellUtente(user.getId());
    chatService.eliminaTuttoDellUtente(user.getId());
    // cascade = ALL elimina con le schede giornate, esercizi, serie e storico
    planRepo.deleteAll(planRepo.findAllByOwnerIdOrderByIdDesc(user.getId()));
    userRepo.delete(user);
  }
}
