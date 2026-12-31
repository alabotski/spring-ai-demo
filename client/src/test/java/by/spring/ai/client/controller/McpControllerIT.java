package by.spring.ai.client.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import by.spring.ai.client.controller.request.McpRq;
import by.spring.ai.client.controller.response.McpRs;
import by.spring.ai.client.service.McpService;
import lombok.RequiredArgsConstructor;

@WebMvcTest({McpController.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@MockitoBean(types = McpService.class)
class McpControllerIT {

  private final MockMvc mockMvc;
  private final McpService service;

  @Test
  void returnsAnswerForValidRequest() throws Exception {
    when(service.coffee(any(String.class))).thenReturn("42");

    var result = mockMvc.perform(get("/mcp").param("coffee", "q"))
        .andReturn();

    var response = result.getResponse();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentAsString()).contains("42");
  }

  @Test
  void returnsAnswerForValidPostRequest() throws Exception {
    when(service.coffee(any(McpRq.class))).thenReturn(new McpRs(List.of("42")));

    var result = mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\",\"question\":\"q\"}"))
        .andReturn();

    var response = result.getResponse();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentAsString()).contains("\"answer\":[\"42\"]");
  }

  @Test
  void returnsToolList() throws Exception {
    when(service.mcpList()).thenReturn(List.of("Name: testTool | Description: Test tool | Input Schema: {}"));

    var result = mockMvc.perform(get("/mcp/list"))
        .andReturn();

    var response = result.getResponse();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentAsString()).contains("testTool");
  }
}