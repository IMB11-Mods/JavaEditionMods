package dev.imb11.sounds.gui.preview.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.imb11.mru.animation.Animation;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//? if >=26 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.data.AtlasIds;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.datafixers.util.Either;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SignBlock;
*///?}

public class FakeLevelRenderer {
    private static final int LIGHT = 0xF000F0;

    public final PoseStack pose;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final FakeCamera camera;
    public final FakeParticleEngine particles;
    public boolean hurt;
    //? if >=26 {
    private static final BlockDisplayContext BLOCK_CONTEXT = BlockDisplayContext.create();
    private final BlockModelResolver blocks = new BlockModelResolver(minecraft.getModelManager());
    private final SubmitNodeCollector output;

    FakeLevelRenderer(PoseStack pose, SubmitNodeCollector output, FakeCamera camera) {
    //?} else {
    /*private final MultiBufferSource.BufferSource output;

    FakeLevelRenderer(PoseStack pose, MultiBufferSource.BufferSource output, FakeCamera camera) {
    *///?}
        this.pose = pose;
        this.output = output;
        this.camera = camera;
        this.particles = new FakeParticleEngine(this, camera);
        turn(Axis.XP, 180 + camera.pitch());
        turn(Axis.YP, camera.yaw());
        pose.translate(-camera.x(), -camera.y(), -camera.z());
    }

    public void turn(Axis axis, float degrees) {
        //~ if >=26.4 'mulPose' -> 'rotate'
        pose.rotate(axis.rotationDegrees(degrees));
    }

    public void block(BlockState state, double x, double y, double z) {
        block(state, x, y, z, 1);
    }

    public void block(BlockState state, double x, double y, double z, float scale) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(scale, scale, scale);
        pose.translate(-0.5, 0, -0.5);
        //? if >=26 {
        BlockModelRenderState model = new BlockModelRenderState();
        blocks.update(model, state, BLOCK_CONTEXT);
        model.submit(pose, output, LIGHT, OverlayTexture.NO_OVERLAY, 0);
        //?} else {
        /*if (state.getBlock() instanceof EntityBlock block && (block instanceof SignBlock || block instanceof AbstractBannerBlock || block instanceof AbstractSkullBlock)) {
            minecraft.getBlockEntityRenderDispatcher().renderItem(block.newBlockEntity(BlockPos.ZERO, state), pose, output, LIGHT, OverlayTexture.NO_OVERLAY);
        } else {
            minecraft.getBlockRenderer().renderSingleBlock(state, pose, output, LIGHT, OverlayTexture.NO_OVERLAY);
        }
        *///?}
        pose.popPose();
    }

    public void row(Block block, int fromX, int toX) {
        BlockState state = block.defaultBlockState();
        double thickness = state.hasProperty(BlockStateProperties.SLAB_TYPE) ? 0.5 : 1;
        for (int x = fromX; x <= toX; x++) {
            block(state, x, -thickness, 0);
        }
    }

    public void cracks(BlockState state, double x, double y, double z, int progress) {
        pose.pushPose();
        pose.translate(x - 0.5, y, z - 0.5);
        //? if >=26 {
        List<BlockStateModelPart> parts = new ArrayList<>();
        minecraft.getModelManager().getBlockStateModelSet().get(state).collectParts(RandomSource.create(42), parts);
        if (state.getBlock() instanceof EntityBlock && parts.stream().allMatch(FakeLevelRenderer::isEmpty)) {
            crackedShape(state, RenderTypes.crumbling(crackTexture(progress)));
        } else {
            output.submitBreakingBlockModel(pose, parts, progress/*? if >=26.4 {*/, false/*?}*/);
        }
        //?} else {
        /*output.endBatch();
        if (state.getRenderShape() != RenderShape.MODEL) {
            crackedShape(state, RenderType.crumbling(crackTexture(progress)));
        } else {
            VertexConsumer decal = new SheetedDecalTextureGenerator(output.getBuffer(ModelBakery.DESTROY_TYPES.get(progress)), pose.last(), 1);
            minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), decal, state, minecraft.getBlockRenderer().getBlockModel(state), 1, 1, 1, LIGHT, OverlayTexture.NO_OVERLAY);
        }
        output.endBatch();
        *///?}
        pose.popPose();
    }

    //? if >=26 {
    private static boolean isEmpty(BlockStateModelPart part) {
        return part.getQuads(null).isEmpty() && Arrays.stream(Direction.values()).allMatch(side -> part.getQuads(side).isEmpty());
    }
    //?}

    private static Identifier crackTexture(int progress) {
        return Identifier.withDefaultNamespace("textures/block/destroy_stage_" + progress + ".png");
    }

    private void crackedShape(BlockState state, RenderType type) {
        state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> geometry(type, (at, buffer) -> {
            float x0 = (float) minX, y0 = (float) minY, z0 = (float) minZ, x1 = (float) maxX, y1 = (float) maxY, z1 = (float) maxZ;
            crackedFace(at, buffer, Direction.Axis.Y, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
            crackedFace(at, buffer, Direction.Axis.Y, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
            crackedFace(at, buffer, Direction.Axis.Z, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0);
            crackedFace(at, buffer, Direction.Axis.Z, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1);
            crackedFace(at, buffer, Direction.Axis.X, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1);
            crackedFace(at, buffer, Direction.Axis.X, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0);
        }));
    }

    private static void crackedFace(PoseStack.Pose at, VertexConsumer buffer, Direction.Axis axis, float... corners) {
        for (int i = 0; i < corners.length; i += 3) {
            float x = corners[i];
            float y = corners[i + 1];
            float z = corners[i + 2];
            vertex(at, buffer, x, y, z, -1, axis == Direction.Axis.X ? z : x, axis == Direction.Axis.Y ? z : 1 - y);
        }
    }

    static void vertex(PoseStack.Pose at, VertexConsumer buffer, float x, float y, float z, int color, float u, float v) {
        buffer.addVertex(at, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LIGHT).setNormal(at, 0, 1, 0);
    }

    private static void quad(PoseStack.Pose at, VertexConsumer buffer, int color, float u0, float v0, float u1, float v1, float... corners) {
        for (int i = 0; i < 4; i++) {
            vertex(at, buffer, corners[i * 3], corners[i * 3 + 1], corners[i * 3 + 2], color, i == 1 || i == 2 ? u1 : u0, i < 2 ? v0 : v1);
        }
    }

    public void item(ItemStack stack, ItemDisplayContext context) {
        //? if >=26 {
        ItemStackRenderState item = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(item, stack, context, null, null, 0);
        item.submit(pose, output, LIGHT, OverlayTexture.NO_OVERLAY, 0);
        //?} else {
        /*minecraft.getItemRenderer().renderStatic(stack, context, LIGHT, OverlayTexture.NO_OVERLAY, pose, output, null, 0);
        *///?}
    }

    public void pulledBow(int pull) {
        //? if >=26 {
        item(PreviewUtils.stack(Items.BOW, SoundsClient.id("bow_pulling_" + pull)), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        //?} else {
        /*BakedModel model = PULLED_BOWS.computeIfAbsent(minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(Identifier.withDefaultNamespace("item/bow_pulling_" + pull)), FakeLevelRenderer::bakePulledBow);
        minecraft.getItemRenderer().render(PreviewUtils.stack(Items.BOW), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pose, output, LIGHT, OverlayTexture.NO_OVERLAY, model);
        *///?}
    }

    //? if <26 {
    /*private static final Map<TextureAtlasSprite, BakedModel> PULLED_BOWS = new WeakHashMap<>();

    private static BakedModel bakePulledBow(TextureAtlasSprite sprite) {
        BakedModel bow = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(Items.BOW);
        Material material = new Material(TextureAtlas.LOCATION_BLOCKS, sprite.contents().name());
        BlockModel flat = new BlockModel(null, List.of(), Map.of("layer0", Either.left(material)), false, BlockModel.GuiLight.FRONT, bow.getTransforms(), List.of());
        return new ItemModelGenerator().generateBlockModel(ignored -> sprite, flat).bake(null, flat, ignored -> sprite, BlockModelRotation.X0_Y0, false);
    }
    *///?}

    public void drop(ItemStack stack, double x, double y, double z, float age) {
        pose.pushPose();
        pose.translate(x, y + Math.sin(age / 10) * 0.1 + 0.1, z);
        turn(Axis.YP, age * 2.865f);
        item(stack, ItemDisplayContext.GROUND);
        pose.popPose();
    }

    public void drop(ItemStack stack, Animation flight, float age) {
        drop(stack, flight.x(age), flight.y(age), flight.z(age), age);
    }

    public void thrown(ItemStack stack, Animation flight, float age) {
        pose.pushPose();
        pose.translate(flight.x(age), flight.y(age), flight.z(age));
        turn(Axis.YP, -camera.yaw());
        turn(Axis.XP, -camera.pitch());
        item(stack, ItemDisplayContext.GROUND);
        pose.popPose();
    }

    public void moveToEntity(Animation animation, float time, float scale) {
        pose.translate(animation.x(time), animation.y(time), animation.z(time));
        turn(Axis.YP, 180 - animation.body(time));
        pose.scale(-scale, -scale, scale);
        pose.translate(0, -1.501f, 0);
    }

    public void model(ModelPart model, String texture) {
        model(model, Identifier.withDefaultNamespace("textures/entity/" + texture + ".png"));
    }

    public void model(ModelPart model, Identifier texture) {
        //? if >=26 {
        output.submitModelPart(model, pose, RenderTypes.entityTranslucent(texture), LIGHT, OverlayTexture.pack(0f, hurt), null);
        //?} else {
        /*model.render(pose, output.getBuffer(RenderType.entityTranslucent(texture)), LIGHT, OverlayTexture.pack(0f, hurt));
        *///?}
    }

    public void water(int x, int z, float surface, boolean front, boolean end) {
        TextureAtlasSprite sprite = blockSprite("water_still");
        //? if <26
        /*output.endBatch();*/
        geometry(translucentBlocks(), (at, buffer) -> {
            float left = x - 0.5f;
            float right = x + 0.5f;
            float near = z + 0.5f;
            float far = z - 0.5f;
            quad(at, buffer, 0xD03F76E4, sprite.getU0(), sprite.getV1(), sprite.getU1(), sprite.getV0(), left, surface, near, right, surface, near, right, surface, far, left, surface, far);
            if (front) {
                quad(at, buffer, 0xD03F76E4, sprite.getU0(), sprite.getV1(), sprite.getU1(), sprite.getV0(), left, -1, near, right, -1, near, right, surface, near, left, surface, near);
            }
            if (end) {
                quad(at, buffer, 0xD03F76E4, sprite.getU0(), sprite.getV1(), sprite.getU1(), sprite.getV0(), right, -1, near, right, -1, far, right, surface, far, right, surface, near);
            }
        });
    }

    public void blockOutline(BlockState state, double x, double y, double z) {
        VoxelShape shape = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(1.004f, 1.004f, 1.004f);
        pose.translate(-0.5, -0.002, -0.5);
        //? if >=26 {
        output.submitShapeOutline(pose, shape, RenderTypes.lines(), 0xFF000000, minecraft.gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth, false);
        //?} else {
        /*pose.last().pose().translateLocal(0, 0, 0.1f);
        RenderSystem.getModelViewStack().pushMatrix().scaleLocal(256 / 255f);
        RenderSystem.applyModelViewMatrix();
        LevelRenderer.renderVoxelShape(pose, output.getBuffer(RenderType.lines()), shape, 0, 0, 0, 0, 0, 0, 1, true);
        output.endBatch(RenderType.lines());
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
        *///?}
        pose.popPose();
    }

    public void arrow(String texture, Animation flight, float time, float hit) {
        float at = Math.min(time, hit);
        float before = Math.max(at - 0.5f, 0);
        float rise = flight.y(before + 0.4f) - flight.y(before);
        float run = flight.x(before + 0.4f) - flight.x(before);
        pose.pushPose();
        pose.translate(flight.x(at), flight.y(at), flight.z(at));
        turn(Axis.ZP, (float) (Mth.atan2(rise, run) * Mth.RAD_TO_DEG));
        float shake = 7 - (time - hit);
        if (time > hit && shake > 0) {
            turn(Axis.ZP, -Mth.sin(shake * 3) * shake);
        }
        turn(Axis.XP, 45);
        pose.scale(0.05625f, 0.05625f, 0.05625f);
        pose.translate(-4, 0, 0);
        RenderType type = cutout(Identifier.withDefaultNamespace("textures/entity/projectiles/" + texture + ".png"));
        geometry(type, (last, buffer) -> quad(last, buffer, -1, 0, 0.15625f, 0.15625f, 0.3125f, -7, -2, -2, -7, -2, 2, -7, 2, 2, -7, 2, -2));
        for (int i = 0; i < 2; i++) {
            geometry(type, (last, buffer) -> quad(last, buffer, -1, 0, 0, 0.5f, 0.15625f, -8, -2, 0, 8, -2, 0, 8, 2, 0, -8, 2, 0));
            turn(Axis.XP, 90);
        }
        pose.popPose();
    }

    public void leash(double x, double y, double z, double toX, double toY, double toZ) {
        float dx = (float) (toX - x);
        float dy = (float) (toY - y);
        float dz = (float) (toZ - z);
        float across = 0.0125f / (float) Math.sqrt(dx * dx + dz * dz);
        pose.pushPose();
        pose.translate(x, y, z);
        geometry(leashType(), (at, buffer) -> {
            for (int step = 0; step <= 24; step++) {
                leashPair(at, buffer, dx, dy, dz, 0.025f, dz * across, dx * across, step, false);
            }
            for (int step = 24; step >= 0; step--) {
                leashPair(at, buffer, dx, dy, dz, 0, dz * across, dx * across, step, true);
            }
        });
        pose.popPose();
    }

    private static void leashPair(PoseStack.Pose at, VertexConsumer buffer, float dx, float dy, float dz, float lift, float sideX, float sideZ, int step, boolean backwards) {
        float along = step / 24f;
        float shade = step % 2 == (backwards ? 1 : 0) ? 0.7f : 1;
        float x = dx * along;
        float y = dy > 0 ? dy * along * along : dy - dy * (1 - along) * (1 - along);
        float z = dz * along;
        buffer.addVertex(at, x - sideX, y + lift, z + sideZ).setColor(0.5f * shade, 0.4f * shade, 0.3f * shade, 1f).setLight(LIGHT);
        buffer.addVertex(at, x + sideX, y + 0.025f - lift, z - sideZ).setColor(0.5f * shade, 0.4f * shade, 0.3f * shade, 1f).setLight(LIGHT);
    }

    void geometry(RenderType type, Geometry geometry) {
        //? if >=26 {
        output.submitCustomGeometry(pose, type, geometry::build);
        //?} else {
        /*geometry.build(pose.last(), output.getBuffer(type));
        *///?}
    }

    //? if >=26 {
    private TextureAtlasSprite blockSprite(String name) {
        return minecraft.getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(Identifier.withDefaultNamespace("block/" + name));
    }

    static RenderType cutout(Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    private static RenderType translucentBlocks() {
        return RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
    }

    private static RenderType leashType() {
        return RenderTypes.leash();
    }
    //?} else {
    /*private TextureAtlasSprite blockSprite(String name) {
        return minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(Identifier.withDefaultNamespace("block/" + name));
    }

    static RenderType cutout(Identifier texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    private static RenderType translucentBlocks() {
        return RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
    }

    private static RenderType leashType() {
        return RenderType.leash();
    }
    *///?}

    @FunctionalInterface
    interface Geometry {
        void build(PoseStack.Pose pose, VertexConsumer buffer);
    }
}
