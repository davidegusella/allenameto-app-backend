package com.palestra.allenamentoapp.service.implementation;

import com.palestra.allenamentoapp.dto.request.CommentoRequestDto;
import com.palestra.allenamentoapp.dto.response.CommentoResponseDto;
import com.palestra.allenamentoapp.mapper.CommentoMapper;
import com.palestra.allenamentoapp.model.PostComment;
import com.palestra.allenamentoapp.model.WorkoutPost;
import com.palestra.allenamentoapp.repository.PostCommentRepository;
import com.palestra.allenamentoapp.service.definition.CommentoService;
import com.palestra.allenamentoapp.service.support.RisorseBacheca;
import com.palestra.allenamentoapp.service.support.RisorseUtente;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentoServiceImpl implements CommentoService {

  private final PostCommentRepository commentRepo;
  private final RisorseBacheca bacheca;
  private final RisorseUtente risorse;
  private final CommentoMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public List<CommentoResponseDto> commenti(Long postId) {
    bacheca.post(postId);
    return commentRepo.findAllByPostIdOrderByIdAsc(postId).stream().map(mapper::toDto).toList();
  }

  @Override
  public CommentoResponseDto commenta(Long postId, CommentoRequestDto request) {
    WorkoutPost post = bacheca.post(postId);
    PostComment commento = PostComment.nuovo(post, risorse.riferimentoUtente(), request.text().trim());
    return mapper.toDto(commentRepo.save(commento));
  }

  @Override
  public void elimina(Long commentoId) {
    commentRepo.delete(bacheca.mioCommento(commentoId));
  }
}
