package dev.imb11.skinshuffle.client.skin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.imb11.skinshuffle.SkinShuffle;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
/*import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import java.util.HashMap;
import java.util.Map;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public abstract class BackedSkin implements Skin, AutoCloseable {
    // Keep track of how many instances exist for each texture id, so we can clean them up when they're no longer used
    // It should be fine to use the same map for all subclasses, since the texture ids will be unique anyway
    public static final Object2IntMap<Identifier> INSTANCE_COUNTS = new Object2IntOpenHashMap<>();
    //? if >=26.4 {
    /*private static final Map<Identifier, RegisteredTexture> TEXTURES = new HashMap<>();

    private record RegisteredTexture(TextureResources resources, NativeImage image) implements AutoCloseable {
        @Override
        public void close() {
            this.resources.close();
            this.image.close();
        }
    }

    public static @Nullable NativeImage getPixels(Identifier id) {
        RegisteredTexture texture = TEXTURES.get(id);
        return texture == null ? null : texture.image();
    }
    *///?}

    private volatile boolean fetching = false;
    private volatile boolean fetched = false;
    @Nullable
    private Identifier textureId;

    private static void incrementInstanceCount(Identifier id) {
        INSTANCE_COUNTS.compute(id, (k, v) -> v == null ? 1 : v + 1);
    }

    public static void decrementInstanceCountAndCleanup(Identifier id) {
        INSTANCE_COUNTS.compute(id, (k, v) -> v == null ? 0 : v - 1);
        if (INSTANCE_COUNTS.getInt(id) == 0) {
            Minecraft.getInstance().getTextureManager().release(id);
            //? if >=26.4 {
            /*RegisteredTexture texture = TEXTURES.remove(id);
            if (texture != null) texture.close();
            *///?}
            INSTANCE_COUNTS.removeInt(id);
        }
    }

    public void fetchSkin() {
        var uniqueness = getTextureUniqueness();
        var id = SkinShuffle.id("skin/" + getSerializationId().getPath() + "/" + Math.abs(uniqueness.hashCode()));
        var textureManager = Minecraft.getInstance().getTextureManager();

        //? if <1.21.4 {
        /*if (textureManager.getOrDefault(id, null) == null) {
         *///?} else {
        if (textureManager.byPath.get(id) == null) {
            //?}
            // Texture doesn't exist, we need to fetch it.
            fetching = true;

            CompletableFuture.supplyAsync(this::loadImage, Util.ioPool()).whenCompleteAsync((image, error) -> {
                if (error != null) {
                    SkinShuffle.LOGGER.warn("Failed to load skin texture", error);
                }

                fetching = false;
                fetched = true;

                if (image == null) {
                    setTexture(null);
                    return;
                }

                try {
                    //? if >=26.4 {
                    /*TextureResources resources = TextureResources.from2dImage(() -> String.valueOf(Math.abs(uniqueness.hashCode())), image);
                    textureManager.registerProvider(id, new ExternalTextureProvider(resources));
                    RegisteredTexture old = TEXTURES.put(id, new RegisteredTexture(resources, image));
                    if (old != null) old.close();
                    *///?} else {
                    textureManager.register(id, new DynamicTexture(() -> String.valueOf(Math.abs(uniqueness.hashCode())), image));
                    //?}
                    setTexture(id);
                } catch (Exception e) {
                    SkinShuffle.LOGGER.warn("Failed to register skin texture", e);
                    image.close();
                    setTexture(null);
                }
            }, Minecraft.getInstance());
        } else {
            // Texture already exists, we still set it
            fetched = true;
            setTexture(id);
        }
    }

    @Override
    public ClientAsset.@Nullable Texture getTextureAsset() {
        // Fetch the skin if it hasn't been fetched yet and isn't being fetched
        if (textureId == null && !fetching && !fetched) {
            fetchSkin();
        }

        var resolved = textureId != null ? textureId : DefaultPlayerSkin.getDefaultTexture();
        return new ClientAsset.Texture() {
            @Override
            public Identifier texturePath() {
                return resolved;
            }

            @Override
            public Identifier id() {
                return resolved;
            }
        };
    }

    @Override
    public Identifier getTexture() {
        // Fetch the skin if it hasn't been fetched yet and isn't being fetched
        if (textureId == null && !fetching && !fetched) {
            fetchSkin();
        }

        return textureId;
    }

    protected void setTexture(Identifier textureId) {
        // Manages instance counts when the texture id changes
        if (this.textureId != null) {
            decrementInstanceCountAndCleanup(this.textureId);
        }
        this.textureId = textureId;
        incrementInstanceCount(textureId);
    }

    @Override
    public boolean isLoading() {
        return !fetched || fetching;
    }

    protected abstract Object getTextureUniqueness();

    protected abstract @Nullable NativeImage loadImage();

    @Override
    public void close() {
        if (textureId != null) {
            decrementInstanceCountAndCleanup(textureId);
        }
    }
}
