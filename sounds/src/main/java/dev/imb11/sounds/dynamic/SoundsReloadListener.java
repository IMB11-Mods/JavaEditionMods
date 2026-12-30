package dev.imb11.sounds.dynamic;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.imb11.sounds.api.config.TagPair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.Reader;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public class SoundsReloadListener extends SimplePreparableReloadListener<Void> {
    private static final Logger LOGGER = LoggerFactory.getLogger(SoundsReloadListener.class);
    private static final Gson GSON = new Gson();

    public static void reload(ResourceManager manager) {
        DynamicSounds.ITEMS.load(manager);
        DynamicSounds.SCREENS.load(manager);
        loadBlockSounds(manager);
    }

    private static void loadBlockSounds(ResourceManager manager) {
        Map<Identifier, TagPair> active = new TreeMap<>();
        Map<Identifier, TagPair> defaults = new TreeMap<>();
        Set<Identifier> edited = new HashSet<>();

        manager.listResourceStacks("sounds/blocks", path -> path.getPath().endsWith(".json")).forEach((id, resources) -> {
            for (Resource resource : resources) {
                try (Reader reader = resource.openAsReader()) {
                    TagPair tagPair = TagPair.CODEC.parse(JsonOps.INSTANCE, GSON.fromJson(reader, JsonObject.class)).getOrThrow();
                    active.put(id, tagPair);
                    if (resource.sourcePackId().equals(ProfilePack.ID)) {
                        edited.add(id);
                    } else {
                        defaults.put(id, tagPair);
                    }
                } catch (Exception e) {
                    LOGGER.error("Error occurred while loading {} from {}", id, resource.sourcePackId(), e);
                }
            }
        });

        TagPairHelper.setBlockSounds(new TagPairHelper.BlockSounds(active, defaults, edited));
    }

    @Override
    protected Void prepare(ResourceManager manager, ProfilerFiller profiler) {
        profiler.push("SoundsReloadListener");
        reload(manager);
        profiler.pop();
        return null;
    }

    @Override
    protected void apply(Void prepared, ResourceManager manager, ProfilerFiller profiler) {
        TagPairHelper.buildCache();
    }
}
