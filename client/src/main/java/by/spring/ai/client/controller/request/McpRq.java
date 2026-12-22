package by.spring.ai.client.controller.request;

import jakarta.validation.constraints.NotNull;

public record McpRq(String prompt, @NotNull String question) {

}
