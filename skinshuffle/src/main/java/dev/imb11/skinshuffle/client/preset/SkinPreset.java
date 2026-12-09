package dev.imb11.skinshuffle.client.preset;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.imb11.skinshuffle.SkinShuffle;
import dev.imb11.skinshuffle.api.MojangSkinAPI;
import dev.imb11.skinshuffle.client.config.SkinPresetManager;
import dev.imb11.skinshuffle.client.skin.ResourceSkin;
import dev.imb11.skinshuffle.client.skin.Skin;
import dev.imb11.skinshuffle.client.skin.UrlSkin;
import dev.imb11.skinshuffle.util.NetworkingUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

public class SkinPreset {
    public static final Codec<SkinPreset> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Skin.CODEC.fieldOf("skin").forGetter(SkinPreset::getSkin),
                    Codec.STRING.fieldOf("name").forGetter(SkinPreset::getName),
                    Codec.INT.optionalFieldOf("keybindId", -1).forGetter(SkinPreset::getKeybindId)
            ).apply(instance, SkinPreset::new));

    private String name;
    private volatile Skin skin;
    private int keybindId;

    public SkinPreset(Skin skin) {
        this(skin, "Unnamed Preset", -1);
    }

    public SkinPreset(Skin skin, String name) {
        this(skin, name, -1);
    }

    public SkinPreset(Skin skin, String name, int keybindId) {
        this.skin = skin;
        this.name = name;
        this.keybindId = keybindId;
    }

    public static SkinPreset generateDefaultPreset() {
        Minecraft client = Minecraft.getInstance();
        User session = client.getUser();
        String name = session.getName();
        Skin steve = new ResourceSkin(Identifier.parse("minecraft:textures/entity/player/wide/steve.png"), "default");

        if (!NetworkingUtil.isLoggedIn()) {
            return new SkinPreset(steve, name, -1);
        }

        var provider = client.getSkinManager();
        SkinPreset preset = new SkinPreset(steve, name, -1);
        if (provider != null) {
            PlayerSkin skinTexture = provider.createLookup(client.getGameProfile(), false).get();
            preset.setSkin(new ResourceSkin(skinTexture.body().texturePath(), skinTexture.model().name()));
        }

        SkinPresetManager.enqueue(() -> {
            var skinQueryResult = MojangSkinAPI.getPlayerSkinTexture(String.valueOf(client.getGameProfile().id()));
            if (skinQueryResult.usesDefaultSkin()) return;

            try (var urlSkin = new UrlSkin(skinQueryResult.skinURL(), skinQueryResult.modelType())) {
                preset.setSkin(urlSkin.saveToConfig());
                client.execute(SkinPresetManager::savePresets);
            } catch (Exception e) {
                SkinShuffle.LOGGER.warn("Failed to fetch account skin for default preset", e);
            }
        });

        return preset;
    }

    public Skin getSkin() {
        return skin;
    }

    public void setSkin(Skin skin) {
        this.skin = skin;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getKeybindId() {
        return keybindId;
    }

    public void setKeybindId(int keybindId) {
        this.keybindId = keybindId;
    }

    public void copyFrom(SkinPreset other) {
        this.name = other.name;
        this.skin = other.skin;
        this.keybindId = other.keybindId;
    }

    public SkinPreset copy() {
        return new SkinPreset(this.skin, this.name, this.keybindId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SkinPreset that = (SkinPreset) o;

        if (keybindId != that.keybindId) return false;
        if (!name.equals(that.name)) return false;
        return skin.equals(that.skin);
    }

    @Override
    public int hashCode() {
        int result = name.hashCode();
        result = 31 * result + skin.hashCode();
        result = 31 * result + keybindId;
        return result;
    }
}
