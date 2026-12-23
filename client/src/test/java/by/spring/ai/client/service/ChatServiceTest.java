package by.spring.ai.client.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.AdvisorSpec;

import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.response.ChatRs;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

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

  private ChatService service;

  @BeforeEach
  void setUp() {
    when(builder.defaultAdvisors(tokenCounterAdvisor)).thenReturn(builder);
    when(builder.build()).thenReturn(chatClient);
    service = new ChatService(builder, tokenCounterAdvisor);

    var expected = new ChatRs(List.of("model answer"));
    when(chatClient.prompt()).thenReturn(requestSpec);
    when(requestSpec.advisors(ArgumentMatchers.<Consumer<AdvisorSpec>>any())).thenReturn(requestSpec);
    when(requestSpec.toolContext(anyMap())).thenReturn(requestSpec);
    when(requestSpec.system(anyString())).thenReturn(requestSpec);
    when(requestSpec.user("user question")).thenReturn(requestSpec);
    when(requestSpec.call()).thenReturn(callResponseSpec);
    when(callResponseSpec.entity(ChatRs.class)).thenReturn(expected);
  }

  @Test
  void sendRequestToChat() {
    var response = service.chat(new ChatRq("sys prompt", "user question"));

    assertThat(response.answer()).containsExactly("model answer");
    verify(builder).defaultAdvisors(tokenCounterAdvisor);
    verify(requestSpec).system("sys prompt");
    verify(requestSpec).user("user question");
    verify(callResponseSpec).entity(ChatRs.class);
  }
}
