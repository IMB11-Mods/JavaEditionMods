plugins {
    id("imb11.neoforge-mod")
}

val mruProject = project(":mru:${project.name}")
evaluationDependsOn(mruProject.path)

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

dependencies {
    implementation(project(mruProject.path))
    implementation(mcLibrary("yacl-neoforge"))
}

val legacyRendering = stonecutter.eval(stonecutter.current.version, "<26")
val modernMixins = listOf("GuiRendererMixin", "GuiRenderStateMixin", "GuiTextRenderStateMixin", "PictureInPictureRendererMixin")
val legacyMixins = listOf("MinecraftMixin", "RenderSystemMixin", "ScissorStackMixin", "ScreenMixin")
tasks.processResources {
    inputs.property("legacyRendering", legacyRendering)
    filesMatching("inventory_animations.mixins.json") {
        val unused = (if (legacyRendering) modernMixins else legacyMixins).map { "\"$it\"," }
        filter { line ->
            when {
                line.trim() in unused -> ""
                legacyRendering -> line.replace("JAVA_25", "JAVA_21")
                else -> line
            }
        }
    }
}

stonecutter {
    replacements.string {
        direction = !legacyRendering
        replace("ResourceLocation", "Identifier")
    }
    replacements.string {
        direction = !legacyRendering
        replace("net.minecraft.Util", "net.minecraft.util.Util")
    }
    replacements.string {
        direction = !legacyRendering
        id = "!gui_graphics"
        replace("GuiGraphics", "GuiGraphicsExtractor")
    }
}
