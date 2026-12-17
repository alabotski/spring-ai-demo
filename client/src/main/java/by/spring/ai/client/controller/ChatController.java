package by.spring.ai.client.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.response.ChatRs;
import by.spring.ai.client.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

  private final ChatService service;

  @PostMapping
  public ChatRs chat(@RequestBody @Valid ChatRq rq) {
    return service.chat(rq);
  }
}
