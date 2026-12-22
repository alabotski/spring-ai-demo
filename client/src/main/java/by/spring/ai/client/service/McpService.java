package by.spring.ai.client.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.stereotype.Service;

import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.aspect.McpLog;
import io.modelcontextprotocol.modern.McpSchema.ListToolsResult;
import io.modelcontextprotocol.modern.client.McpSyncClient;
import io.modelcontextprotocol.modern.client.McpSyncClient.ListToolsSpec;

@Service
public class McpService {

  private final ChatClient chatClient;
  private final List<McpSyncClient> mcpSyncClients;

  public McpService(ChatClient.Builder builder, TokenCounterAdvisor tokenCounterAdvisor,
                    SyncMcpToolCallbackProvider syncMcpToolCallbackProvider, List<McpSyncClient> mcpSyncClients) {
    chatClient = builder.defaultAdvisors(tokenCounterAdvisor)
        .defaultTools(syncMcpToolCallbackProvider)
        .build();
    this.mcpSyncClients = mcpSyncClients;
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

  public List<String> mcpList() {
    return mcpSyncClients.stream()
        .map(McpSyncClient::listTools)
        .map(ListToolsSpec::list)
        .map(ListToolsResult::tools)
        .flatMap(List::stream)
        .map(tool -> new StringBuilder()
            .append("Name: ").append(tool.name())
            .append("Description: ").append(tool.description())
            .append("Input Schema: ").append(tool.inputSchema())
            .toString())
        .toList();
  }
}
