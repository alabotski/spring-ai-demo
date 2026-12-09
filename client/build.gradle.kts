plugins {
    java
    alias(libs.plugins.spring.boot)
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"
description = "Client application"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation(libs.spring.boot.starter.web)
    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}