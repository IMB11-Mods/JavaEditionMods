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
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.UUID;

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
        SkinPreset preset = new SkinPreset(defaultSkinFor(session.getProfileId()), name, -1);

        if (!NetworkingUtil.isLoggedIn()) {
            return preset;
        }

        SkinPresetManager.enqueue(() -> {
            var skinQueryResult = MojangSkinAPI.getPlayerSkinTexture(String.valueOf(session.getProfileId()));
            if (skinQueryResult.usesDefaultSkin()) return;

            var urlSkin = new UrlSkin(skinQueryResult.skinURL(), skinQueryResult.modelType());
            try {
                preset.setSkin(urlSkin.saveToConfig());
            } catch (Exception e) {
                SkinShuffle.LOGGER.warn("Failed to download account skin for default preset, falling back to its URL", e);
                preset.setSkin(urlSkin);
            }
            client.execute(SkinPresetManager::savePresets);
        });

        return preset;
    }

    private static Skin defaultSkinFor(UUID profileId) {
        PlayerSkin defaultSkin = DefaultPlayerSkin.get(profileId);
        return new ResourceSkin(defaultSkin.body().texturePath(), defaultSkin.model() == PlayerModelType.SLIM ? "slim" : "classic");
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
