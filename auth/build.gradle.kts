plugins {
    id("java-conventions")
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"
description = "Auth application"

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.security.oauth2.authorization.server)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.mcp.authorization.server.spring.boot)

    implementation(libs.flyway.database.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.testcontainers.junit.jupiter)

    testImplementation(libs.spring.boot.starter.jdbc.test)
    testImplementation(libs.spring.boot.starter.security.oauth2.authorization.server.test)
}
