plugins {
    id("net.fabricmc.fabric-loom")
    id("me.modmuss50.mod-publish-plugin")
    id("signing")
    id("com.vanniktech.maven.publish")
}

val minecraft = stonecutter.current.version

val requiredJava = JavaVersion.VERSION_25

val accesswidener = when {
    stonecutter.eval(minecraft, "<=26.2") -> "26.1.accesswidener"
    stonecutter.eval(minecraft, "<=26.3") -> "26.3.accesswidener"
    else -> "26.4.accesswidener"
}

val era = when {
    stonecutter.eval(minecraft, ">=26.1") -> "submit"
    stonecutter.eval(minecraft, ">=1.21.5") -> "pipeline"
    stonecutter.eval(minecraft, ">=1.20.6") -> "meshdata"
    else -> "gl"
}

extra["era"] = era
extra["requiredJava"] = requiredJava
extra["accesswidener"] = accesswidener
extra["renderingApi"] = "fabric-rendering-v1"
extra["commandApi"] = "fabric-command-api-v2"
apply(from = rootProject.file("common.gradle"))

// 26.2's version manifest lists org.lwjgl:lwjgl only with natives classifiers, so Loom 1.15 takes its LWJGL for an
// old one and limits org.lwjgl to its Maven Central mirror, which lacks Mojang's lwjgl-freetype build. Mojang's
// library repository has every LWJGL artifact 26.2 needs. Fixed in Loom 1.19.7; drop this when upgrading.
if (minecraft == "26.2") {
    repositories.withType<MavenArtifactRepository>().configureEach {
        if (name == "MavenCentralLWJGL") {
            setUrl("https://libraries.minecraft.net/")
        }
    }
}

// From 26.4 every org.lwjgl:lwjgl version ends in -mojang, which Loom 1.15's LWJGL upgrade check cannot parse.
// Mojang's own LWJGL already supports current Java, so that processor is replaced by one that never applies.
// Fixed in Loom 1.19.7; drop this when upgrading.
if (stonecutter.eval(minecraft, ">=26.4")) {
    val loomExt = extensions.getByName("loom") as net.fabricmc.loom.LoomGradleExtension
    loomExt.libraryProcessors.set(
        net.fabricmc.loom.configuration.providers.minecraft.library.LibraryProcessorManager.DEFAULT_LIBRARY_PROCESSORS.map { factory ->
            net.fabricmc.loom.configuration.providers.minecraft.library.LibraryProcessorManager.LibraryProcessorFactory { platform, context ->
                val processor = factory.apply(platform, context)
                if (processor is net.fabricmc.loom.configuration.providers.minecraft.library.processors.LWJGL3UpgradeLibraryProcessor) {
                    object : net.fabricmc.loom.configuration.providers.minecraft.library.LibraryProcessor(platform, context) {
                        override fun getApplicationResult() =
                            net.fabricmc.loom.configuration.providers.minecraft.library.LibraryProcessor.ApplicationResult.DONT_APPLY
                    }
                } else processor
            }
        }
    )
}

dependencies {
    /**
     * Fetches only the required Fabric API modules to not waste time downloading all of them for each version.
     * @see <a href="https://github.com/FabricMC/fabric">List of Fabric API modules</a>
     */
    fun fapi(vararg modules: String) {
        for (it in modules) implementation(fabricApi.module(it, property("deps.fabric_api") as String))
    }

    minecraft("com.mojang:minecraft:${property("minecraft")}")
    implementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    fapi("fabric-lifecycle-events-v1","fabric-rendering-v1", "fabric-resource-loader-v0", "fabric-content-registries-v0", "fabric-command-api-v2")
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
    from(tasks.jar.map { it.archiveFile })
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    dependsOn("build")
}

publishMods {
    file = tasks.jar.flatMap { it.archiveFile }
    additionalFiles.from(tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })
}
