plugins {
    id("net.fabricmc.fabric-loom-remap")
    id("me.modmuss50.mod-publish-plugin")
    id("signing")
    id("com.vanniktech.maven.publish")
}

val minecraft = stonecutter.current.version

val requiredJava = when {
    stonecutter.eval(minecraft, ">=1.20.6") -> JavaVersion.VERSION_21
    stonecutter.eval(minecraft, ">=1.18") -> JavaVersion.VERSION_17
    stonecutter.eval(minecraft, ">=1.17") -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

val accesswidener = when {
    stonecutter.eval(minecraft, "<1.15") -> "1.14.4.accesswidener"
    stonecutter.eval(minecraft, "<1.17") -> "1.16.5.accesswidener"
    stonecutter.eval(minecraft, "<=1.18.2") -> "1.18.2.accesswidener"
    stonecutter.eval(minecraft, "<=1.20.6") -> "1.20.1.accesswidener"
    stonecutter.eval(minecraft, "<=1.21.4") -> "1.21.4.accesswidener"
    stonecutter.eval(minecraft, "<=1.21.10") -> "1.21.10.accesswidener"
    else -> "1.21.11.accesswidener"
}

val era = when {
    stonecutter.eval(minecraft, ">=26.1") -> "submit"
    stonecutter.eval(minecraft, ">=1.21.5") -> "pipeline"
    stonecutter.eval(minecraft, ">=1.20.6") -> "meshdata"
    stonecutter.eval(minecraft, ">=1.17") -> "gl"
    stonecutter.eval(minecraft, ">=1.15") -> "legacy"
    else -> "glstate"
}

extra["era"] = era
extra["requiredJava"] = requiredJava
extra["accesswidener"] = accesswidener
apply(from = rootProject.file("common.gradle"))

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    // Fabric API is optional for players: only the debug commands use it, and only when it is installed.
    if (stonecutter.eval(minecraft, ">=1.16")) {
        val commandApi = if (stonecutter.eval(minecraft, ">1.18.2")) "fabric-command-api-v2" else "fabric-command-api-v1"
        fabricApi.module(commandApi, property("deps.fabric_api") as String).let {
            modCompileOnly(it)
            modLocalRuntime(it)
        }
        // Old Fabric API modules depend on an old loader, which would end up on the classpath twice.
        for (name in listOf("modCompileOnly", "modLocalRuntime")) {
            configurations.named(name) { exclude(group = "net.fabricmc", module = "fabric-loader") }
        }
    }
    if (stonecutter.eval(minecraft, "<=1.18.2")) {
        implementation("org.joml:joml:1.10.5")
        include("org.joml:joml:1.10.5")
    }
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json") // Useful for interface injection
    accessWidenerPath = rootProject.file("src/main/resources/accesswideners/$accesswidener")
    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
    }

    runConfigs.all {
        ideConfigGenerated(true)
        vmArgs("-Dmixin.debug.export=true") // Exports transformed classes for debugging
        runDir = "../../run" // Shares the run directory between versions
    }
}

// Builds the version into a shared folder in `build/libs/${mod version}/`
tasks.register<Copy>("buildAndCollect") {
    group = "build"
    from(tasks.remapJar.map { it.archiveFile }, tasks.remapSourcesJar.map { it.archiveFile })
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    dependsOn("build")
}

publishMods {
    file = tasks.remapJar.flatMap { it.archiveFile }
    additionalFiles.from(tasks.remapSourcesJar.flatMap { it.archiveFile })
}
