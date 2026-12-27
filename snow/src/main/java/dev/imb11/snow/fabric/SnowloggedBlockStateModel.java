//? fabric {
package dev.imb11.snow.fabric;

import dev.imb11.snow.client.SnowloggingClient;
//? if >=26 {
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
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
    private static final ThreadLocal<Boolean> EMITTING_PLANT = ThreadLocal.withInitial(() -> false);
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
        if (EMITTING_PLANT.get()) {
            return;
        }

        this.snow.emitQuads(emitter, level, pos, state, random, cullTest);
        BlockState plant = SnowloggingClient.INSTANCE.plantAt(level, pos);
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
        EMITTING_PLANT.set(true);
        try {
            SnowloggingClient.model(plant).emitQuads(emitter, level, pos, plant, random, cullTest);
        } finally {
            EMITTING_PLANT.set(false);
            emitter.popTransform();
        }
    }

    @Override
    public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return SnowloggingClient.INSTANCE.plantAt(level, pos) == null ? this.snow.createGeometryKey(level, pos, state, random) : null;
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        BlockState plant = SnowloggingClient.INSTANCE.plantAt(level, pos);
        int flags = this.snow.materialFlags(level, pos, state, random);
        return plant == null ? flags : flags | SnowloggingClient.model(plant).materialFlags(level, pos, plant, random);
    }
}
//?} else {
/*import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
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
    private static final ThreadLocal<Boolean> EMITTING_PLANT = ThreadLocal.withInitial(() -> false);

    public SnowloggedBlockStateModel(BakedModel snow) {
        super(snow);
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> random, RenderContext context) {
        if (EMITTING_PLANT.get()) {
            return;
        }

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
        EMITTING_PLANT.set(true);
        try {
            Minecraft.getInstance().getBlockRenderer().getBlockModel(plant).emitBlockQuads(level, plant, pos, random, context);
        } finally {
            EMITTING_PLANT.set(false);
            context.popTransform();
        }
    }
}
*///?}
//?}
