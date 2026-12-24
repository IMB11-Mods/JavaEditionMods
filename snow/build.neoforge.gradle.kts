plugins {
    id("imb11.neoforge-mod")
}

val mruProject = project(":mru:${project.name}")
evaluationDependsOn(mruProject.path)

val sodiumDistribution = configurations.create("sodiumDistribution") {
    isCanBeConsumed = false
    isTransitive = false
}

dependencies {
    implementation(project(mruProject.path))
    implementation(mcLibrary("yacl-neoforge"))
    add(sodiumDistribution.name, mcLibrary("sodium-neoforge"))
    compileOnly(mcLibrary("iris-neoforge"))
    compileOnly(mcLibrary("serene-seasons-neoforge"))
    compileOnly(mcLibrary("glitchcore-neoforge"))
    compileOnly(mcLibrary("nightconfig-core"))
    compileOnly(libs.jspecify)
    compileOnly(files(provider {
        sodiumDistribution.files.flatMap { zipTree(it).matching { include("META-INF/jarjar/net.caffeinemc.sodium-*-mod.jar") }.files }
    }))
    val withIris = providers.gradleProperty("with_iris").isPresent
    if (withIris || providers.gradleProperty("with_sodium").isPresent) {
        runtimeOnly(mcLibrary("sodium-neoforge"))
    }
    if (withIris) {
        runtimeOnly(mcLibrary("iris-neoforge"))
    }
    if (providers.gradleProperty("with_seasons").isPresent) {
        runtimeOnly(mcLibrary("serene-seasons-neoforge"))
        runtimeOnly(mcLibrary("glitchcore-neoforge"))
    }
}

neoForge {
    interfaceInjectionData.from(mruProject.tasks.named("stonecutterGenerate").map {
        mruProject.layout.buildDirectory.file("generated/stonecutter/main/resources/interfaces.json").get()
    })
    mods {
        register("mru") {
            sourceSet(mruProject.extensions.getByType<SourceSetContainer>().getByName("main"))
        }
    }
}

val modernMinecraft = stonecutter.eval(stonecutter.current.version, ">=26")

stonecutter {
    replacements.string {
        direction = modernMinecraft
        replace("ResourceLocation", "Identifier")
        replace("SnowyDirtBlock", "SnowyBlock")
        replace("net.minecraft.world.level.BlockAndTintGetter", "net.minecraft.client.renderer.block.BlockAndTintGetter")
        replace("net.minecraft.util.FastColor.ARGB32", "net.minecraft.util.ARGB")
        replace("ARGB32.", "ARGB.")
        replace("setUnsaved(true)", "markUnsaved()")
        replace("getPos().toLong()", "getPos().pack()")
        replace("FabricDataOutput", "FabricPackOutput")
        replace("SnowTestHelper.assertValueInBetween(helper, ", "helper.assertValueInBetween(")
    }
}

val sectionBufferAlphaMixin = stonecutter.eval(stonecutter.current.version, ">=26.4")
val excludedMixins = buildList {
    add("frost.compat.IndigoBlockRenderInfoMixin")
    add("snowlogging.client.LevelChunkMixin")
    if (!sectionBufferAlphaMixin) {
        add("frost.client.SectionBufferBuilderMixin")
    }
    if (modernMinecraft) {
        addAll(listOf(
            "snowlogging.ChunkSerializerMixin",
            "frost.client.ModelBlockRendererMixin",
            "frost.client.ProgramMixin",
            "frost.client.ShaderInstanceMixin",
            "frost.compat.SodiumShaderInterfaceMixin",
            "frost.compat.SodiumShaderLoaderMixin"
        ))
    } else {
        addAll(listOf(
            "snowlogging.SerializableChunkDataMixin",
            "frost.client.GlobalSettingsUniformMixin",
            "frost.compat.ShaderIncludeMixin",
            "frost.compat.ShaderManagerMixin",
            "frost.compat.SodiumGlobalUniformsMixin"
        ))
    }
}
tasks.processResources {
    inputs.property("excludedMixins", excludedMixins)
    filesMatching("snow.mixins.json") {
        filter { line -> if (line.trim().removeSurrounding("\"", "\",") in excludedMixins) "" else line }
    }
}
