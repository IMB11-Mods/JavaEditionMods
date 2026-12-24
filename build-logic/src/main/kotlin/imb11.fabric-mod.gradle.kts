import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.fabricmc.loom.api.fabricapi.FabricApiExtension
import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("imb11.mod")
}

val targetMinecraftVersion = project.minecraftVersion
val metadata = modMetadata

if (isObfuscatedMinecraft) {
    apply(plugin = "net.fabricmc.fabric-loom-remap")
    dependencies {
        "mappings"(project.the<LoomGradleExtensionAPI>().officialMojangMappings())
    }
} else {
    apply(plugin = "net.fabricmc.fabric-loom")
    listOf("implementation", "compileOnly", "runtimeOnly", "localRuntime").forEach { target ->
        val modConfiguration = configurations.create("mod${target.replaceFirstChar { it.titlecase() }}") {
            isCanBeConsumed = false
            isCanBeResolved = false
        }
        configurations.named(target) { extendsFrom(modConfiguration) }
    }
}

dependencies {
    "minecraft"("com.mojang:minecraft:$targetMinecraftVersion")
    "modImplementation"(mcLibrary("fabric-loader"))
    "modImplementation"(mcLibrary("fabric-api"))
}

addCompatCompileOnly("modCompileOnly")
addCompatRuntime("modLocalRuntime")

configure<LoomGradleExtensionAPI> {
    mods {
        register(metadata.id) {
            sourceSet(project.the<SourceSetContainer>()["main"])
        }
    }
    runs {
        if (metadata.optional("mod.environment") == "client") {
            remove(getByName("server"))
        }
        configureEach {
            isIdeConfigGenerated = true
            configName = "${metadata.required("mod.name")} - $targetMinecraftVersion - Fabric - ${name.replaceFirstChar { it.titlecase() }}"
            ideConfigFolder.set(metadata.required("mod.name"))
            runDir(rootProject.file("run/${metadata.id}/$targetMinecraftVersion/fabric/$name$compatRunSuffix").relativeTo(project.projectDir).invariantSeparatorsPath)
        }
    }
}

if (metadata.optional("mod.datagen").toBoolean()) {
    // Generated data is shared by both loaders of a Minecraft version, see imb11.mod
    configure<FabricApiExtension> {
        configureDataGeneration {
            outputDirectory = requireNotNull(project.parent).file("src/generated/$targetMinecraftVersion")
            addToResources = false
            client = true
        }
    }

    the<LoomGradleExtensionAPI>().runs.named("datagen") {
        configName = "${metadata.required("mod.name")} - $targetMinecraftVersion - Fabric - Data Generation"
    }
}

if (providers.gradleProperty("gametest").isPresent && metadata.optional("mod.gametest").toBoolean()) {
    configure<FabricApiExtension> {
        configureTests {
            createSourceSet = false
            enableGameTests = metadata.optional("mod.environment") != "client"
            enableClientGameTests = metadata.optional("mod.clientGametest").toBoolean()
            eula = true
        }
    }
}

tasks.named<ProcessResources>("processResources") {
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "META-INF/accesstransformer.cfg", "interfaces.json")
}
