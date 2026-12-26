package dev.imb11.sounds.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.imb11.mru.worldconfigs.ActorLevel;
import dev.imb11.mru.worldconfigs.EntityActor;
//? if >=26 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class StallItem extends EntityActor<ItemEntity> {
    private float raised;

    public StallItem(Item item) {
        super(level -> new ItemEntity(level, 0, 0, 0, stack(item)) {
            @Override
            public int getAge() {
                return tickCount;
            }
        });
    }

    public static ItemFrame framed(ActorLevel level, Item item, int rotation) {
        ItemFrame frame = new ItemFrame(level, BlockPos.ZERO, Direction.SOUTH) {
            @Override
            public void tick() {
            }
        };
        frame.setItem(stack(item));
        frame.setRotation(rotation);
        return frame;
    }

    private static ItemStack stack(Item item) {
        //? if >=26 {
        return new ItemStack(Holder.direct(item, DataComponentMap.builder().set(DataComponents.ITEM_MODEL, BuiltInRegistries.ITEM.getKey(item)).build()));
        //?} else {
        /*return new ItemStack(item);
        *///?}
    }

    private double height() {
        return Mth.lerp(Mth.smoothstep(raised), .1, 1.5);
    }

    @Override
    protected void tick(Frame frame) {
        entity.tickCount++;
    }

    @Override
    public AABB bounds() {
        return super.bounds().move(0, height(), 0);
    }

    @Override
    //? if >=26 {
    public void draw(Frame frame, PoseStack poses, SubmitNodeCollector out) {
    //?} else {
    /*public void draw(Frame frame, PoseStack poses, MultiBufferSource out) {
    *///?}
        raised = Math.clamp(raised + frame.deltaSeconds() * (frame.hovered() ? 2 : -2), 0, 1);
        poses.translate(0, height(), 0);
        super.draw(frame, poses, out);
    }
}
