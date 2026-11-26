package com.palestra.allenamentoapp.mapper;

import com.palestra.allenamentoapp.dto.response.UtenteResponseDto;
import com.palestra.allenamentoapp.model.AppUser;
import org.springframework.stereotype.Component;

@Component
public class UtenteMapper {

  public UtenteResponseDto toDto(AppUser user) {
    return new UtenteResponseDto(user.getId(), user.getUsername(), user.getEmail());
  }
}
