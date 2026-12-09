plugins {
    java
    alias(libs.plugins.freefair.lombok)
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.dependency.management)
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"
description = "Spring AI server"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.ai.starter.model.openai)
    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${libs.versions.springAi.get()}")
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    // Spring AI validates the key at context startup; tests do not need a real one — substitute a dummy
    environment("OPENAI_API_KEY", "test-key")
}