package by.spring.ai.client.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import by.spring.ai.client.controller.request.ChatRq;

@Aspect
@Component
public class ChatLogAspect {

  private final static String NOT_FOUND_ERROR = "not_found";

  @Before("@annotation(by.spring.ai.client.aspect.ChatLog)")
  public void logMethod(JoinPoint joinPoint) {
    var logger = LoggerFactory.getLogger(joinPoint.getSignature().getDeclaringType());
    Arrays.stream(joinPoint.getArgs())
        .filter(object -> ChatRq.class.isAssignableFrom(object.getClass()))
        .map(ChatRq.class::cast)
        .findFirst()
        .ifPresentOrElse(rq -> logger.info("Отправка запроса systemText: \"{}\", userText: \"{}\"", rq.prompt(), rq.question()),
            () -> logger.info(NOT_FOUND_ERROR));
  }
}
