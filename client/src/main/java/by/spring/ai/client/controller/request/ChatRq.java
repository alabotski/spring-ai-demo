package by.spring.ai.client.controller.request;

import jakarta.validation.constraints.NotNull;
import lombok.Value;

@Value
public class ChatRq {

  String prompt;

  @NotNull
  String question;
}
