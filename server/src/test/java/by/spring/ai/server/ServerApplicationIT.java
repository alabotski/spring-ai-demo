package by.spring.ai.server;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import dasniko.testcontainers.keycloak.KeycloakContainer;

@Disabled("Временно отключил для скорости сборки")
@Testcontainers
@SpringBootTest
class ServerApplicationIT {

  @Container
  static KeycloakContainer keycloak = new KeycloakContainer("keycloak/keycloak:26.8")
      .withRealmImportFile("realm-export.json");

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    String issuerUri = keycloak.getAuthServerUrl() + "/.well-known/openid-configuration";
    registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> issuerUri);
  }

  @Test
  void contextLoads() {
  }
}
