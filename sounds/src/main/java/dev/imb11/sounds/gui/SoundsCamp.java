package dev.imb11.sounds.gui;

import dev.imb11.mru.worldconfigs.EntityActor;
import dev.imb11.mru.worldconfigs.WorldConfig;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.config.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
//? if >=26 {
import net.minecraft.world.entity.player.PlayerModelType;
//?}
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.net.URI;

public final class SoundsCamp {
    private static final WorldConfig CONFIG = WorldConfig.builder(SoundsClient.id("main"), Component.translatable("sounds.config.title"), SoundsConfigScreen::new)
            .zone("world", SoundsConfig.getRaw(WorldSoundsConfig.class).getName(), hub -> SoundsConfig.getRaw(WorldSoundsConfig.class).getYACL().generateScreen(hub))
            .zone("event", SoundsConfig.getRaw(EventSoundsConfig.class).getName(), hub -> SoundsConfig.getRaw(EventSoundsConfig.class).getYACL().generateScreen(hub))
            .zone("chat", SoundsConfig.getRaw(ChatSoundsConfig.class).getName(), hub -> SoundsConfig.getRaw(ChatSoundsConfig.class).getYACL().generateScreen(hub))
            .zone("ui", SoundsConfig.getRaw(UISoundsConfig.class).getName(), hub -> SoundsConfig.getRaw(UISoundsConfig.class).getYACL().generateScreen(hub))
            .zone("mod", SoundsConfig.getRaw(ModConfig.class).getName(), hub -> SoundsConfig.getRaw(ModConfig.class).getYACL().generateScreen(hub))
            .link("discord", Component.literal("Discord").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), URI.create("https://discord.imb11.dev"))
            .actor("dragon", SleepingDragon::new)
            .actor("crystal", () -> new EntityActor<>(level -> new EndCrystal(level, 0, 0, 0)))
            .actor("minecart", ChestMinecart::new)
            .actor("sword", () -> new StallItem(Items.DIAMOND_SWORD))
            .actor("compass", () -> new StallItem(Items.COMPASS))
            .actor("slime_ball", () -> new StallItem(Items.SLIME_BALL))
            .actor("bundle", () -> new EntityActor<>(level -> StallItem.framed(level, Items.BUNDLE, 0)))
            .actor("book", () -> new EntityActor<>(level -> StallItem.framed(level, Items.WRITABLE_BOOK, 1)))
            .actor("librarian", () -> new ChatFigure(ChatFigure::librarian, -140, -25, 2.5F, Component.literal("<Librarian> hrmm")))
            //? if >=26 {
            .actor("alex", () -> new ChatFigure(level -> ChatFigure.player(level, "alex", PlayerModelType.SLIM, true), 0, -45, 2.2F, Component.literal("<Alex> gg")))
            .actor("efe", () -> new ChatFigure(level -> ChatFigure.player(level, "efe", PlayerModelType.WIDE, true), 0, 45, 2.2F, Component.literal("<Efe> @Steve").withStyle(ChatFormatting.YELLOW)))
            .actor("steve", () -> new ChatFigure(level -> ChatFigure.player(level, "steve", PlayerModelType.WIDE, false), 20, -3, 0, null))
            //?}
            .build();

    private SoundsCamp() {
    }

    public static Screen createScreen(@Nullable Screen parent) {
        return CONFIG.createScreen(parent);
    }
}
