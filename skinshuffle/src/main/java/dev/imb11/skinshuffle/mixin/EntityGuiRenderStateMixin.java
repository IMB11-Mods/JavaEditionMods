package dev.imb11.skinshuffle.mixin;

import dev.imb11.skinshuffle.client.gui.renderer.InstancedGuiEntityElementRenderer;
import dev.imb11.skinshuffle.client.gui.renderer.InstancedGuiEntityRenderState;
import dev.imb11.skinshuffle.client.skin.Skin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiEntityRenderState.class)
public class EntityGuiRenderStateMixin implements InstancedGuiEntityRenderState {
    @Unique
    private float alpha = 1.0F;

    @Unique
    private @Nullable Skin previewSkin;

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public float getAlpha() {
        return this.alpha;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public @Nullable Skin getPreviewSkin() {
        return this.previewSkin;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void setPreviewSkin(Skin skin) {
        this.previewSkin = skin;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public InstancedGuiEntityElementRenderer newRenderer() {
        return new InstancedGuiEntityElementRenderer(Minecraft.getInstance().getEntityRenderDispatcher());
    }
}
