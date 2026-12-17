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

import by.spring.ai.client.controller.response.ToolRs;
import by.spring.ai.client.service.ToolService;
import lombok.RequiredArgsConstructor;

@WebMvcTest({ToolController.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@MockitoBean(types = ToolService.class)
class ToolControllerIT {

  private final MockMvc mockMvc;
  private final ToolService service;

  @Test
  void returnsAnswerFromDateTools() throws Exception {
    when(service.dateTools(any())).thenReturn(new ToolRs(List.of("42")));

    var result = mockMvc.perform(post("/tools/date")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"question\":\"q\"}"))
        .andReturn();

    var response = result.getResponse();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentAsString()).contains("\"answer\":[\"42\"]");
  }

  @Test
  void returnsAnswerFromWeatherTools() throws Exception {
    when(service.weatherTools(any())).thenReturn(new ToolRs(List.of("42")));

    var result = mockMvc.perform(post("/tools/weather")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"question\":\"q\"}"))
        .andReturn();

    var response = result.getResponse();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentAsString()).contains("\"answer\":[\"42\"]");
  }

  @Test
  void rejectsRequestWithoutQuestionDateTools() throws Exception {
    var result = mockMvc.perform(post("/tools/date")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\"}"))
        .andReturn();

    assertThat(result.getResponse().getStatus()).isEqualTo(400);
  }

  @Test
  void rejectsRequestWithoutQuestionWeatherTools() throws Exception {
    var result = mockMvc.perform(post("/tools/weather")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\"}"))
        .andReturn();

    assertThat(result.getResponse().getStatus()).isEqualTo(400);
  }

}
