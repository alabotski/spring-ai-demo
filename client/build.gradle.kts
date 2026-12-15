plugins {
    id("java-conventions")
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"
description = "Client application"

dependencies {
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.ai.starter.model.openai)
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${libs.versions.springAi.get()}")
    }
}
