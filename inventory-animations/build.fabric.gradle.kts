plugins {
    id("imb11.fabric-mod")
}

val mruProject = project(":mru:${project.name}")
evaluationDependsOn(mruProject.path)

loom {
    mods {
        register("mru") {
            sourceSet(mruProject.extensions.getByType<SourceSetContainer>().getByName("main"))
        }
    }
}

dependencies {
    implementation(project(mruProject.path, modElements))
    modImplementation(mcLibrary("yacl-fabric"))
    modImplementation(mcLibrary("modmenu"))
}

val legacyRendering = stonecutter.eval(stonecutter.current.version, "<26")
val modernMixins = listOf("GuiRendererMixin", "GuiRenderStateMixin", "GuiTextRenderStateMixin", "PictureInPictureRendererMixin")
val legacyMixins = listOf("MinecraftMixin", "RenderSystemMixin", "ScissorStackMixin", "ScreenMixin")
tasks.processResources {
    inputs.property("legacyRendering", legacyRendering)
    filesMatching("inventory_animations.mixins.json") {
        val unused = ((if (legacyRendering) modernMixins else legacyMixins) + "KeyConflictContextMixin").map { "\"$it\"," }
        filter { line ->
            when {
                line.trim() in unused -> ""
                legacyRendering -> line.replace("JAVA_25", "JAVA_21")
                else -> line
            }
        }
    }
    if (legacyRendering) {
        filesMatching("fabric.mod.json") {
            filter { line -> if ("fabric-client-gametest" in line) "" else line }
        }
    }
}

if (legacyRendering) {
    sourceSets.main {
        java.exclude("**/gametest/**")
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
