plugins {
    id("java-conventions")
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"
description = "Auth application"

dependencies {
    implementation(libs.spring.boot.starter.web)
}
