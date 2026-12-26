plugins {
    id("imb11.fabric-mod")
}

dependencies {
    implementation(libs.kaleido)
    implementation(libs.jspecify)

    modCompileOnly(mcLibrary("cloth-fabric"))
    modCompileOnly(mcLibrary("yacl-fabric"))
    modCompileOnly(mcLibrary("modmenu"))
    modCompileOnly(mcLibrary("map-atlases"))
    modCompileOnly(mcLibrary("accessories-fabric")) {
        isTransitive = false
    }
    compileOnly(variantOf(mcLibrary("curios-neoforge")) { classifier("api") })
    compileOnly(variantOf(mcLibrary("neoforge")) { classifier("universal") })
    modCompileOnly(mcLibrary("travelers-backpack-fabric"))
    modCompileOnly(mcLibrary("sophisticated-core-fabric"))
    modCompileOnly(mcLibrary("sophisticated-backpacks-fabric"))
    modCompileOnly(mcLibrary("porting-lib-transfer"))
    modCompileOnly(mcLibrary("jade-fabric"))
    modCompileOnly(mcLibrary("cca-entity"))
    modCompileOnly(mcLibrary("cca-base"))
    modCompileOnly(mcLibrary("trinkets"))
    modCompileOnly(mcLibrary("ohmega-fabric"))
    modCompileOnly(mcLibrary("forge-config-api-port-fabric"))
    if (!isObfuscatedMinecraft) {
        modCompileOnly(mcLibrary("satchels"))
    }

    modRuntimeOnly(mcLibrary("cloth-fabric"))
    modRuntimeOnly(mcLibrary("yacl-fabric"))
    modRuntimeOnly(mcLibrary("modmenu"))
}

stonecutter {
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26")
        replace("ResourceLocation", "Identifier")
    }
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26")
        replace("net.minecraft.Util", "net.minecraft.util.Util")
    }
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26")
        replace("GuiGraphics", "GuiGraphicsExtractor")
    }
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26")
        replace("guiGraphics.drawString", "guiGraphics.text")
    }
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26.4")
        replace("net.minecraft.client.renderer.RenderPipelines", "net.minecraft.client.gui.GuiPipeline")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
    }
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26")
        replace("classTweaker  v1  named", "classTweaker  v1  official")
    }
}

loom {
    val resources = project.parent!!.file("src/main/resources")
    accessWidenerPath = stonecutter.process(resources.resolve("mru.classtweaker"), "build/loom/mru.classtweaker")
    fabricModJsonPath = resources.resolve("fabric.mod.json").copyTo(file("build/loom/fabric.mod.json"), overwrite = true)
}
