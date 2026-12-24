package dev.imb11.mixins;

//? if >=26.4 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.imb11.client.renderer.projection.ProjectionLevelRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector4f;
//?}
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SkyRenderer.class)
abstract class SkyRendererMixin {
    //? if >=26.4 {
    @WrapMethod(method = "render")
    private void glass$projectionSkyProjection(SkyRenderState state, RenderPass renderPass, Vector4f fogColor, Operation<Void> original) {
        var skyProjection = ProjectionLevelRenderer.renderingSkyProjection();
        if (skyProjection == null) {
            original.call(state, renderPass, fogColor);
            return;
        }
        var projection = RenderSystem.getProjectionMatrixBuffer();
        var projectionType = RenderSystem.getProjectionType();
        RenderSystem.setProjectionMatrix(skyProjection, ProjectionType.PERSPECTIVE);
        renderPass.setUniform("Projection", skyProjection);
        try {
            original.call(state, renderPass, fogColor);
        } finally {
            RenderSystem.setProjectionMatrix(projection, projectionType);
            renderPass.setUniform("Projection", projection);
        }
    }
    //?}
}
