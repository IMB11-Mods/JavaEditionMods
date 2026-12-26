//? if <26 {
/*package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

final class GlOutline implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger("MRU");
    private static final Identifier EFFECT = Identifier.withDefaultNamespace("shaders/post/entity_outline.json");

    private final RenderTarget target;
    private @Nullable PostChain chain;
    private @Nullable RenderTarget shape;
    private @Nullable RenderTarget vanillaShape;

    GlOutline(RenderTarget target) {
        this.target = target;
    }

    @Nullable RenderTarget begin() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.levelRenderer.entityTarget() != vanillaShape) {
            load(minecraft);
        }
        if (shape == null) {
            return null;
        }
        if (shape.width != target.width || shape.height != target.height) {
            chain.resize(target.width, target.height);
        }
        shape.clear(Minecraft.ON_OSX);
        return shape;
    }

    void finish() {
        chain.process(Minecraft.getInstance().getTimer().getGameTimeDeltaTicks());
        target.bindWrite(true);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        shape.blitToScreen(target.width, target.height, false);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private void load(Minecraft minecraft) {
        close();
        vanillaShape = minecraft.levelRenderer.entityTarget();
        try {
            chain = new PostChain(minecraft.getTextureManager(), minecraft.getResourceManager(), target, EFFECT);
            chain.resize(target.width, target.height);
            shape = chain.getTempTarget("final");
        } catch (IOException exception) {
            LOGGER.warn("Failed to load {}", EFFECT, exception);
        }
    }

    @Override
    public void close() {
        if (chain != null) {
            chain.close();
        }
        chain = null;
        shape = null;
    }
}
*///?}
