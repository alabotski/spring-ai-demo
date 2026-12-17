package by.spring.ai.client.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import by.spring.ai.client.controller.response.ChatRs;
import by.spring.ai.client.service.ChatService;
import lombok.RequiredArgsConstructor;

@WebMvcTest({ChatController.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@MockitoBean(types = ChatService.class)
class ChatControllerIT {

  private final MockMvc mockMvc;
  private final ChatService service;

  @Test
  void returnsAnswerForValidRequest() throws Exception {
    when(service.chat(any())).thenReturn(new ChatRs(List.of("42")));

    var result = mockMvc.perform(post("/chat")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\",\"question\":\"q\"}"))
        .andReturn();

    var response = result.getResponse();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentAsString()).contains("\"answer\":[\"42\"]");
  }

  @Test
  void rejectsRequestWithoutQuestion() throws Exception {
    var result = mockMvc.perform(post("/chat")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\"}"))
        .andReturn();

    assertThat(result.getResponse().getStatus()).isEqualTo(400);
  }
}
