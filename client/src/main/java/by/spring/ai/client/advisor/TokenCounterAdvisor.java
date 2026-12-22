package by.spring.ai.client.advisor;

import java.util.concurrent.atomic.AtomicInteger;

import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Prints per-call and running-total token usage — the proof of what tool schemas cost on every request, and what tool search saves.
 */
@Slf4j
@Component
public class TokenCounterAdvisor implements BaseAdvisor {

  private final AtomicInteger requests = new AtomicInteger();
  private final AtomicInteger promptTokens = new AtomicInteger();
  private final AtomicInteger completionTokens = new AtomicInteger();
  private final AtomicInteger totalTokens = new AtomicInteger();

  @Override
  public int getOrder() {
    // Last in the chain, so it sees each iteration's usage.
    return Ordered.LOWEST_PRECEDENCE - 1000;
  }

  @Override
  public @NonNull ChatClientRequest before(@NonNull ChatClientRequest request, @NonNull AdvisorChain chain) {
    return request;
  }

  @Override
  public @NonNull ChatClientResponse after(ChatClientResponse response, @NonNull AdvisorChain chain) {
    var chatResponse = response.chatResponse();
    if (chatResponse == null) {
      return response;
    }

    var usage = chatResponse.getMetadata().getUsage();
    this.requests.incrementAndGet();
    this.promptTokens.addAndGet(usage.getPromptTokens());
    this.completionTokens.addAndGet(usage.getCompletionTokens());
    this.totalTokens.addAndGet(usage.getTotalTokens());

    log.info("Tokens this call: prompt={} completion={} total={}  |  running total over {} call(s): {}",
        usage.getPromptTokens(), usage.getCompletionTokens(), usage.getTotalTokens(), this.requests.get(), this.totalTokens.get());
    return response;
  }

}
