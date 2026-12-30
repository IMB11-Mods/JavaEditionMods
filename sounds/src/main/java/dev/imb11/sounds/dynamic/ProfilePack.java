package dev.imb11.sounds.dynamic;

import dev.imb11.sounds.config.Profiles;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
//? if >=26.4
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
//? if >=26.4
import java.util.stream.Stream;

public class ProfilePack extends PathPackResources {
    public static final String ID = "sounds_profile";

    private ProfilePack(PackLocationInfo location) {
        super(location, Path.of(ID));
    }

    public static Pack create() {
        return new Pack(
                new PackLocationInfo(ID, Component.translatable("sounds.pack.title"), PackSource.BUILT_IN, Optional.empty()),
                new Pack.ResourcesSupplier() {
                    //? if >=26.4 {
                    @Override
                    public PackMetadataResources openMetadata(PackLocationInfo location) {
                        return new ProfilePack(location);
                    }

                    @Override
                    public Stream<PackResources> openResources(PackLocationInfo location, Pack.Metadata metadata) {
                        return Stream.of(new ProfilePack(location));
                    }
                    //?} else {
                    /*@Override
                    public PackResources openPrimary(PackLocationInfo location) {
                        return new ProfilePack(location);
                    }

                    @Override
                    public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                        return new ProfilePack(location);
                    }
                    *///?}
                },
                new Pack.Metadata(Component.translatable("sounds.pack.description"), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of()),
                new PackSelectionConfig(true, Pack.Position.TOP, true)
        );
    }

    private @Nullable PathPackResources profile() {
        Path directory = Profiles.packDirectory();
        return directory == null ? null : new PathPackResources(this.location(), directory);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
        return null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
        PathPackResources profile = this.profile();
        return profile == null ? null : profile.getResource(type, location);
    }

    @Override
    public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
        PathPackResources profile = this.profile();
        if (profile != null) {
            profile.listResources(type, namespace, directory, output);
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? Set.of("minecraft") : Set.of();
    }
}
