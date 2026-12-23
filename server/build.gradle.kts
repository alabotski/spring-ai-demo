plugins {
    id("java-conventions")
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"
description = "Server application"

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
//    implementation(libs.spring.boot.starter.security.oauth2.resource.server)
//    implementation(libs.mcp.server.security.spring.boot)
    implementation(libs.spring.ai.starter.mcp.server.webmvc)

    testImplementation(libs.testcontainers.keycloak)
    testImplementation(libs.testcontainers.junit.jupiter)

//    testImplementation(libs.spring.boot.starter.security.oauth2.resource.server.test)
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${libs.versions.springAi.get()}")
    }
}
