pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.8.3"
}

val obfuscatedVersions = listOf(
    "1.14.4",
    "1.15.2",
    "1.16.5",
    "1.17.1",
    "1.18.2",
    "1.19.4",
    "1.20.1",
    "1.20.6",
    "1.21.1",
    "1.21.3",
    "1.21.4",
    "1.21.5",
    "1.21.6",
    "1.21.9",
    "1.21.10",
    "1.21.11",
)
val unobfuscatedVersions = listOf(
    "26.1",
    "26.2",
    "26.3",
    "26.4",
)
val mainVersion = "26.3"

// JitPack stops builds after 15 minutes, too short for every version, so each tag (<mod version>-mc<Minecraft version>) builds one.
val jitpackVersion = if (System.getenv("JITPACK") == "true") {
    val tag = System.getenv("VERSION").orEmpty()
    tag.substringAfterLast("-mc", "").also {
        require(it in obfuscatedVersions + unobfuscatedVersions) {
            "JitPack builds only tags named <mod version>-mc<Minecraft version>, not '$tag'"
        }
    }
} else null

// Stonecutter needs the main version, which the committed sources are in.
fun selected(versions: List<String>) =
    versions.filter { jitpackVersion == null || it == jitpackVersion || it == mainVersion }

stonecutter {
    create(rootProject) {
        // See https://stonecutter.kikugie.dev/wiki/start/#choosing-minecraft-versions
        selected(obfuscatedVersions).takeIf { it.isNotEmpty() }
            ?.let { versions(it).buildscript("build.gradle.kts") }
        versions(selected(unobfuscatedVersions)).buildscript("unobfuscated.gradle.kts")
        vcsVersion = mainVersion
    }
}

rootProject.name = "Ryan'sRenderingKit"