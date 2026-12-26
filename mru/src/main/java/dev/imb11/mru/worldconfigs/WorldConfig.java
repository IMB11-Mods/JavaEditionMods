package dev.imb11.mru.worldconfigs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class WorldConfig {
    record Zone(String id, Component label, Consumer<Screen> open) {}

    final Identifier scene;
    final Component title;
    final List<Zone> zones;
    final Map<String, BiFunction<ActorLevel, Vec3, ? extends Actor>> actors;
    final Function<@Nullable Screen, Screen> fallback;

    private WorldConfig(Builder builder) {
        this.scene = builder.scene;
        this.title = builder.title;
        this.zones = List.copyOf(builder.zones);
        this.actors = Map.copyOf(builder.actors);
        this.fallback = builder.fallback;
    }

    public static Builder builder(Identifier scene, Component title, Function<@Nullable Screen, Screen> fallback) {
        return new Builder(scene, title, fallback);
    }

    public Screen createScreen(@Nullable Screen parent) {
        return new HubScreen(this, parent);
    }

    static void show(@Nullable Screen screen) {
        //? if >=26 {
        Minecraft.getInstance().gui.setScreen(screen);
        //?} else {
        /*Minecraft.getInstance().setScreen(screen);
        *///?}
    }

    static @Nullable Screen shown() {
        //? if >=26 {
        return Minecraft.getInstance().gui.screen();
        //?} else {
        /*return Minecraft.getInstance().screen;
        *///?}
    }

    public static final class Builder {
        private final Identifier scene;
        private final Component title;
        private final Function<@Nullable Screen, Screen> fallback;
        private final List<Zone> zones = new ArrayList<>();
        private final Map<String, BiFunction<ActorLevel, Vec3, ? extends Actor>> actors = new HashMap<>();

        private Builder(Identifier scene, Component title, Function<@Nullable Screen, Screen> fallback) {
            this.scene = scene;
            this.title = title;
            this.fallback = fallback;
        }

        public Builder zone(String id, Component label, Function<Screen, Screen> screen) {
            return action(id, label, hub -> show(screen.apply(hub)));
        }

        public Builder link(String id, Component label, URI uri) {
            return action(id, label, hub -> ConfirmLinkScreen.confirmLinkNow(hub, uri, true));
        }

        public Builder action(String id, Component label, Consumer<Screen> action) {
            zones.add(new Zone(id, label, action));
            return this;
        }

        public Builder actor(String id, Supplier<? extends Actor> actor) {
            return actor(id, (scene, pos) -> actor.get());
        }

        public Builder actor(String id, BiFunction<ActorLevel, Vec3, ? extends Actor> actor) {
            actors.put(id, actor);
            return this;
        }

        public WorldConfig build() {
            return new WorldConfig(this);
        }
    }
}
