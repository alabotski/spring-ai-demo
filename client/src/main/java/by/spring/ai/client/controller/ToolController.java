package by.spring.ai.client.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.request.ToolRq;
import by.spring.ai.client.controller.response.ChatRs;
import by.spring.ai.client.controller.response.ToolRs;
import by.spring.ai.client.service.ToolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/tools")
@RequiredArgsConstructor
public class ToolController {

  private final ToolService service;

  @PostMapping("/date")
  public ToolRs dateTools(@RequestBody @Valid ToolRq rq) {
    return service.dateTools(rq);
  }

  @PostMapping("/weather")
  public ToolRs weatherTools(@RequestBody @Valid ToolRq rq) {
    return service.weatherTools(rq);
  }

}
