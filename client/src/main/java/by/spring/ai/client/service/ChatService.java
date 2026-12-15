package by.spring.ai.client.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.response.ChatRs;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ChatService {

  private final ChatClient chatClient;

  public ChatService(ChatClient.Builder builder) {
    chatClient = builder.build();
  }

  public ChatRs sendPrompt(ChatRq rq) {
    log.info("Отправка запроса systemText: {}, userText: {}", rq.getPrompt(), rq.getQuestion());

    return chatClient.prompt()
        .system(rq.getPrompt())
        .user(rq.getQuestion())
        .call()
        .entity(ChatRs.class);
  }
}
