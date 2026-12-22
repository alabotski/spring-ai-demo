package by.spring.ai.client.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.aspect.McpLog;

@Service
public class McpService {

  private final ChatClient chatClient;

  //@Autowired
  //private McpSyncClient mcpSyncClient;

  public McpService(ChatClient.Builder builder, TokenCounterAdvisor tokenCounterAdvisor,
                    SyncMcpToolCallbackProvider syncMcpToolCallbackProvider) {
    chatClient = builder.defaultAdvisors(tokenCounterAdvisor)
        .defaultTools(syncMcpToolCallbackProvider)
        .build();
  }

  @McpLog
  public String mcp(String rq) {
    // TODO: Rework with Spring Security
    var sessionId = UUID.randomUUID().toString();

    return chatClient.prompt()
        .advisors(SessionAdvisors.session(sessionId))
        .toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))
        //.system(rq.prompt())
        .user(rq)
        .call()
        .content();
    //.entity(McpRs.class);
  }

  public List<ToolCallback> mcpList() {
    return null;
    //return McpToolUtils.getToolCallbacksFromSyncClients(mcpSyncClient);
  }
}
