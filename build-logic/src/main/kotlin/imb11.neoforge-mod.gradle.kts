import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("net.neoforged.moddev")
    id("imb11.mod")
}

val catalog = minecraftCatalog
val minecraftVersion = project.minecraftVersion
val metadata = modMetadata

neoForge {
    enable {
        version = catalog.findVersion("neoforge").get().requiredVersion
        isDisableRecompilation = providers.environmentVariable("CI").map { it == "true" }.getOrElse(false)
    }
    validateAccessTransformers = true
    mods {
        register(metadata.id) {
            sourceSet(sourceSets["main"])
        }
    }
    runs {
        configureEach {
            ideName.set("${metadata.required("mod.name")} - $minecraftVersion - NeoForge - ${name.replaceFirstChar { it.titlecase() }}")
            ideFolderName.set(metadata.required("mod.name"))
        }
        register("client") {
            client()
            gameDirectory.set(rootProject.layout.projectDirectory.dir("run/${metadata.id}/$minecraftVersion/neoforge/client$compatRunSuffix"))
            if (providers.gradleProperty("with_iris").isPresent || providers.gradleProperty("with_sodium").isPresent) {
                systemProperty("neoforge.disableGlValidation", "true")
                systemProperty("neoforge.disableBlaze3DValidation", "true")
            }
        }
        if (metadata.optional("mod.environment") != "client") {
            register("server") {
                server()
                gameDirectory.set(rootProject.layout.projectDirectory.dir("run/${metadata.id}/$minecraftVersion/neoforge/server"))
            }
        }
        if (providers.gradleProperty("gametest").isPresent && metadata.optional("mod.gametest").toBoolean()) {
            register("gameTestServer") {
                type = "gameTestServer"
                gameDirectory.set(rootProject.layout.projectDirectory.dir("run/${metadata.id}/$minecraftVersion/neoforge/gametest"))
                systemProperty("neoforge.enabledGameTestNamespaces", metadata.id)
            }
        }
    }
}

addCompatCompileOnly("compileOnly")
addCompatRuntime("runtimeOnly")

tasks.named("prepareClientRun") {
    val clientConfig = rootProject.file("run/${metadata.id}/$minecraftVersion/neoforge/client$compatRunSuffix/config/neoforge-client.toml")
    doLast {
        clientConfig.parentFile.mkdirs()
        val text = if (clientConfig.exists()) clientConfig.readText() else ""
        val setting = Regex("(?m)^showLoadWarnings = \\w+$")
        clientConfig.writeText(if (setting.containsMatchIn(text)) text.replace(setting, "showLoadWarnings = false") else "showLoadWarnings = false\n$text")
    }
}

tasks.named("createMinecraftArtifacts") {
    dependsOn("stonecutterGenerate")
}

tasks.named<ProcessResources>("processResources") {
    exclude("fabric.mod.json", "**/*.accesswidener", "**/*.classtweaker", "META-INF/mods.toml")
    if (isObfuscatedMinecraft) {
        filesMatching("META-INF/neoforge.mods.toml") {
            filter { line -> line.replace("iconFile", "logoFile") }
        }
    }
}
