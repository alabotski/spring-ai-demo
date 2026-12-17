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

import by.spring.ai.client.advisor.AvailableToolsLoggingAdvisor;
import by.spring.ai.client.advisor.TokenCounterAdvisor;
import by.spring.ai.client.controller.request.ToolRq;
import by.spring.ai.client.controller.response.ToolRs;
import by.spring.ai.client.tool.DateTimeTools;
import by.spring.ai.client.tool.WeatherTools;

@ExtendWith(MockitoExtension.class)
class ToolServiceTest {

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
  private AvailableToolsLoggingAdvisor availableToolsLoggingAdvisor;

  @Mock
  private DateTimeTools dateTimeTools;

  @Mock
  private WeatherTools weatherTools;

  private ToolService service;

  @BeforeEach
  void setUp() {
    when(builder.defaultAdvisors(tokenCounterAdvisor, availableToolsLoggingAdvisor)).thenReturn(builder);
    when(builder.defaultTools(dateTimeTools, weatherTools)).thenReturn(builder);
    when(builder.build()).thenReturn(chatClient);
    service = new ToolService(builder, tokenCounterAdvisor, availableToolsLoggingAdvisor, dateTimeTools, weatherTools);

    var expected = new ToolRs(List.of("model answer"));
    when(chatClient.prompt()).thenReturn(requestSpec);
    when(requestSpec.advisors(ArgumentMatchers.<Consumer<AdvisorSpec>>any())).thenReturn(requestSpec);
    when(requestSpec.toolContext(anyMap())).thenReturn(requestSpec);
    when(requestSpec.system(anyString())).thenReturn(requestSpec);
    when(requestSpec.user("user question")).thenReturn(requestSpec);
    when(requestSpec.call()).thenReturn(callResponseSpec);
    when(callResponseSpec.entity(ToolRs.class)).thenReturn(expected);
  }

  @Test
  void sendRequestToDateTools() {
    var response = service.dateTools(new ToolRq("user question"));

    assertThat(response.answer()).containsExactly("model answer");
    verify(builder).defaultAdvisors(tokenCounterAdvisor, availableToolsLoggingAdvisor);
    verify(builder).defaultTools(dateTimeTools, weatherTools);
    verify(requestSpec).user("user question");
    verify(callResponseSpec).entity(ToolRs.class);
  }

  @Test
  void sendRequestToWeatherTools() {
    var response = service.weatherTools(new ToolRq("user question"));

    assertThat(response.answer()).containsExactly("model answer");
    verify(builder).defaultAdvisors(tokenCounterAdvisor, availableToolsLoggingAdvisor);
    verify(builder).defaultTools(dateTimeTools, weatherTools);
    verify(requestSpec).user("user question");
    verify(callResponseSpec).entity(ToolRs.class);
  }
}
