package by.spring.ai.client.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.AdvisorSpec;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;

import by.spring.ai.client.advisor.TokenCounterAdvisor;
import io.modelcontextprotocol.modern.McpSchema;
import io.modelcontextprotocol.modern.client.McpSyncClient;

@ExtendWith(MockitoExtension.class)
class McpServiceTest {

  @Mock
  private ChatClient.Builder builder;

  @Mock
  private ChatClient chatClient;

  @Mock
  private ChatClient.ChatClientRequestSpec requestSpec;

  @Mock
  private ChatClient.CallResponseSpec callResponseSpec;

  @Mock
  private TokenCounterAdvisor tokenCounterAdvisor;

  @Mock
  private SyncMcpToolCallbackProvider syncMcpToolCallbackProvider;

  @Mock
  private McpSyncClient mcpSyncClient;

  @Mock
  private McpSyncClient.ListToolsSpec listToolsSpec;

  private McpService service;

  @BeforeEach
  void setUp() {
    when(builder.defaultAdvisors(tokenCounterAdvisor)).thenReturn(builder);
    when(builder.defaultTools(syncMcpToolCallbackProvider)).thenReturn(builder);
    when(builder.build()).thenReturn(chatClient);
    service = new McpService(builder, tokenCounterAdvisor, syncMcpToolCallbackProvider, List.of(mcpSyncClient));
  }

  @Test
  void sendRequestToMcp() {
    when(chatClient.prompt()).thenReturn(requestSpec);
    when(requestSpec.advisors(ArgumentMatchers.<Consumer<AdvisorSpec>>any())).thenReturn(requestSpec);
    when(requestSpec.toolContext(anyMap())).thenReturn(requestSpec);
    when(requestSpec.user("user question")).thenReturn(requestSpec);
    when(requestSpec.call()).thenReturn(callResponseSpec);
    when(callResponseSpec.content()).thenReturn("model answer");

    var response = service.mcp("user question");

    assertThat(response).isEqualTo("model answer");
    verify(builder).defaultAdvisors(tokenCounterAdvisor);
    verify(builder).defaultTools(syncMcpToolCallbackProvider);
    verify(requestSpec).user("user question");
    verify(callResponseSpec).content();
  }

  @Test
  void returnsFormattedToolList() {
    when(mcpSyncClient.listTools()).thenReturn(listToolsSpec);
    when(listToolsSpec.list()).thenReturn(new McpSchema.ListToolsResult(
        List.of(new McpSchema.Tool("testTool", null, "Test tool", Map.of("type", "object"), null, null, null, null)),
        null, 0L, McpSchema.CacheScope.PRIVATE, "complete", null));

    var response = service.mcpList();

    assertThat(response).containsExactly(
        "Name: testToolDescription: Test toolInput Schema: {type=object}");
  }
}