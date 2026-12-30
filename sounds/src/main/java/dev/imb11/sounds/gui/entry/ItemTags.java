package dev.imb11.sounds.gui.entry;

import dev.imb11.sounds.SoundsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class ItemTags {
    private static @Nullable Map<Identifier, List<Item>> installed;

    static Map<Identifier, List<Item>> get() {
        if (Minecraft.getInstance().level != null) {
            return BuiltInRegistries.ITEM.getTags()
                    //? if <26
                    //.map(com.mojang.datafixers.util.Pair::getSecond)
                    .collect(Collectors.toMap(tag -> tag.key().location(), tag -> tag.stream().map(Holder::value).toList()));
        }
        if (installed == null) {
            installed = loadInstalled();
        }
        return installed;
    }

    private static Map<Identifier, List<Item>> loadInstalled() {
        Map<Identifier, List<Item>> tags = new HashMap<>();
        try {
            Path directory = Files.createTempDirectory("sounds");
            PackRepository repository = ServerPacksSource.createPackRepository(directory, Minecraft.getInstance().directoryValidator());
            repository.reload();
            repository.setSelected(List.of("vanilla"));
            try (MultiPackResourceManager manager = new MultiPackResourceManager(PackType.SERVER_DATA, repository.openAllSelected())) {
                TagLoader<Item> loader = new TagLoader<>(
                        //~ if >=26 'id ->' -> '(id, required) ->'
                        (id, required) -> BuiltInRegistries.ITEM.getOptional(id),
                        Registries.tagsDirPath(Registries.ITEM)
                );
                loader.build(loader.load(manager)).forEach((id, items) -> tags.put(id, List.copyOf(items)));
            } finally {
                Files.deleteIfExists(directory);
            }
        } catch (IOException e) {
            SoundsClient.LOGGER.error("Failed to load item tags", e);
        }
        return tags;
    }
}
