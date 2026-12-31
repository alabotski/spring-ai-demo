package by.spring.ai.client.aspect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.request.McpRq;
import by.spring.ai.client.controller.request.ToolRq;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

class RequestLogAspectTest {

  private static final Logger TARGET = (Logger) LoggerFactory.getLogger(LogTarget.class);

  private final RequestLogAspect aspect = new RequestLogAspect();

  private ListAppender<ILoggingEvent> appender;
  private Level originalLevel;

  @BeforeEach
  void setUp() {
    originalLevel = TARGET.getLevel();
    TARGET.setLevel(Level.INFO);
    appender = new ListAppender<>();
    appender.start();
    TARGET.addAppender(appender);
  }

  @AfterEach
  void tearDown() {
    TARGET.detachAppender(appender);
    TARGET.setLevel(originalLevel);
  }

  @Test
  void logsChatRequestWithSystemAndUserText() {
    invokeWith(new ChatRq("system prompt", "user question"));

    assertThat(appender.list).singleElement()
        .satisfies(event -> {
          assertThat(event.getLevel()).isEqualTo(Level.INFO);
          assertThat(event.getFormattedMessage())
              .isEqualTo("Sending request systemText: \"system prompt\", userText: \"user question\"");
        });
  }

  @Test
  void logsMcpRequestWithSystemAndUserText() {
    invokeWith(new McpRq("system prompt", "user question"));

    assertThat(appender.list).singleElement()
        .satisfies(event -> {
          assertThat(event.getLevel()).isEqualTo(Level.INFO);
          assertThat(event.getFormattedMessage())
              .isEqualTo("Sending request systemText: \"system prompt\", userText: \"user question\"");
        });
  }

  @Test
  void logsToolRequestWithUserTextOnly() {
    invokeWith(new ToolRq("user question"));

    assertThat(appender.list).singleElement()
        .satisfies(event -> {
          assertThat(event.getLevel()).isEqualTo(Level.INFO);
          assertThat(event.getFormattedMessage()).isEqualTo("Sending request userText: \"user question\"");
        });
  }

  @Test
  void logsErrorWhenNoRequestDtoInArgs() {
    invokeWith("not a request dto");

    assertThat(appender.list).singleElement()
        .satisfies(event -> {
          assertThat(event.getLevel()).isEqualTo(Level.ERROR);
          assertThat(event.getFormattedMessage()).isEqualTo("not_found");
        });
  }

  private void invokeWith(Object... args) {
    var signature = mock(Signature.class);
    when(signature.getDeclaringType()).thenReturn(LogTarget.class);
    var joinPoint = mock(JoinPoint.class);
    when(joinPoint.getSignature()).thenReturn(signature);
    when(joinPoint.getArgs()).thenReturn(args);

    aspect.logMethod(joinPoint);
  }

  /**
   * Stand-in for the declaring type of an annotated service method.
   */
  static class LogTarget {

  }
}
