package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
//? if >=26 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

import java.util.function.Function;

public class EntityActor<T extends Entity> implements Actor {
    protected final T entity;
    protected float ticks;

    public EntityActor(Function<ActorLevel, T> entity) {
        this.entity = entity.apply(ActorLevel.create());
        this.entity.noPhysics = true;
    }

    protected void tick(Frame frame) {
        entity.setOldPosAndRot();
        entity.tickCount++;
        entity.tick();
    }

    @Override
    public AABB bounds() {
        return entity.getBoundingBox().move(entity.position().reverse());
    }

    @Override
    //? if >=26 {
    public void draw(Frame frame, PoseStack poses, SubmitNodeCollector out) {
    //?} else {
    /*public void draw(Frame frame, PoseStack poses, MultiBufferSource out) {
    *///?}
        ticks += frame.deltaSeconds() * 20;
        for (; ticks >= 1; ticks--) tick(frame);

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        //? if >=26 {
        EntityRenderState state = dispatcher.extractEntity(entity, ticks);
        state.lightCoords = frame.packedLight();
        state.outlineColor = frame.outlineColor();
        dispatcher.submit(state, new CameraRenderState(), 0, 0, 0, poses, out);
        //?} else {
        /*dispatcher.setRenderShadow(false);
        dispatcher.render(entity, 0, 0, 0, entity.getViewYRot(ticks), ticks, poses, out, frame.packedLight());
        dispatcher.setRenderShadow(true);
        *///?}
    }
}
