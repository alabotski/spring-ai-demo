plugins {
    `kotlin-dsl`
//    alias(libs.plugins.versions)
}

group = "by.spring.ai"
version = "0.0.1-SNAPSHOT"

repositories {
    gradlePluginPortal()
}
dependencies {
    implementation(plugin(libs.plugins.freefair.lombok))
    implementation(plugin(libs.plugins.spring.boot))
    implementation(plugin(libs.plugins.dependency.management))

    testImplementation(libs.spring.boot.starter.webmvc.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// Helper function that transforms a Gradle Plugin alias from a
// Version Catalog into a valid dependency notation for buildSrc
fun DependencyHandlerScope.plugin(plugin: Provider<PluginDependency>) =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }
