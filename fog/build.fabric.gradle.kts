plugins {
    id("imb11.fabric-mod")
}

stonecutter {
    replacements.string {
        direction = minecraftVersion >= "26.2"
        replace("gameRenderer.getMainCamera()", "gameRenderer.mainCamera()")
        replace(".gui.getChat()", ".gui.hud.getChat()")
        replace(".gui.getBossOverlay()", ".gui.hud.getBossOverlay()")
    }
}

val mruProject = project(":mru:${project.name}")
evaluationDependsOn(mruProject.path)

val polytoneLibraries = configurations.create("polytoneLibraries") {
    isCanBeConsumed = false
    isTransitive = false
}

dependencies {
    implementation(project(mruProject.path))
    implementation(mcLibrary("yacl-fabric"))
    implementation(mcLibrary("modmenu"))
    compileOnly(mcLibrary("iris-fabric"))
    if (minecraftVersion == "26.2") {
        compileOnly(mcLibrary("polytone-fabric"))
        add(polytoneLibraries.name, mcLibrary("polytone-fabric"))
        compileOnly(files(provider {
            polytoneLibraries.files.flatMap { zipTree(it).matching { include("META-INF/jars/*.jar", "META-INF/jarjar/*.jar") }.files }
        }))
    }
}

loom {
    mods {
        register("mru") {
            sourceSet(mruProject.extensions.getByType<SourceSetContainer>().getByName("main"))
        }
    }
}

val sodiumImprovedFogMixin = stonecutter.eval(stonecutter.current.version, ">=26.4")
tasks.processResources {
    inputs.property("sodiumImprovedFogMixin", sodiumImprovedFogMixin)
    filesMatching("fog.mixins.json") {
        filter { line -> if (!sodiumImprovedFogMixin && line.trim() == "\"client.compat.SodiumShaderChunkRendererMixin\",") "" else line }
    }
}
