plugins {
    id("imb11.neoforge-mod")
}

val mruProject = project(":mru:${project.name}")
evaluationDependsOn(mruProject.path)

dependencies {
    implementation(project(mruProject.path))
    implementation(mcLibrary("yacl-neoforge"))
    compileOnly(mcLibrary("trashslot-neoforge"))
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

val legacyPlayerMixin = stonecutter.eval(stonecutter.current.version, "<26.3")
val legacyBlockAccessor = stonecutter.eval(stonecutter.current.version, "<26.4")
val legacyMinecraft = stonecutter.eval(stonecutter.current.version, "<26")
tasks.processResources {
    inputs.property("legacyPlayerMixin", legacyPlayerMixin)
    inputs.property("legacyBlockAccessor", legacyBlockAccessor)
    inputs.property("legacyMinecraft", legacyMinecraft)
    filesMatching("sounds.mixins.json") {
        filter { line ->
            when {
                !legacyPlayerMixin && line.trim() == "\"ui.PlayerEntityMixin\"," -> ""
                !legacyBlockAccessor && line.trim() == "\"accessors.BlockAccessor\"," -> ""
                legacyMinecraft && line.trim() == "\"ui.BundleMouseActionsMixin\"," -> ""
                legacyMinecraft && line.trim() == "\"preview.GuiEntityRendererMixin\"," -> ""
                legacyPlayerMixin && line.trim() == "\"ui.ItemDropKeySoundEffect\"," -> ""
                legacyBlockAccessor && line.trim() == "\"BlockStateSoundMixin\"," -> ""
                legacyBlockAccessor && line.trim() == "\"NeoForgeBlockStateSoundMixin\"," -> ""
                else -> line
            }
        }
    }
    if (legacyMinecraft) {
        filesMatching("assets/sounds/sounds.json") {
            filter { line -> line.replace("mob/pufferfish/", "entity/pufferfish/").replace("item/armor/equip_copper", "item/armor/equip_iron") }
        }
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
        replace("ResourceKey::location", "ResourceKey::identifier")
    }
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26")
        replace("GuiGraphics", "GuiGraphicsExtractor")
        replace("context.drawString(", "context.text(")
        replace("graphics.drawString(", "graphics.text(")
        replace("context.drawCenteredString(", "context.centeredText(")
        replace(".renderOutline(", ".outline(")
        replace("void render(", "void extractRenderState(")
        replace("super.render(", "super.extractRenderState(")
        replace("drawHoveredControl(", "extractHoveredControl(")
        replace("minecraft.setScreen(", "minecraft.gui.setScreen(")
        replace("client.getToasts()", "client.gui.toastManager()")
        replace("ClickType", "ContainerInput")
        replace("FabricDataOutput", "FabricPackOutput")
    }
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26.4")
        replace("net.minecraft.client.renderer.RenderPipelines", "net.minecraft.client.gui.GuiPipeline")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
    }
    replacements.regex {
        direction = stonecutter.eval(stonecutter.current.version, ">=26.4")
        val blockSoundSets = "BONE_BLOCK|CALCITE|DEEPSLATE|DEEPSLATE_BRICKS|DEEPSLATE_TILES|GLASS|GRASS|GRAVEL|MUD|NETHERITE_BLOCK|NETHER_BRICKS|POWDER_SNOW|STONE|TUFF|WOOD"
        for (sound in listOf("break", "step", "place", "hit", "fall")) {
            replace(
                """SoundEvents\.($blockSoundSets)_${sound.uppercase()}\b""", "SoundEvents.$1.${sound}Sound().orElseThrow().value()",
                """SoundEvents\.($blockSoundSets)\.${sound}Sound\(\)\.orElseThrow\(\)\.value\(\)""", "SoundEvents.$1_${sound.uppercase()}"
            )
        }
    }
}
