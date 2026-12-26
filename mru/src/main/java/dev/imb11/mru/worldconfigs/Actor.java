package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.vertex.PoseStack;
//? if >=26 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public interface Actor {
    record Frame(float seconds, float deltaSeconds, boolean hovered, boolean opened, int packedLight, int outlineColor) {}

    //? if >=26 {
    void draw(Frame frame, PoseStack poses, SubmitNodeCollector out);
    //?} else {
    /*void draw(Frame frame, PoseStack poses, MultiBufferSource out);
    *///?}

    default @Nullable AABB bounds() {
        return null;
    }
}
