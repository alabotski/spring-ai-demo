package by.spring.ai.client.controller;

import java.util.List;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import by.spring.ai.client.service.McpService;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpController {

  private final McpService service;

  @GetMapping
  public String mcp(String rq) {
    return service.mcp(rq);
  }

  @GetMapping("/list")
  public List<ToolCallback> mcpList() {
    return service.mcpList();
  }
}
