package com.palestra.allenamentoapp.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;

/**
 * Scheda da inviare in chat: una propria scheda, per esempio { "planId": 5 }, oppure un post, { "postId": 9 }.
 */
public record SchedaInChatRequestDto(Long planId, Long postId) {

  @JsonIgnore
  @AssertTrue(message = "indica planId oppure postId")
  public boolean isUnaSola() {
    return (planId == null) != (postId == null);
  }
}
