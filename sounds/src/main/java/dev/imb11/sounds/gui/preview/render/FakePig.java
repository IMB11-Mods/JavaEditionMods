package dev.imb11.sounds.gui.preview.render;

import dev.imb11.mru.animation.Animation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;

//? if >=26 {
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import net.minecraft.client.model.PigModel;
*///?}

public class FakePig {
    private final ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PIG);
    private final PigModel model = new PigModel(root);

    public void draw(FakeLevelRenderer level, Animation animation, float time) {
        float headYaw = animation.head(time) - animation.body(time);
        //? if >=26 {
        LivingEntityRenderState state = new LivingEntityRenderState();
        state.walkAnimationPos = animation.limb(time);
        state.walkAnimationSpeed = animation.stride(time);
        state.yRot = headYaw;
        state.xRot = animation.pitch(time);
        model.setupAnim(state);
        //?} else {
        /*model.setupAnim(null, animation.limb(time), animation.stride(time), 0, headYaw, animation.pitch(time));
        *///?}
        level.pose.pushPose();
        level.moveToEntity(animation, time, 1);
        //~ if >=26 '"pig/pig"' -> '"pig/pig_temperate"'
        level.model(root, "pig/pig_temperate");
        level.pose.popPose();
    }
}
