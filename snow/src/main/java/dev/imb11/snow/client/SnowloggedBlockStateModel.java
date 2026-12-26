//? fabric && >=26 {
package dev.imb11.snow.client;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class SnowloggedBlockStateModel implements BlockStateModel {
    private final BlockStateModel snow;

    public SnowloggedBlockStateModel(BlockStateModel snow) {
        this.snow = snow;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        this.snow.collectParts(random, output);
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.snow.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return this.snow.materialFlags();
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest) {
        this.snow.emitQuads(emitter, level, pos, state, random, cullTest);
        BlockState plant = plantAt(level, pos);
        if (plant == null) {
            return;
        }

        Vec3 offset = plant.getOffset(pos);
        emitter.pushTransform(quad -> {
            for (int i = 0; i < 4; i++) {
                quad.pos(i, quad.x(i) + (float) offset.x, quad.y(i) + (float) offset.y, quad.z(i) + (float) offset.z);
            }

            return true;
        });
        model(plant).emitQuads(emitter, level, pos, plant, random, cullTest);
        emitter.popTransform();
    }

    @Override
    public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return plantAt(level, pos) == null ? this.snow.createGeometryKey(level, pos, state, random) : null;
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        BlockState plant = plantAt(level, pos);
        int flags = this.snow.materialFlags(level, pos, state, random);
        return plant == null ? flags : flags | model(plant).materialFlags(level, pos, plant, random);
    }

    private static @Nullable BlockState plantAt(BlockAndTintGetter level, BlockPos pos) {
        return level == BlockAndTintGetter.EMPTY ? null : SnowloggingClient.INSTANCE.plantAt(pos);
    }

    private static BlockStateModel model(BlockState plant) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(plant);
    }
}
//?} else if fabric {
/*package dev.imb11.snow.client;

import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.MaterialFinder;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class SnowloggedBlockStateModel extends ForwardingBakedModel {
    public SnowloggedBlockStateModel(BakedModel snow) {
        super(snow);
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> random, RenderContext context) {
        super.emitBlockQuads(level, state, pos, random, context);
        BlockState plant = SnowloggingClient.INSTANCE.plantAt(pos);
        if (plant == null) {
            return;
        }

        Vec3 offset = plant.getOffset(level, pos);
        MaterialFinder materials = RendererAccess.INSTANCE.getRenderer().materialFinder();
        BlendMode blendMode = BlendMode.fromRenderLayer(ItemBlockRenderTypes.getChunkRenderType(plant));
        context.pushTransform(quad -> {
            for (int i = 0; i < 4; i++) {
                quad.pos(i, quad.x(i) + (float) offset.x, quad.y(i) + (float) offset.y, quad.z(i) + (float) offset.z);
            }

            if (quad.material().blendMode() == BlendMode.DEFAULT) {
                quad.material(materials.copyFrom(quad.material()).blendMode(blendMode).find());
            }

            return true;
        });
        Minecraft.getInstance().getBlockRenderer().getBlockModel(plant).emitBlockQuads(level, plant, pos, random, context);
        context.popTransform();
    }
}
*///?} else if >=26 {
/*package dev.imb11.snow.client;

import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.model.quad.QuadTransforms;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SnowloggedBlockStateModel extends DelegateBlockStateModel {
    public SnowloggedBlockStateModel(BlockStateModel snow) {
        super(snow);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        super.collectParts(level, pos, state, random, parts);
        BlockState plant = plantAt(level, pos);
        if (plant == null) {
            return;
        }

        Vec3 offset = plant.getOffset(pos);
        Transformation transformation = new Transformation(new Matrix4f().translation((float) offset.x, (float) offset.y, (float) offset.z));
        List<BlockStateModelPart> plantParts = new ArrayList<>();
        model(plant).collectParts(level, pos, plant, random, plantParts);
        plantParts.forEach(part -> parts.add(new OffsetPart(part, transformation)));
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        BlockState plant = plantAt(level, pos);
        int flags = super.materialFlags(level, pos, state);
        return plant == null ? flags : flags | model(plant).materialFlags(level, pos, plant);
    }

    private static @Nullable BlockState plantAt(BlockAndTintGetter level, BlockPos pos) {
        return level == BlockAndTintGetter.EMPTY ? null : SnowloggingClient.INSTANCE.plantAt(pos);
    }

    private static BlockStateModel model(BlockState plant) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(plant);
    }

    private record OffsetPart(BlockStateModelPart part, Transformation transformation) implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return this.part.getQuads(direction).stream().map(quad -> QuadTransforms.applyTransformation(quad, this.transformation)).toList();
        }

        @Override
        public boolean useAmbientOcclusion() {
            return this.part.useAmbientOcclusion();
        }

        @Override
        public TriState ambientOcclusion() {
            return this.part.ambientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.part.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.part.materialFlags();
        }
    }
}
*///?} else {
/*package dev.imb11.snow.client;

import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SnowloggedBlockStateModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Plant> PLANT = new ModelProperty<>();

    public SnowloggedBlockStateModel(BakedModel snow) {
        super(snow);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        ModelData snow = super.getModelData(level, pos, state, modelData);
        BlockState plant = SnowloggingClient.INSTANCE.plantAt(pos);
        if (plant == null) {
            return snow;
        }

        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(plant);
        Vec3 offset = plant.getOffset(level, pos);
        Transformation transformation = new Transformation(new Matrix4f().translation((float) offset.x, (float) offset.y, (float) offset.z));
        return snow.derive()
                .with(PLANT, new Plant(plant, model, model.getModelData(level, pos, plant, ModelData.EMPTY), QuadTransformers.applying(transformation)))
                .build();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        ChunkRenderTypeSet snow = super.getRenderTypes(state, random, data);
        Plant plant = data.get(PLANT);
        return plant == null ? snow : ChunkRenderTypeSet.union(snow, plant.renderTypes(random));
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, @Nullable RenderType renderType) {
        Plant plant = data.get(PLANT);
        if (plant == null || renderType == null || super.getRenderTypes(state, RandomSource.create(), data).contains(renderType)) {
            return super.useAmbientOcclusion(state, data, renderType);
        }

        return plant.model.useAmbientOcclusion(plant.state, plant.data, renderType);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
        Plant plant = data.get(PLANT);
        if (plant == null) {
            return super.getQuads(state, side, random, data, renderType);
        }

        List<BakedQuad> quads = new ArrayList<>();
        if (renderType == null || super.getRenderTypes(state, random, data).contains(renderType)) {
            quads.addAll(super.getQuads(state, side, random, data, renderType));
        }

        if (renderType == null || plant.renderTypes(random).contains(renderType)) {
            quads.addAll(plant.offset.process(plant.model.getQuads(plant.state, side, random, plant.data, renderType)));
        }

        return quads;
    }

    private record Plant(BlockState state, BakedModel model, ModelData data, IQuadTransformer offset) {
        private ChunkRenderTypeSet renderTypes(RandomSource random) {
            return this.model.getRenderTypes(this.state, random, this.data);
        }
    }
}
*///?}
