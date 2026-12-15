rootProject.name = "Odin"
pluginManagement {

    repositories {
        maven("https://maven.fabricmc.net/") {
            content { includeGroupAndSubgroups("net.fabricmc") }
        }
        mavenCentral()
        gradlePluginPortal()
    }

    val loomVersion = providers.gradleProperty("loom_version").get()
    val kotlinVersion = providers.gradleProperty("kotlin_version").get()

    plugins {
        id("net.fabricmc.fabric-loom") version loomVersion
        kotlin("jvm") version kotlinVersion
        kotlin("plugin.compose") version kotlinVersion
    }
}