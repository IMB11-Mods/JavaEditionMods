package dev.imb11.sounds.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.imb11.mru.worldconfigs.Actor;
import dev.imb11.mru.worldconfigs.ActorLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
//? if >=26 {
import net.minecraft.client.model.monster.dragon.EnderDragonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
*///?}
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

//? if <26 {
/*import java.util.HashMap;
import java.util.List;
import java.util.Map;
*///?}

public class SleepingDragon implements Actor {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
    private static final Identifier EYES = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon_eyes.png");
    private static final BlockPos PODIUM = new BlockPos(-100, ActorLevel.GROUND, -45);
    private static final Vec3 PERCH = Vec3.atBottomCenterOf(PODIUM);
    private static final AABB BOUNDS = new AABB(-3.7, -.2, -3.7, 3.7, 2, 4.3);
    private static final float FLIGHT_SCALE = .15F;
    private static final float FLIGHT_HEIGHT = 10;
    private static final float AWAKE_TICKS = 36;
    private static final float SLEEP_YAW = 180;
    private static final float PLAYER_YAW = 119.2F;
    private static final float EYES_OPEN = 1.5F;
    private static final int SETTLE_TICKS = 24;
    private static final float[] NECK = {-17.2F, -8, 7.4F, 14.9F, 10.3F};
    private static final float[] TAIL = {20, 28.6F, 22.9F, 6.9F, 0, 0, 0, 0, 0, 0, 0, 0};

    private final EnderDragon dragon = new EnderDragon(null, ActorLevel.create()) {
        @Override
        protected PathNavigation createNavigation(Level level) {
            return super.createNavigation(null);
        }
    };
    //? if >=26 {
    private final EnderDragonModel model = new CurledModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.ENDER_DRAGON));
    //?} else {
    /*private final ModelPart model = assemble(Minecraft.getInstance().getEntityModels());
    *///?}
    private float ticks;
    private float awake;
    private float oAwake;
    private float roused;
    private int still;

    public SleepingDragon() {
        dragon.setFightOrigin(PODIUM);
        dragon.setInvisible(true);
        dragon.setYRot(SLEEP_YAW);
        dragon.setYHeadRot(SLEEP_YAW);
        dragon.setPos(PERCH);
        dragon.setOldPosAndRot();
    }

    @Override
    public AABB bounds() {
        return BOUNDS;
    }

    @Override
    //? if >=26 {
    public void draw(Frame frame, PoseStack poses, SubmitNodeCollector out) {
    //?} else {
    /*public void draw(Frame frame, PoseStack poses, MultiBufferSource out) {
    *///?}
        ticks += frame.deltaSeconds() * 20;
        for (; ticks >= 1; ticks--) tick(frame.hovered(), frame.opened());
        roused = Mth.lerp(ticks, oAwake, awake);

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        Vec3 pos = dragon.getPosition(ticks).subtract(PERCH);
        poses.pushPose();
        poses.translate(pos.x * FLIGHT_SCALE, FLIGHT_HEIGHT * pos.y / (Math.abs(pos.y) + 3), pos.z * FLIGHT_SCALE);
        if (roused < AWAKE_TICKS) {
            poses.mulPose(new Matrix4f().rotationY(-dragon.getYRot() * Mth.DEG_TO_RAD).translate(0, 1.501F, 1).scale(-1, -1, 1));
        }
        //? if >=26 {
        EnderDragonRenderState state = (EnderDragonRenderState) dispatcher.extractEntity(dragon, ticks);
        state.lightCoords = frame.packedLight();
        state.outlineColor = frame.outlineColor();
        if (roused < AWAKE_TICKS) {
            state.ageInTicks = frame.seconds() * 20;
            //? if >=26.4 {
            out.submitModel(model, state, poses, TEXTURE, frame.packedLight(), OverlayTexture.NO_OVERLAY, frame.outlineColor());
            if (roused > EYES_OPEN) out.submitModel(model, state, poses, RenderTypes.eyes(EYES), frame.packedLight(), OverlayTexture.NO_OVERLAY, frame.outlineColor());
            //?} else {
            /*out.submitModel(model, state, poses, TEXTURE, frame.packedLight(), OverlayTexture.NO_OVERLAY, frame.outlineColor(), null);
            if (roused > EYES_OPEN) out.submitModel(model, state, poses, RenderTypes.eyes(EYES), frame.packedLight(), OverlayTexture.NO_OVERLAY, frame.outlineColor(), null);
            *///?}
        } else {
            EnderDragonPhase<?> phase = dragon.getPhaseManager().getCurrentPhase().getPhase();
            state.isLandingOrTakingOff = phase == EnderDragonPhase.LANDING || phase == EnderDragonPhase.TAKEOFF;
            dispatcher.submit(state, new CameraRenderState(), 0, 0, 0, poses, out);
        }
        //?} else {
        /*if (roused < AWAKE_TICKS) {
            sit(Mth.lerp(ticks, dragon.oFlapTime, dragon.flapTime) * Mth.TWO_PI);
            curl(model, model, frame.seconds() * 20);
            model.render(poses, out.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), frame.packedLight(), OverlayTexture.NO_OVERLAY);
            if (roused > EYES_OPEN) model.render(poses, out.getBuffer(RenderType.eyes(EYES)), frame.packedLight(), OverlayTexture.NO_OVERLAY);
        } else {
            dispatcher.render(dragon, 0, 0, 0, 0, ticks, poses, out, frame.packedLight());
        }
        *///?}
        poses.popPose();
    }

    private void tick(boolean hovered, boolean opened) {
        oAwake = awake;
        dragon.setOldPosAndRot();
        boolean sleep = !hovered && !opened;
        if (sleep && awake == 0) return;

        EnderDragonPhaseManager phases = dragon.getPhaseManager();
        EnderDragonPhase<?> phase = phases.getCurrentPhase().getPhase();
        if (phase == EnderDragonPhase.HOVERING) {
            dragon.setPos(dragon.position().lerp(PERCH, .25));
            dragon.setDeltaMovement(Vec3.ZERO);
            phases.getCurrentPhase().begin();
            if (awake == AWAKE_TICKS && !hovered) {
                float turn = Mth.degreesDifference(dragon.getYRot(), sleep ? SLEEP_YAW : PLAYER_YAW);
                still = Math.abs(turn) < 1 ? still + 1 : 0;
                dragon.yRotA = dragon.yRotA * .8F + turn * .01F;
                dragon.setYRot(dragon.getYRot() + dragon.yRotA);
            }
            awake = sleep && (awake < AWAKE_TICKS || still > SETTLE_TICKS) ? Math.max(awake - .8F, 0) : Math.min(awake + 1, AWAKE_TICKS);
            if (hovered && awake == AWAKE_TICKS) phases.setPhase(EnderDragonPhase.TAKEOFF);
        } else if (phase == EnderDragonPhase.SITTING_SCANNING) {
            phases.setPhase(EnderDragonPhase.HOVERING);
            dragon.yRotA = 0;
            still = 0;
        } else if (!hovered) {
            phases.setPhase(EnderDragonPhase.LANDING);
        } else if (phase != EnderDragonPhase.TAKEOFF) {
            phases.setPhase(EnderDragonPhase.HOLDING_PATTERN);
        }
        dragon.aiStep();
    }

    private float rest(float from, float to) {
        return (float) (1 - Mth.smoothstep(Math.clamp((roused - from) / (to - from), 0, 1)));
    }

    private void curl(ModelPart root, ModelPart limbs, float age) {
        float breath = (1 - Mth.cos(age * .05F)) / 2;
        float flick = Mth.sin(age * .035F) * 3.4F;
        float low = rest(12.5F, 17);
        ModelPart head = root.getChild("head");

        root.y = Mth.lerp(low, root.y, -.7F - breath * .7F);
        blend(root, low, 0, 0, 0);
        blend(root.getChild("body"), low, 0, 0, 0);
        blend(head.getChild("jaw"), rest(4, 14), 0, 0, 0);
        for (int i = 0; i < 5; i++) {
            ModelPart neck = root.getChild("neck" + i);
            neck.xRot -= low * (i + 2.4F) * .1309F;
            blend(neck, rest(10 - 2 * i, 18 - 2 * i), NECK[i] - breath * 1.1F, -14 - 26 * i, 0);
            link(neck, root.getChild(i < 4 ? "neck" + (i + 1) : "head"));
        }
        head.xRot -= low * 6 * .1309F;
        blend(head, rest(4, 12), 2.3F - breath * 1.7F, -136, 0);
        for (int i = 0; i < 12; i++) {
            ModelPart tail = root.getChild("tail" + i);
            blend(tail, rest(12 + .8F * i, 26 + .8F * i), TAIL[i], 180 + Math.min(i, 7) * 25 + Math.max(i - 7, 0) * (5 + flick), 0);
            if (i < 11) link(tail, root.getChild("tail" + (i + 1)));
        }
        for (int side = -1; side <= 1; side += 2) {
            String name = side < 0 ? "right" : "left";
            ModelPart wing = limbs.getChild(name + "_wing");
            ModelPart arm = limbs.getChild(name + "_front_leg");
            ModelPart forearm = arm.getChild(name + "_front_leg_tip");
            ModelPart leg = limbs.getChild(name + "_hind_leg");
            ModelPart shin = leg.getChild(name + "_hind_leg_tip");
            blend(wing, rest(16, 28), breath * 3 - 124, -84 * side, 0);
            blend(wing.getChild(name + "_wing_tip"), rest(18, 32), 0, -24 * side, 174 * side);
            blend(arm, rest(7, 19.5F), 80, 0, 0);
            blend(forearm, rest(14.5F, 18.5F), -170, 0, 0);
            blend(forearm.getChild(name + "_front_foot"), rest(8, 25.5F), 90, 0, 0);
            blend(leg, rest(12, 21), -82, 0, 0);
            blend(shin, rest(14.5F, 25), 156, 0, 0);
            blend(shin.getChild(name + "_hind_foot"), rest(21, 26.5F), -74, 0, 0);
        }
    }

    private static void blend(ModelPart part, float rest, float x, float y, float z) {
        part.setRotation(
            Mth.lerp(rest, part.xRot, x * Mth.DEG_TO_RAD),
            Mth.lerp(rest, part.yRot, y * Mth.DEG_TO_RAD),
            Mth.lerp(rest, part.zRot, z * Mth.DEG_TO_RAD)
        );
    }

    private static void link(ModelPart part, ModelPart next) {
        next.setPos(
            part.x - Mth.sin(part.yRot) * Mth.cos(part.xRot) * 10,
            part.y + Mth.sin(part.xRot) * 10,
            part.z - Mth.cos(part.yRot) * Mth.cos(part.xRot) * 10
        );
    }

    //? if >=26 {
    private class CurledModel extends EnderDragonModel {
        private CurledModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(EnderDragonRenderState state) {
            super.setupAnim(state);
            curl(root(), root().getChild("body"), state.ageInTicks);
        }
    }
    //?} else {
    /*private static ModelPart assemble(EntityModelSet models) {
        ModelPart dragon = models.bakeLayer(ModelLayers.ENDER_DRAGON);
        Map<String, ModelPart> parts = new HashMap<>();
        for (String name : List.of("head", "body", "left_wing", "left_front_leg", "left_hind_leg", "right_wing", "right_front_leg", "right_hind_leg")) {
            parts.put(name, dragon.getChild(name));
        }
        for (int i = 0; i < 5; i++) parts.put("neck" + i, models.bakeLayer(ModelLayers.ENDER_DRAGON).getChild("neck"));
        for (int i = 0; i < 12; i++) parts.put("tail" + i, models.bakeLayer(ModelLayers.ENDER_DRAGON).getChild("neck"));
        return new ModelPart(List.of(), parts);
    }

    private void sit(float flap) {
        float bounce = Mth.sin(flap - 1) + 1;
        bounce = (bounce * bounce + bounce * 2) * .05F;
        model.setPos(0, (bounce - 2) * 16, -48);
        model.setRotation(bounce * 2 * Mth.DEG_TO_RAD, 0, 0);
        model.getChild("neck0").setPos(0, 20, -12);
        model.getChild("tail0").setPos(0, 10, 60);
        for (int i = 0; i < 5; i++) {
            model.getChild("neck" + i).setRotation(Mth.cos(i * .45F + flap) * .15F + i * 7.5F * Mth.DEG_TO_RAD, 0, 0);
        }
        ModelPart head = model.getChild("head");
        head.setRotation(45 * Mth.DEG_TO_RAD, 0, 0);
        head.getChild("jaw").xRot = (Mth.sin(flap) + 1) * .2F;
        float sway = 0;
        for (int i = 0; i < 12; i++) {
            sway += Mth.sin(i * .45F + flap) * .05F;
            model.getChild("tail" + i).setRotation(sway, Mth.PI, 0);
        }
        for (int side = -1; side <= 1; side += 2) {
            String name = side < 0 ? "right" : "left";
            ModelPart wing = model.getChild(name + "_wing");
            ModelPart arm = model.getChild(name + "_front_leg");
            ModelPart forearm = arm.getChild(name + "_front_leg_tip");
            ModelPart leg = model.getChild(name + "_hind_leg");
            ModelPart shin = leg.getChild(name + "_hind_leg_tip");
            wing.setRotation(.125F - Mth.cos(flap) * .2F, -.25F * side, -(Mth.sin(flap) + .125F) * .8F * side);
            wing.getChild(name + "_wing_tip").setRotation(0, 0, (Mth.sin(flap + 2) + .5F) * .75F * side);
            arm.xRot = 1.3F + bounce * .1F;
            forearm.xRot = -.5F - bounce * .1F;
            forearm.getChild(name + "_front_foot").xRot = .75F + bounce * .1F;
            leg.xRot = 1 + bounce * .1F;
            shin.xRot = .5F + bounce * .1F;
            shin.getChild(name + "_hind_foot").xRot = .75F + bounce * .1F;
        }
    }
    *///?}
}
