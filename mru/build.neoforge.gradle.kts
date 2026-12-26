plugins {
    id("imb11.neoforge-mod")
}

val generatedInterfaces = stonecutter.tasks.generatedSourcesDir.file("main/resources/interfaces.json")
val interfaces = tasks.named("stonecutterGenerate").map { generatedInterfaces.get() }

neoForge {
    interfaceInjectionData {
        from(interfaces)
        publish(interfaces)
    }
}

dependencies {
    implementation(libs.jspecify)
    compileOnly(mcLibrary("cloth-neoforge"))
    compileOnly(mcLibrary("yacl-neoforge"))
    compileOnly(mcLibrary("accessories-neoforge"))
    compileOnly(variantOf(mcLibrary("curios-neoforge")) { classifier("api") })
    compileOnly(mcLibrary("ohmega-neoforge"))
    compileOnly(mcLibrary("travelers-backpack-neoforge"))
    compileOnly(mcLibrary("sophisticated-core-neoforge"))
    compileOnly(mcLibrary("sophisticated-backpacks-neoforge"))
    if (!isObfuscatedMinecraft) {
        compileOnly(mcLibrary("trinkets"))
        compileOnly(mcLibrary("satchels"))
    }
    compileOnly(mcLibrary("forgified-fabric-api"))

    runtimeOnly(mcLibrary("yacl-neoforge"))
}

val useIconFile = stonecutter.eval(stonecutter.current.version, ">=26.3")
tasks.processResources {
    inputs.property("useIconFile", useIconFile)
    filesMatching("META-INF/neoforge.mods.toml") {
        filter { line -> if (useIconFile) line.replace("logoFile=", "iconFile=") else line }
    }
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
}
