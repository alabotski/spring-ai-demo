package by.spring.ai.client.controller.response;

import java.util.List;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ChatRs {

  List<String> answer;
}
