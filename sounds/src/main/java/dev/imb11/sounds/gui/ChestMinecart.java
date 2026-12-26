package dev.imb11.sounds.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.imb11.mru.worldconfigs.ActorLevel;
import dev.imb11.mru.worldconfigs.EntityActor;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
//? if >=26 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.MinecartChest;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

public class ChestMinecart extends EntityActor<MinecartChest> {
    private final Vec3 start;

    public ChestMinecart(ActorLevel scene, Vec3 start) {
        //? if >=26 {
        super(level -> new MinecartChest(EntityTypes.CHEST_MINECART, scene) {
            @Override
            protected boolean isAffectedByBlocks() {
                return false;
            }
        });
        //?} else {
        /*super(level -> new MinecartChest(EntityType.CHEST_MINECART, scene));
        *///?}
        this.start = start;
        entity.noPhysics = false;
        entity.setPos(start);
        entity.setOldPosAndRot();
        if (!Blocks.RAIL.defaultBlockState().is(BlockTags.RAILS)) {
            bindRails();
        }
    }

    private static void bindRails() {
        Map<TagKey<Block>, List<Holder<Block>>> tags = Map.of(BlockTags.RAILS, List.of(Blocks.RAIL.builtInRegistryHolder(), Blocks.POWERED_RAIL.builtInRegistryHolder()));
        //? if >=26 {
        BuiltInRegistries.BLOCK.prepareTagReload(new TagLoader.LoadResult<>(Registries.BLOCK, tags)).apply();
        //?} else {
        /*BuiltInRegistries.BLOCK.bindTags(tags);
        *///?}
    }

    @Override
    public AABB bounds() {
        return entity.getBoundingBox().move(start.reverse());
    }

    @Override
    //? if >=26 {
    public void draw(Frame frame, PoseStack poses, SubmitNodeCollector out) {
    //?} else {
    /*public void draw(Frame frame, PoseStack poses, MultiBufferSource out) {
    *///?}
        Vec3 moved = entity.getPosition(ticks).subtract(start);
        poses.translate(moved.x, moved.y, moved.z);
        super.draw(frame, poses, out);
    }
}
