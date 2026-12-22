plugins {
    id("java-conventions")
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"
description = "Client application"

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.aspectj)
//    implementation(libs.spring.boot.starter.security)
//    implementation(libs.spring.boot.starter.security.oauth2.client)
    implementation(libs.spring.ai.starter.model.openai)
    implementation(libs.spring.ai.starter.tool.search.advisor)
    implementation(libs.spring.ai.starter.mcp.client)
//    implementation(libs.mcp.client.security.spring.boot)
    implementation("org.springframework.ai:spring-ai-vector-store")
    implementation("org.springframework.ai:spring-ai-session-advisor")
    implementation("org.springframework.ai:spring-ai-starter-model-transformers")

//    testImplementation(libs.spring.boot.starter.security.oauth2.client.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${libs.versions.springAi.get()}")
    }
}
