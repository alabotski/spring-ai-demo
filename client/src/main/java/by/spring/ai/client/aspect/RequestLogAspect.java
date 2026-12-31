package by.spring.ai.client.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import by.spring.ai.client.controller.request.ChatRq;
import by.spring.ai.client.controller.request.McpRq;
import by.spring.ai.client.controller.request.ToolRq;

/**
 * Logs the request DTO of every {@code @RequestLog}-annotated method through a single pointcut.
 */
@Aspect
@Component
public class RequestLogAspect {

  private static final String NOT_FOUND_ERROR = "not_found";

  private static boolean tryLogRequest(Logger logger, Object request) {
    return switch (request) {
      case ChatRq(String prompt, String question) -> {
        logger.info("Sending request systemText: \"{}\", userText: \"{}\"", prompt, question);
        yield true;
      }
      case McpRq(String prompt, String question) -> {
        logger.info("Sending request systemText: \"{}\", userText: \"{}\"", prompt, question);
        yield true;
      }
      case ToolRq(String question) -> {
        logger.info("Sending request userText: \"{}\"", question);
        yield true;
      }
      default -> false;
    };
  }

  @Before("@annotation(RequestLog)")
  public void logMethod(JoinPoint joinPoint) {
    var logger = LoggerFactory.getLogger(joinPoint.getSignature().getDeclaringType());
    for (var arg : joinPoint.getArgs()) {
      if (tryLogRequest(logger, arg)) {
        return;
      }
    }
    logger.error(NOT_FOUND_ERROR);
  }
}
