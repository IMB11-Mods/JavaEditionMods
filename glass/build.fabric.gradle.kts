plugins {
    id("imb11.fabric-mod")
}

loom {
    accessWidenerPath = project.parent!!.file("src/main/resources/glass.accesswidener")
}

dependencies {
    compileOnly(mcLibrary("sodium-fabric"))
    compileOnly(mcLibrary("iris-fabric"))
    if (providers.gradleProperty("with_sodium").isPresent) {
        "localRuntime"(mcLibrary("sodium-fabric"))
    }
}

stonecutter {
    replacements.string {
        direction = stonecutter.eval(stonecutter.current.version, ">=26.4")
        replace("com.mojang.blaze3d.textures.", "com.mojang.renderpearl.api.textures.")
        replace("com.mojang.blaze3d.buffers.GpuBuffer", "com.mojang.renderpearl.api.buffers.GpuBuffer")
        replace("com/mojang/blaze3d/buffers/GpuBufferSlice", "com/mojang/renderpearl/api/buffers/GpuBufferSlice")
        replace("com.mojang.blaze3d.GpuFormat", "com.mojang.renderpearl.api.GpuFormat")
        replace("com.mojang.blaze3d.PrimitiveTopology", "com.mojang.renderpearl.api.pipeline.PrimitiveTopology")
        replace("com.mojang.blaze3d.IndexType", "com.mojang.renderpearl.api.pipeline.IndexType")
        replace("com.mojang.blaze3d.pipeline.BindGroupLayout", "com.mojang.renderpearl.api.pipeline.BindGroupLayout")
        replace("com.mojang.blaze3d.pipeline.BlendFunction", "com.mojang.renderpearl.api.pipeline.BlendFunction")
        replace("com.mojang.blaze3d.pipeline.ColorTargetState", "com.mojang.renderpearl.api.pipeline.ColorTargetState")
        replace("com.mojang.blaze3d.pipeline.DepthStencilState", "com.mojang.renderpearl.api.pipeline.DepthStencilState")
        replace("com.mojang.blaze3d.platform.CompareOp", "com.mojang.renderpearl.api.pipeline.CompareOp")
        replace("com.mojang.blaze3d.shaders.UniformType", "com.mojang.renderpearl.api.pipeline.UniformType")
        replace("com.mojang.blaze3d.systems.RenderPass", "com.mojang.renderpearl.api.commands.RenderPass")
        replace("com.mojang.blaze3d.opengl.GlStateManager", "com.mojang.renderpearl.backend.opengl.GlStateManager")
        replace("net.minecraft.client.renderer.RenderPipelines", "net.minecraft.client.gui.GuiPipeline")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
        replace("RenderPipelines.GUI_OPAQUE_TEXTURED_BACKGROUND", "GuiPipeline.OPAQUE_TEXTURED_BACKGROUND")
        replace("BindGroupLayouts.MATRICES_PROJECTION)", "BindGroupLayouts.DYNAMIC_TRANSFORMS).withBindGroupLayout(BindGroupLayouts.PROJECTION)")
        replace(").getTextureView()", ").textureView()")
        replace("mulPose(Axis.", "rotate(Axis.")
    }
}

val projectionSkyMixin = stonecutter.eval(stonecutter.current.version, ">=26.4")
tasks.processResources {
    inputs.property("projectionSkyMixin", projectionSkyMixin)
    filesMatching("glass.mixins.json") {
        filter { line -> if (!projectionSkyMixin && line.trim() == "\"SkyRendererMixin\",") "" else line }
    }
}
