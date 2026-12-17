package by.spring.ai.client.controller.request;

import jakarta.validation.constraints.NotNull;

public record ToolRq(@NotNull String question) {

}
