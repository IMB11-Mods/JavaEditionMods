package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
//? if >=26 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class SceneActors {
    record Hit(String zone, double distance) {}

    private static final Logger LOGGER = LoggerFactory.getLogger("MRU");

    private final Scene scene;
    private final SceneLevel level;
    private final Map<String, Actor> actors = new HashMap<>();
    //? if >=26 {
    private final Map<BlockState, BlockModelRenderState> specialModels = new HashMap<>();
    //?}
    private @Nullable String active;
    private @Nullable String opened;
    private long gameTime;
    private float partialTick;

    SceneActors(Scene scene, SceneLevel level, WorldConfig config) {
        this.scene = scene;
        this.level = level;
        config.actors.forEach((id, actor) -> attempt(id, () -> actors.put(id, actor.apply(level, spot(id).pos()))));
    }

    void state(@Nullable String active, @Nullable String opened) {
        this.active = active;
        this.opened = opened;
    }

    //? if >=26 {
    void draw(SceneView view, SubmitNodeCollector out) {
    //?} else {
    /*void draw(SceneView view, MultiBufferSource out, MultiBufferSource outlined) {
    *///?}
        partialTick = gameTime == level.getGameTime() ? Math.min(partialTick + view.delta() * 20, 1) : 0;
        gameTime = level.getGameTime();

        actors.entrySet().removeIf(entry -> {
            SceneDefinition.ActorSpot spot = spot(entry.getKey());
            int light = scene.volume().packedLight(BlockPos.containing(spot.pos()));
            int outline = spot.zone().equals(view.outlined()) ? SceneView.OUTLINE : 0;
            boolean open = spot.zone().equals(opened);
            Actor.Frame frame = new Actor.Frame(view.time(), view.delta(), !open && spot.zone().equals(active), open, light, outline);
            PoseStack poses = at(spot.pos(), spot.yaw());
            //? if >=26 {
            return !attempt(entry.getKey(), () -> entry.getValue().draw(frame, poses, out));
            //?} else {
            /*return !attempt(entry.getKey(), () -> entry.getValue().draw(frame, poses, outline == 0 ? out : outlined));
            *///?}
        });

        SceneDefinition.Area area = view.outlined() == null ? null : scene.definition().zones().get(view.outlined());
        for (BlockEntity entity : level.blockEntities()) {
            BlockPos pos = entity.getBlockPos();
            BlockState state = scene.volume().getBlockState(pos);
            int light = scene.volume().packedLight(pos);
            int outline = area != null && area.contains(pos, state) ? SceneView.OUTLINE : 0;
            PoseStack poses = at(Vec3.atLowerCornerOf(pos), 0);
            //? if >=26 {
            if (entity instanceof PistonMovingBlockEntity piston) {
                drawPiston(piston, outline, poses, out);
            } else {
                specialModels.computeIfAbsent(state, SceneActors::specialModel).submit(poses, out, light, OverlayTexture.NO_OVERLAY, outline);
            }
            //?} else {
            /*BlockEntityRenderer<BlockEntity> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity);
            if (renderer != null) {
                renderer.render(entity, partialTick, poses, outline == 0 ? out : outlined, light, OverlayTexture.NO_OVERLAY);
            }
            *///?}
        }
    }

    @Nullable Hit pick(Vec3 from, Vec3 to) {
        return actors.entrySet().stream()
            .flatMap(entry -> hit(entry.getValue().bounds(), spot(entry.getKey()), from, to).stream())
            .min(Comparator.comparingDouble(Hit::distance))
            .orElse(null);
    }

    private static Optional<Hit> hit(@Nullable AABB bounds, SceneDefinition.ActorSpot spot, Vec3 from, Vec3 to) {
        if (bounds == null) {
            return Optional.empty();
        }
        float yaw = spot.yaw() * Mth.DEG_TO_RAD;
        Vec3 start = from.subtract(spot.pos()).yRot(yaw);
        return bounds.clip(start, to.subtract(spot.pos()).yRot(yaw)).map(hit -> new Hit(spot.zone(), start.distanceTo(hit)));
    }

    private SceneDefinition.ActorSpot spot(String id) {
        return scene.definition().actors().get(id);
    }

    private PoseStack at(Vec3 pos, float yaw) {
        PoseStack poses = new PoseStack();
        poses.mulPose(new Matrix4f().translation(pos.subtract(scene.definition().camera().focus()).toVector3f()).rotateY(-yaw * Mth.DEG_TO_RAD));
        return poses;
    }

    private static boolean attempt(String id, Runnable action) {
        try {
            action.run();
            return true;
        } catch (RuntimeException | LinkageError e) {
            LOGGER.error("Config scene actor {} failed", id, e);
            return false;
        }
    }
    //? if >=26 {

    private static BlockModelRenderState specialModel(BlockState state) {
        BlockModelRenderState model = new BlockModelRenderState();
        Minecraft.getInstance().getModelManager().getBlockModelSet().get(state).update(model, state, BlockDisplayContext.create(), 42L);
        model.setupModel(new Matrix4f(), false);
        return model;
    }

    private void drawPiston(PistonMovingBlockEntity piston, int outline, PoseStack poses, SubmitNodeCollector out) {
        BlockState moved = piston.getMovedState();
        float progress = piston.getProgress(partialTick);
        if (moved.is(Blocks.PISTON_HEAD)) {
            moved = moved.setValue(PistonHeadBlock.SHORT, progress <= 0.5F);
        } else if (piston.isSourcePiston() && !piston.isExtending()) {
            out.submitMovingBlock(poses, movingBlock(moved.setValue(PistonBaseBlock.EXTENDED, true), piston.getBlockPos()), outline);
            moved = Blocks.PISTON_HEAD.defaultBlockState()
                .setValue(PistonHeadBlock.TYPE, moved.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT)
                .setValue(PistonHeadBlock.FACING, moved.getValue(PistonBaseBlock.FACING))
                .setValue(PistonHeadBlock.SHORT, progress >= 0.5F);
        }
        poses.translate(piston.getXOff(partialTick), piston.getYOff(partialTick), piston.getZOff(partialTick));
        BlockPos from = piston.getBlockPos().relative(piston.getMovementDirection().getOpposite());
        out.submitMovingBlock(poses, movingBlock(moved, from), outline);
    }

    private MovingBlockRenderState movingBlock(BlockState state, BlockPos pos) {
        MovingBlockRenderState moving = new MovingBlockRenderState() {
            @Override
            public int getBlockTint(BlockPos at, ColorResolver resolver) {
                return scene.volume().getBlockTint(at, resolver);
            }
        };
        moving.randomSeedPos = pos;
        moving.blockPos = pos;
        moving.blockState = state;
        moving.lightEngine = scene.volume().getLightEngine();
        return moving;
    }
    //?}
}
