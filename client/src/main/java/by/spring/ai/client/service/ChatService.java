package by.spring.ai.client.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.aspect.ChatLog;
import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.response.ChatRs;

@Service
public class ChatService {

  private final ChatClient chatClient;

  public ChatService(ChatClient.Builder builder, TokenCounterAdvisor tokenCounterAdvisor) {
    chatClient = builder.defaultAdvisors(tokenCounterAdvisor)
        .build();
  }

  @ChatLog
  public ChatRs chat(ChatRq rq) {
    return chatClient.prompt()
        .system(rq.prompt())
        .user(rq.question())
        .call()
        .entity(ChatRs.class);
  }
}
