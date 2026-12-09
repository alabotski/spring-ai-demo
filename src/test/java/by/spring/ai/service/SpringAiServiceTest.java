package by.spring.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import by.spring.ai.controller.request.AiRq;
import by.spring.ai.controller.response.AiRs;

@ExtendWith(MockitoExtension.class)
class SpringAiServiceTest {

  @Mock
  private ChatClient.Builder chatClientBuilder;

  @Mock
  private ChatClient chatClient;

  @Mock
  private ChatClient.ChatClientRequestSpec requestSpec;

  @Mock
  private ChatClient.CallResponseSpec callResponseSpec;

  @InjectMocks
  private SpringAiService service;

  @Test
  void sendPromptSendsSystemAndUserMessagesAndWrapsAnswer() {
    when(chatClientBuilder.build()).thenReturn(chatClient);
    when(chatClient.prompt()).thenReturn(requestSpec);
    when(requestSpec.system("sys prompt")).thenReturn(requestSpec);
    when(requestSpec.user("user question")).thenReturn(requestSpec);
    when(requestSpec.call()).thenReturn(callResponseSpec);
    when(callResponseSpec.content()).thenReturn("model answer");

    AiRs response = service.sendPrompt(new AiRq("sys prompt", "user question"));

    assertEquals("model answer", response.getAnswer());
    verify(requestSpec).system("sys prompt");
    verify(requestSpec).user("user question");
  }
}
