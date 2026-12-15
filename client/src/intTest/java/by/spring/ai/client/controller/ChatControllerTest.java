package by.spring.ai.client.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import by.spring.ai.client.controller.response.ChatRs;
import by.spring.ai.client.service.ChatService;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

  @Mock
  private ChatService service;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(new ChatController(service)).build();
  }

  @Test
  void returnsAnswerForValidRequest1() throws Exception {
    when(service.sendPrompt(any())).thenReturn(ChatRs.builder().answer(List.of("42")).build());

    var result = mockMvc.perform(post("/")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\",\"question\":\"q\"}"))
        .andReturn();

    var response = result.getResponse();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentAsString()).contains("\"answer\":[\"42\"]");
  }

  @Test
  void rejectsRequestWithoutQuestion1() throws Exception {
    var result = mockMvc.perform(post("/")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\"}"))
        .andReturn();

    assertThat(result.getResponse().getStatus()).isEqualTo(400);
  }
}
