package dev.imb11.skinshuffle.client.config;

import com.google.gson.*;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import dev.imb11.skinshuffle.SkinShuffle;
import dev.imb11.skinshuffle.api.MojangSkinAPI;
import dev.imb11.skinshuffle.api.SkinShuffleAPI;
import dev.imb11.skinshuffle.api.data.SkinQueryResult;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import dev.imb11.skinshuffle.client.skin.ConfigSkin;
import dev.imb11.skinshuffle.client.skin.Skin;
import dev.imb11.skinshuffle.client.skin.UrlSkin;
import dev.imb11.skinshuffle.networking.ClientSkinHandling;
import dev.imb11.skinshuffle.util.NetworkingUtil;
import dev.imb11.skinshuffle.util.SkinCacheRegistry;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;
import net.minecraft.core.ClientAsset;
import net.minecraft.client.Minecraft;

public class SkinPresetManager {
    public static final Path PERSISTENT_SKINS_DIR = SkinShuffle.DATA_DIR.resolve("skins");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<SkinPreset> loadedPresets = new ArrayList<>();
    public static boolean LOADING_LOCK = false;
    private static Path PRESETS = SkinShuffle.DATA_DIR.resolve("presets.json");
    private static volatile SkinPreset chosenPreset = null;
    private static SkinPreset apiPreset = null;
    private static boolean chosenPresetFromAccount = false;
    private static SkinShuffleAPI SKIN_SHUFFLE_API;
    private static final ExecutorService SKIN_WORK = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("SkinShuffle Worker").daemon().factory());

    public static List<SkinPreset> getLoadedPresets() {
        return Collections.unmodifiableList(loadedPresets);
    }

    public static SkinPreset getChosenPreset() {
        if (chosenPreset == null) {
            if (!loadedPresets.isEmpty()) {
                chosenPreset = loadedPresets.get(0);
            } else {
                chosenPreset = SkinPreset.generateDefaultPreset();
                chosenPresetFromAccount = true;
                loadedPresets.add(chosenPreset);
            }
            savePresets();
        }
        return chosenPreset;
    }

    public static SkinPreset getApiPreset() {
        return apiPreset;
    }

    public static void setApiPreset(SkinPreset preset) {
        apiPreset = preset;
    }

    /**
     * Gets a preset by its keybind ID.
     *
     * @param keybindId The keybind ID to look for
     * @return Optional containing the preset if found, empty otherwise
     */
    public static Optional<SkinPreset> getPresetByKeybindId(int keybindId) {
        if (keybindId < 0) return Optional.empty();

        return loadedPresets.stream()
                .filter(preset -> preset.getKeybindId() == keybindId)
                .findFirst();
    }

    /**
     * Apply a skin preset by keybind ID. Used when hotkeys are pressed.
     *
     * @param keybindId The keybind ID of the preset to apply
     * @return true if a preset was found and applied, false otherwise
     */
    public static boolean applyPresetByKeybindId(int keybindId) {
        Optional<SkinPreset> preset = getPresetByKeybindId(keybindId);
        if (preset.isPresent()) {
            setChosenPreset(preset.get(), true);
            return true;
        }
        return false;
    }

    public static void swapPresets(int index1, int index2) {
        if (index1 < 0 || index2 < 0 || index1 >= loadedPresets.size() || index2 >= loadedPresets.size()) {
            return;
        }
        Collections.swap(loadedPresets, index1, index2);
        savePresets();
    }

    public static void setChosenPreset(SkinPreset preset, boolean ignoreMatch) {
        if (chosenPreset == preset && !ignoreMatch) return;
        chosenPreset = preset;
        chosenPresetFromAccount = false;
        savePresets();
        apply();
    }

    public static void savePresets() {
        JsonObject presetFile = new JsonObject();
        presetFile.addProperty("chosenPreset", loadedPresets.indexOf(chosenPreset));
        presetFile.addProperty("apiPreset", apiPreset == null ? -1 : loadedPresets.indexOf(apiPreset));
        presetFile.addProperty("chosenPresetFromAccount", chosenPresetFromAccount);

        JsonArray array = new JsonArray();
        for (SkinPreset loadedPreset : loadedPresets) {
            DataResult<JsonElement> dataResult = SkinPreset.CODEC.encodeStart(JsonOps.INSTANCE, loadedPreset);
            array.add(dataResult.result().orElseThrow(() -> new RuntimeException("Failed to encode skin preset.")));
        }
        presetFile.add("loadedPresets", array);

        String jsonString = GSON.toJson(presetFile);
        try {
            Files.writeString(PRESETS, jsonString, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean hasLoadedPresets() {
        return chosenPreset != null;
    }

    public static Path getAccountPresetsPath(String username) {
        return SkinShuffle.DATA_DIR.resolve("presets-" + username + ".json");
    }

    public static Path getGlobalPresetsPath() {
        return SkinShuffle.DATA_DIR.resolve("presets.json");
    }

    public static void loadPresets() {
        if (LOADING_LOCK) return;
        LOADING_LOCK = true;

        SKIN_SHUFFLE_API = new SkinShuffleAPI(SkinShuffleConfig.get().mineskinProxyDomain);

        if (SkinShuffleConfig.get().enableMultiAccountSupport) {
            var username = Minecraft.getInstance().getGameProfile().name();
            PRESETS = getAccountPresetsPath(username);
        } else {
            PRESETS = getGlobalPresetsPath();
        }

        if (!Files.exists(PRESETS)) {
            if (chosenPreset == null) {
                chosenPreset = SkinPreset.generateDefaultPreset();
                chosenPresetFromAccount = true;
                apiPreset = chosenPreset;
                loadedPresets.add(chosenPreset);
            }
            savePresets();
            LOADING_LOCK = false;
            return;
        }

        loadedPresets.clear();
        chosenPreset = null;

        try {
            String jsonString = Files.readString(PRESETS);
            JsonObject presetFile = GSON.fromJson(jsonString, JsonObject.class);
            int chosenPresetIndex = presetFile.get("chosenPreset").getAsInt();
            int apiPresetIndex = presetFile.has("apiPreset") ? presetFile.get("apiPreset").getAsInt() : -1;
            chosenPresetFromAccount = presetFile.has("chosenPresetFromAccount") && presetFile.get("chosenPresetFromAccount").getAsBoolean();

            JsonArray array = presetFile.get("loadedPresets").getAsJsonArray();
            for (JsonElement jsonElement : array) {
                DataResult<Pair<SkinPreset, JsonElement>> dataResult = SkinPreset.CODEC.decode(JsonOps.INSTANCE, jsonElement);
                Pair<SkinPreset, JsonElement> pair = dataResult.result().orElseThrow(() -> new RuntimeException("Failed to decode skin preset."));
                SkinPreset preset = pair.getFirst();
                loadedPresets.add(preset);
            }

            // Validate keybind IDs for uniqueness
            validateAndFixKeybindIds();

            chosenPreset = loadedPresets.get(chosenPresetIndex);
            apiPreset = apiPresetIndex < 0 ? null : loadedPresets.get(apiPresetIndex);
        } catch (Exception e) {
            SkinShuffle.LOGGER.error("Failed to load presets, resetting!");
            if (chosenPreset == null) {
                chosenPreset = SkinPreset.generateDefaultPreset();
                chosenPresetFromAccount = true;
                apiPreset = chosenPreset;
                loadedPresets.add(chosenPreset);
            }
            savePresets();
        } finally {
            LOADING_LOCK = false;
        }
    }

    /**
     * Validates that all keybind IDs are unique (except for -1 which means "no keybind")
     * and fixes any duplicates by resetting them to -1.
     */
    private static void validateAndFixKeybindIds() {
        // Skip validation if there are no presets
        if (loadedPresets.isEmpty()) return;

        // Track used keybind IDs
        List<Integer> usedKeybindIds = new ArrayList<>();
        boolean hasChanges = false;

        for (SkinPreset preset : loadedPresets) {
            int keybindId = preset.getKeybindId();

            // Skip -1 (no keybind) values
            if (keybindId == -1) continue;

            // If this keybind ID is already used, reset it to -1
            if (usedKeybindIds.contains(keybindId)) {
                SkinShuffle.LOGGER.warn("Duplicate keybind ID detected: " + keybindId + ". Resetting to -1 for preset: " + preset.getName());
                preset.setKeybindId(-1);
                hasChanges = true;
            } else {
                usedKeybindIds.add(keybindId);
            }
        }

        // Save changes if any duplicates were fixed
        if (hasChanges) {
            savePresets();
        }
    }

    public static void setup() {
        try {
            if (!Files.exists(PERSISTENT_SKINS_DIR)) Files.createDirectories(PERSISTENT_SKINS_DIR);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void addPreset(SkinPreset preset) {
        loadedPresets.add(preset);
        savePresets();
    }

    public static void deletePreset(SkinPreset skinPreset) {
        loadedPresets.remove(skinPreset);
        if (chosenPreset == skinPreset && !loadedPresets.isEmpty()) {
            chosenPreset = loadedPresets.getFirst();
            chosenPresetFromAccount = false;
        }
        savePresets();
    }

    public static void enqueue(Runnable task) {
        SKIN_WORK.execute(() -> {
            try {
                task.run();
            } catch (Exception e) {
                SkinShuffle.LOGGER.error("Skin task failed.", e);
            }
        });
    }

    public static void saveSkinToConfig(SkinPreset preset) {
        Skin skin = preset.getSkin();
        if (skin instanceof ConfigSkin) return;

        Minecraft client = Minecraft.getInstance();
        enqueue(() -> {
            ConfigSkin configSkin;
            try {
                configSkin = skin.saveToConfig();
            } catch (Exception e) {
                return;
            }

            client.execute(() -> {
                if (preset.getSkin() != skin) return;
                preset.setSkin(configSkin);
                savePresets();
            });
        });
    }

    public static void apply() {
        Minecraft client = Minecraft.getInstance();
        SkinPreset preset = getChosenPreset();

        if (chosenPresetFromAccount) {
            SkinShuffle.LOGGER.info("Skipping skin preset application as the chosen preset was generated from the account's current skin.");
            return;
        }

        if (SkinShuffleConfig.get().disableAPIUpload) {
            SkinShuffle.LOGGER.info("Skipping skin preset application due to user preference.");
            return;
        }

        if (!NetworkingUtil.isLoggedIn()) {
            SkinShuffle.LOGGER.warn("Skipping skin preset application due to offline mode being active.");
            return;
        }

        ClientSkinHandling.onSkinChanged();
        SkinShuffleAPI api = SKIN_SHUFFLE_API;
        savePresets();
        enqueue(() -> upload(client, preset, api));
    }

    private static void upload(Minecraft client, SkinPreset preset, SkinShuffleAPI api) {
        if (preset != chosenPreset) return;

        Skin skin = preset.getSkin();
        ConfigSkin configSkin;
        try {
            configSkin = skin.saveToConfig();
        } catch (Exception e) {
            SkinShuffle.LOGGER.info("Skipping skin preset application due to skin not being fully loaded. If this is first startup, please ignore this message.");
            return;
        }

        boolean successful = skin instanceof UrlSkin urlSkin
                ? MojangSkinAPI.setSkinTexture(urlSkin.getUrl(), urlSkin.getModel())
                : MojangSkinAPI.setSkinTexture(configSkin.getFile().toFile(), configSkin.getModel());
        if (!successful) return;

        client.execute(() -> {
            setApiPreset(preset);
            savePresets();
        });

        try {
            String cachedURL = SkinCacheRegistry.getCachedUploadedSkin(configSkin.getFile().toFile());
            SkinQueryResult result = cachedURL != null
                    ? api.uploadUrlSkin(cachedURL, skin.getModel())
                    : api.uploadFileSkin(configSkin.getFile(), skin.getModel());

            if (result == null) {
                throw new Exception("Failed to upload skin to MineSkin proxy.");
            }

            client.execute(() -> {
                if (client.level != null && ClientSkinHandling.isInstalledOnServer()) {
                    ClientAsset.DownloadedTexture cape = configSkin.getSkinTextures().cape() instanceof ClientAsset.DownloadedTexture downloaded ? downloaded : null;
                    ClientSkinHandling.sendRefresh(result, Optional.ofNullable(cape));
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (TimeoutException e) {
            SkinShuffle.LOGGER.warn("Timed out waiting for the MineSkin proxy.");
        } catch (Exception e) {
            SkinShuffle.LOGGER.error("Failed to apply skin preset due to {}", e.toString());
        }
    }
}