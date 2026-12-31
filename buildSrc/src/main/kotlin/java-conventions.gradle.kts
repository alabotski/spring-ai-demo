plugins {
    java
    id("java-library")
    id("io.freefair.lombok")
    id("io.spring.dependency-management")
    id("org.springframework.boot")
}

repositories {
    mavenCentral()
    gradlePluginPortal()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

// These are application modules: only the Spring Boot repackaged jar is needed.
// Disabling the plain jar keeps build/libs/*.jar unambiguous for the Dockerfile COPY.
tasks.named("jar") {
    enabled = false
}

val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")

dependencies {
    testImplementation(libs.findLibrary("spring-boot-starter-webmvc-test").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    testLogging {
        events("passed")
    }
}
