package by.spring.ai.client.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import by.spring.ai.client.controller.request.ToolRq;

@Aspect
@Component
public class ToolLogAspect {

  private final static String NOT_FOUND_ERROR = "not_found";

  @Before("@annotation(ToolLog)")
  public void logMethod(JoinPoint joinPoint) {
    var logger = LoggerFactory.getLogger(joinPoint.getSignature().getDeclaringType());
    Arrays.stream(joinPoint.getArgs())
        .filter(object -> ToolRq.class.isAssignableFrom(object.getClass()))
        .map(ToolRq.class::cast)
        .findFirst()
        .ifPresentOrElse(rq -> logger.info("Отправка запроса userText: \"{}\"", rq.question()),
            () -> logger.info(NOT_FOUND_ERROR));
  }
}
