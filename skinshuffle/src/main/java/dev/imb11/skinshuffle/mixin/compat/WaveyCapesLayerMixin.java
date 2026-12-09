package dev.imb11.skinshuffle.mixin.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.imb11.skinshuffle.client.gui.renderer.PreviewRenderContext;
import dev.imb11.skinshuffle.mixin.accessor.EntityRenderDispatcherAccessor;
import dev.tr7zw.waveycapes.renderlayers.CustomCapeRenderLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = CustomCapeRenderLayer.class, remap = false)
public abstract class WaveyCapesLayerMixin extends RenderLayer<AvatarRenderState, PlayerModel> {
    @Unique
    private EntityModelSet skinshuffle$modelSet;
    @Unique
    private CapeLayer skinshuffle$capeLayer;

    private WaveyCapesLayerMixin(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void skinshuffle$previewVanillaCape(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, AvatarRenderState renderState, float yRot, float xRot, CallbackInfo ci) {
        if (renderState != PreviewRenderContext.state()) return;
        ci.cancel();

        Minecraft client = Minecraft.getInstance();
        EntityModelSet modelSet = client.getEntityModels();
        if (this.skinshuffle$capeLayer == null || this.skinshuffle$modelSet != modelSet) {
            this.skinshuffle$capeLayer = new CapeLayer(this::getParentModel, modelSet,
                    ((EntityRenderDispatcherAccessor) client.getEntityRenderDispatcher()).getEquipmentAssets());
            this.skinshuffle$modelSet = modelSet;
        }
        this.skinshuffle$capeLayer.submit(poseStack, submitNodeCollector, packedLight, renderState, yRot, xRot);
    }
}
