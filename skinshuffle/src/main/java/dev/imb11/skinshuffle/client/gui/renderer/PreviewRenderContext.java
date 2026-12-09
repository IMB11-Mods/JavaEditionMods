package dev.imb11.skinshuffle.client.gui.renderer;

import dev.imb11.skinshuffle.client.skin.Skin;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

public class PreviewRenderContext {
    private static final Map<Skin, Object2FloatOpenHashMap<String>> VARIABLES = new WeakHashMap<>();

    private static @Nullable AvatarRenderState state;
    private static @Nullable Object2FloatOpenHashMap<String> variables;

    public static void begin(Skin skin, AvatarRenderState renderState) {
        state = renderState;
        variables = VARIABLES.computeIfAbsent(skin, s -> new Object2FloatOpenHashMap<>());
    }

    public static void end() {
        state = null;
        variables = null;
    }

    public static @Nullable AvatarRenderState state() {
        return state;
    }

    public static @Nullable Object2FloatOpenHashMap<String> variables() {
        return variables;
    }
}
