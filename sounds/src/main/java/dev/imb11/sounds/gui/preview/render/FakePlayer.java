package dev.imb11.sounds.gui.preview.render;

import com.mojang.math.Axis;
import dev.imb11.mru.animation.Animation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

//? if >=26 {
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
//?} else {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}

public class FakePlayer {
    private final Supplier<PlayerSkin> skin = lookupSkin();
    private boolean slim;
    private ModelPart model;
    private ModelPart boots;
    private ItemStack held = ItemStack.EMPTY;
    private int pull = -1;
    private Animation animation;
    private float time;

    private static Supplier<PlayerSkin> lookupSkin() {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26 {
        return minecraft.getSkinManager().createLookup(minecraft.getGameProfile(), false);
        //?} else {
        /*return minecraft.getSkinManager().lookupInsecure(minecraft.getGameProfile());
        *///?}
    }

    public FakePlayer play(Animation animation, float time) {
        return play(animation, time, ItemStack.EMPTY);
    }

    public FakePlayer play(Animation animation, float time, ItemStack stack) {
        //~ if >=26 'PlayerSkin.Model.SLIM' -> 'PlayerModelType.SLIM'
        boolean slimSkin = skin.get().model() == PlayerModelType.SLIM;
        if (model == null || slim != slimSkin) {
            slim = slimSkin;
            model = Minecraft.getInstance().getEntityModels().bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER);
        }
        //? if <26 {
        /*part("ear").visible = false;
        part("cloak").visible = false;
        *///?}
        List.of("head", "body", "right_arm", "left_arm", "right_leg", "left_leg").forEach(part -> model.getChild(part).resetPose());
        held = stack;
        pull = -1;
        this.animation = animation;
        this.time = time;
        part("head").yRot = (animation.head(time) - animation.body(time)) * Mth.DEG_TO_RAD;
        part("head").xRot = animation.pitch(time) * Mth.DEG_TO_RAD;
        float stride = Math.min(animation.stride(time), 1);
        float limbSwing = Mth.cos(animation.limb(time) * 0.6662f) * stride;
        float oppositeSwing = Mth.cos(animation.limb(time) * 0.6662f + Mth.PI) * stride;
        part("right_arm").xRot = oppositeSwing;
        part("left_arm").xRot = limbSwing;
        part("right_leg").xRot = limbSwing * 1.4f;
        part("left_leg").xRot = oppositeSwing * 1.4f;
        if (!held.isEmpty()) {
            part("right_arm").xRot = part("right_arm").xRot * 0.5f - Mth.PI / 10;
        }
        swing(animation.swing(time));
        float sway = Mth.cos(idle(time, animation.length(), 0.09f)) * 0.05f + 0.05f;
        float bob = Mth.sin(idle(time, animation.length(), 0.067f)) * 0.05f;
        part("right_arm").zRot += sway;
        part("left_arm").zRot -= sway;
        part("right_arm").xRot += bob;
        part("left_arm").xRot -= bob;
        return this;
    }

    private static float idle(float time, float length, float speed) {
        return time / length * Mth.TWO_PI * Math.max(Math.round(speed * length / Mth.TWO_PI), 1);
    }

    private ModelPart part(String name) {
        return model.getChild(name);
    }

    private void swing(float progress) {
        if (progress <= 0 || progress >= 1) {
            return;
        }
        ModelPart rightArm = part("right_arm");
        ModelPart leftArm = part("left_arm");
        float twist = Mth.sin(Mth.sqrt(progress) * Mth.TWO_PI) * 0.2f;
        part("body").yRot = twist;
        rightArm.z = Mth.sin(twist) * 5;
        rightArm.x = -Mth.cos(twist) * 5;
        leftArm.z = -Mth.sin(twist) * 5;
        leftArm.x = Mth.cos(twist) * 5;
        rightArm.yRot += twist * 3;
        leftArm.yRot += twist;
        leftArm.xRot += twist;
        float remaining = 1 - progress;
        float strike = Mth.sin((1 - remaining * remaining * remaining * remaining) * Mth.PI);
        rightArm.xRot -= strike * 1.2f + Mth.sin(progress * Mth.PI) * -(part("head").xRot - 0.7f) * 0.75f;
        rightArm.zRot += Mth.sin(progress * Mth.PI) * -0.4f;
    }

    public FakePlayer aim(int pull) {
        this.pull = pull;
        ModelPart head = part("head");
        part("right_arm").yRot = -0.1f + head.yRot;
        part("left_arm").yRot = 0.5f + head.yRot;
        part("right_arm").xRot = -Mth.HALF_PI + head.xRot;
        part("left_arm").xRot = -Mth.HALF_PI + head.xRot;
        return this;
    }

    public void draw(FakeLevelRenderer level) {
        //? if <26 {
        /*part("hat").copyFrom(part("head"));
        part("jacket").copyFrom(part("body"));
        part("right_sleeve").copyFrom(part("right_arm"));
        part("left_sleeve").copyFrom(part("left_arm"));
        part("right_pants").copyFrom(part("right_leg"));
        part("left_pants").copyFrom(part("left_leg"));
        *///?}
        enter(level);
        //~ if >=26 '.texture()' -> '.body().texturePath()'
        level.model(model, skin.get().body().texturePath());
        if (!held.isEmpty()) {
            float slimOffset = slim ? 0.5f : 0;
            part("right_arm").x += slimOffset;
            part("right_arm").translateAndRotate(level.pose);
            part("right_arm").x -= slimOffset;
            level.turn(Axis.XP, -90);
            level.turn(Axis.YP, 180);
            level.pose.translate(1 / 16f, 0.125f, -0.625f);
            if (pull < 0) {
                level.item(held, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
            } else {
                level.pulledBow(pull);
            }
        }
        level.pose.popPose();
    }

    public void drawBoots(FakeLevelRenderer level) {
        if (boots == null) {
            //~ if >=26 'PLAYER_OUTER_ARMOR' -> 'PLAYER_ARMOR.feet()'
            boots = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_ARMOR.feet());
            //? if <26
            /*boots.getAllParts().forEach(part -> part.skipDraw = true);*/
        }
        for (String leg : List.of("right_leg", "left_leg")) {
            boots.getChild(leg).loadPose(part(leg).storePose());
            boots.getChild(leg).skipDraw = false;
        }
        enter(level);
        //? if >=26 {
        level.model(boots, "equipment/humanoid/diamond");
        //?} else {
        /*level.model(boots, Identifier.withDefaultNamespace("textures/models/armor/diamond_layer_1.png"));
        *///?}
        level.pose.popPose();
    }

    private void enter(FakeLevelRenderer level) {
        level.pose.pushPose();
        level.moveToEntity(animation, time, 0.9375f);
    }
}
