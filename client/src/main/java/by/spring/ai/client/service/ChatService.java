package by.spring.ai.client.service;

import java.util.Map;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.stereotype.Service;

import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.aspect.RequestLog;
import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.response.ChatRs;

@Service
public class ChatService {

  private final ChatClient chatClient;

  public ChatService(ChatClient.Builder builder, TokenCounterAdvisor tokenCounterAdvisor) {
    chatClient = builder.defaultAdvisors(tokenCounterAdvisor)
        .build();
  }

  @RequestLog
  public ChatRs chat(ChatRq rq) {
    // TODO: Rework with Spring Security
    var sessionId = UUID.randomUUID().toString();

    return chatClient.prompt()
        .advisors(SessionAdvisors.session(sessionId))
        .toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))
        .system(rq.prompt())
        .user(rq.question())
        .call()
        .entity(ChatRs.class);
  }
}
