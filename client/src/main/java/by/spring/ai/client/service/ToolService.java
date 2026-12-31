package by.spring.ai.client.service;

import java.util.Map;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.stereotype.Service;

import by.spring.ai.client.advisor.AvailableToolsLoggingAdvisor;
import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.aspect.RequestLog;
import by.spring.ai.client.controller.request.ToolRq;
import by.spring.ai.client.controller.response.ToolRs;
import by.spring.ai.client.tool.DateTimeTools;
import by.spring.ai.client.tool.WeatherTools;

@Service
public class ToolService {

  private static final String SYSTEM_DATE = "Working with date time tools";
  private static final String SYSTEM_WEATHER = "Working with weather";

  private final ChatClient chatClient;

  public ToolService(ChatClient.Builder builder, TokenCounterAdvisor tokenCounterAdvisor,
                     AvailableToolsLoggingAdvisor availableToolsLoggingAdvisor, DateTimeTools dateTimeTools, WeatherTools weatherTools) {
    chatClient = builder.defaultAdvisors(tokenCounterAdvisor, availableToolsLoggingAdvisor)
        .defaultTools(dateTimeTools, weatherTools)
        .build();
  }

  /**
   * Has memory
   */
  @RequestLog
  public ToolRs dateTools(ToolRq rq) {
    // TODO: Rework with Spring Security
    var sessionId = UUID.randomUUID().toString();

    return chatClient.prompt()
        .advisors(SessionAdvisors.session(sessionId))
        .toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))
        .system(SYSTEM_DATE)
        .user(rq.question())
        .call()
        .entity(ToolRs.class);
  }

  /**
   * Has no memory
   */
  @RequestLog
  public ToolRs weatherTools(ToolRq rq) {
    // TODO: Rework with Spring Security
    var sessionId = UUID.randomUUID().toString();

    return chatClient.prompt()
        .advisors(SessionAdvisors.session(sessionId))
        .toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))
        .system(SYSTEM_WEATHER)
        .user(rq.question())
        .call()
        .entity(ToolRs.class);
  }
}
