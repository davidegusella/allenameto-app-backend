package com.palestra.allenamentoapp.mapper;

import com.palestra.allenamentoapp.dto.response.CommentoResponseDto;
import com.palestra.allenamentoapp.model.PostComment;
import org.springframework.stereotype.Component;

@Component
public class CommentoMapper {

  /** Va chiamato dentro una transazione: legge lo username dell'autore */
  public CommentoResponseDto toDto(PostComment commento) {
    return new CommentoResponseDto(
        commento.getId(), commento.getAuthor().getUsername(), commento.getText(), commento.getCreatedAt());
  }
}
