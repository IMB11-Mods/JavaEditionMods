package dev.imb11.mru.worldconfigs;

//? if >=26.4 {
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} else if >=26 {
/*import com.mojang.blaze3d.textures.GpuTextureView;
*///?}
import org.jetbrains.annotations.ApiStatus;
//? if >=26
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class SceneLight {
    static final float SKY_FACTOR = 1.12F;
    static final float BLOCK_FACTOR = 1.5F;
    static final float BRIGHTNESS = 0.5F;

    //? if >=26 {
    public static @Nullable GpuTextureView override;
    //?} else {
    /*public static int texture;
    *///?}
}
