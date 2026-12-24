plugins {
    id("imb11.fabric-mod")
}

val mruProject = project(":mru:${project.name}")
evaluationDependsOn(mruProject.path)

dependencies {
    implementation(project(mruProject.path, modElements))
    modImplementation(mcLibrary("yacl-fabric"))
    modImplementation(mcLibrary("modmenu"))
    modCompileOnly(mcLibrary("sodium-fabric"))
    modCompileOnly(mcLibrary("iris-fabric"))
    modCompileOnly(mcLibrary("serene-seasons-fabric"))
    modCompileOnly(mcLibrary("glitchcore-fabric"))
    compileOnly(mcLibrary("nightconfig-core"))
    compileOnly(libs.jspecify)
    val withIris = providers.gradleProperty("with_iris").isPresent
    if (withIris || providers.gradleProperty("with_sodium").isPresent) {
        "modLocalRuntime"(mcLibrary("sodium-fabric"))
    }
    if (withIris) {
        "modLocalRuntime"(mcLibrary("iris-fabric"))
    }
    if (providers.gradleProperty("with_seasons").isPresent) {
        "modLocalRuntime"(mcLibrary("serene-seasons-fabric"))
        "modLocalRuntime"(mcLibrary("glitchcore-fabric"))
    }
}

loom {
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
            "frost.compat.SodiumShaderLoaderMixin",
            "frost.compat.IndigoBlockRenderInfoMixin",
            "snowlogging.client.LevelChunkMixin"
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
