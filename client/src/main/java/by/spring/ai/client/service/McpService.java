package by.spring.ai.client.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.mcp.modern.client.SyncModernMcpConnection;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.stereotype.Service;

import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.aspect.RequestLog;
import by.spring.ai.client.controller.request.McpRq;
import by.spring.ai.client.controller.response.McpRs;
import io.modelcontextprotocol.modern.McpSchema.ListToolsResult;
import io.modelcontextprotocol.modern.client.McpSyncClient;
import io.modelcontextprotocol.modern.client.McpSyncClient.ListToolsSpec;

@Service
public class McpService {

  private final ChatClient chatClient;
  private final List<SyncModernMcpConnection> connections;

  public McpService(ChatClient.Builder builder, TokenCounterAdvisor tokenCounterAdvisor,
                    SyncMcpToolCallbackProvider syncMcpToolCallbackProvider, List<SyncModernMcpConnection> connections) {
    chatClient = builder.defaultAdvisors(tokenCounterAdvisor)
        .defaultTools(syncMcpToolCallbackProvider)
        .build();
    this.connections = connections;
  }

  public String coffee(String coffee) {
    // TODO: Rework with Spring Security
    var sessionId = UUID.randomUUID().toString();

    return chatClient.prompt()
        .advisors(SessionAdvisors.session(sessionId))
        .toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))
        .user(coffee)
        .call()
        .content();
  }

  @RequestLog
  public McpRs coffee(McpRq rq) {
    // TODO: Rework with Spring Security
    var sessionId = UUID.randomUUID().toString();

    return chatClient.prompt()
        .advisors(SessionAdvisors.session(sessionId))
        .toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))
        .system(rq.prompt())
        .user(rq.question())
        .call()
        .entity(McpRs.class);
  }

  public List<String> mcpList() {
    return connections.stream()
        .map(SyncModernMcpConnection::client)
        .map(McpSyncClient::listTools)
        .map(ListToolsSpec::list)
        .map(ListToolsResult::tools)
        .flatMap(List::stream)
        .map(tool -> "Name: " + tool.name()
            + " | Description: " + tool.description()
            + " | Input Schema: " + tool.inputSchema())
        .toList();
  }
}
