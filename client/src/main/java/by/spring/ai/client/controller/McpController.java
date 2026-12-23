package by.spring.ai.client.controller;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import by.spring.ai.client.controller.request.McpRq;
import by.spring.ai.client.controller.response.McpRs;
import by.spring.ai.client.service.McpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpController {

  private final McpService service;

  @GetMapping
  public String coffee(String coffee) {
    return service.coffee(coffee);
  }

  @PostMapping
  public McpRs coffee(@RequestBody @Valid McpRq rq) {
    return service.coffee(rq);
  }

  @GetMapping("/list")
  public List<String> mcpList() {
    return service.mcpList();
  }
}
