//? if >=26 {
package dev.imb11.sounds.gui.preview.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

import java.util.function.Consumer;

public class FakeLevelRenderState extends EntityRenderState {
    private final FakeCamera camera;
    private final Consumer<FakeLevelRenderer> content;

    FakeLevelRenderState(FakeCamera camera, Consumer<FakeLevelRenderer> content) {
        this.camera = camera;
        this.content = content;
    }

    public void submit(PoseStack pose, SubmitNodeCollector collector) {
        pose.pushPose();
        content.accept(new FakeLevelRenderer(pose, collector, camera));
        pose.popPose();
    }
}
//?}
