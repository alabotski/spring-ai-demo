plugins {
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

val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")

sourceSets {
    create("intTest") {
        compileClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().output
    }
}

val intTestImplementation = configurations.getByName("intTestImplementation") {
    extendsFrom(configurations.implementation.get())
}
val intTestRuntimeOnly = configurations.getByName("intTestRuntimeOnly")

configurations["intTestRuntimeOnly"].extendsFrom(configurations.runtimeOnly.get())

dependencies {
    testImplementation(libs.findLibrary("spring-boot-starter-webmvc-test").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
    intTestImplementation(libs.findLibrary("spring-boot-starter-webmvc-test").get())
    intTestRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    testLogging {
        events("passed")
    }
}

val integrationTest = tasks.register<Test>("integrationTest") {
    description = "Runs integration tests."
    group = "verification"

    testClassesDirs = sourceSets["intTest"].output.classesDirs
    classpath = sourceSets["intTest"].runtimeClasspath
    shouldRunAfter("test")

    useJUnitPlatform()

    testLogging {
        events("passed")
    }
}

tasks.check { dependsOn(integrationTest) }
