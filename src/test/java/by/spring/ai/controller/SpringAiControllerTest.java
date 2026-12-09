package by.spring.ai.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import by.spring.ai.controller.response.AiRs;
import by.spring.ai.service.SpringAiService;

@ExtendWith(MockitoExtension.class)
class SpringAiControllerTest {

  @Mock
  private SpringAiService service;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(new SpringAiController(service)).build();
  }

  @Test
  void returnsAnswerForValidRequest() throws Exception {
    when(service.sendPrompt(any())).thenReturn(AiRs.builder().answer("42").build());

    mockMvc.perform(post("/")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\",\"question\":\"q\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.answer").value("42"));
  }

  @Test
  void rejectsRequestWithoutQuestion() throws Exception {
    mockMvc.perform(post("/")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"p\"}"))
        .andExpect(status().isBadRequest());
  }
}
