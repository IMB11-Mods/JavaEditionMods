import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("net.fabricmc.fabric-loom")
    id("imb11.mod")
}

val targetMinecraftVersion = project.minecraftVersion
val metadata = modMetadata

dependencies {
    "minecraft"("com.mojang:minecraft:$targetMinecraftVersion")
    implementation(mcLibrary("fabric-loader"))
    implementation(mcLibrary("fabric-api"))
}

addCompatCompileOnly()
addCompatRuntime("localRuntime")

loom {
    mods {
        register(metadata.id) {
            sourceSet(sourceSets["main"])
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
    fabricApi {
        configureDataGeneration {
            outputDirectory = requireNotNull(project.parent).file("src/generated/$targetMinecraftVersion")
            addToResources = false
            client = true
        }
    }

    loom.runs.named("datagen") {
        configName = "${metadata.required("mod.name")} - $targetMinecraftVersion - Fabric - Data Generation"
    }
}

if (providers.gradleProperty("gametest").isPresent && metadata.optional("mod.gametest").toBoolean()) {
    fabricApi {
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
