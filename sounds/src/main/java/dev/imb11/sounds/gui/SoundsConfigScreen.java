package dev.imb11.sounds.gui;

import dev.imb11.sounds.gui.entry.BlockEntries;
import dev.imb11.sounds.gui.entry.GroupEntries;
import dev.imb11.sounds.gui.entry.ItemEntries;
import dev.imb11.sounds.gui.entry.ScreenEntries;
import dev.imb11.sounds.gui.entry.SoundEntries;
import dev.imb11.sounds.gui.entry.SoundOptions;
import dev.imb11.sounds.gui.preview.PreviewGalleryScreen;
import dev.imb11.sounds.gui.profile.ProfileChoiceScreens;
import dev.imb11.sounds.gui.profile.ProfilesScreen;
//? if >=26.3 {
import com.mojang.blaze3d.Blaze3D;
import java.net.URI;
//?}
import dev.imb11.mru.LoaderUtils;
import dev.imb11.mru.yacl.entry.Entry;
import dev.imb11.mru.yacl.entry.EntryCategory;
import dev.imb11.mru.yacl.entry.EntrySection;
import dev.imb11.sounds.config.ChatSoundsConfig;
import dev.imb11.sounds.config.EventSoundsConfig;
import dev.imb11.sounds.config.ModConfig;
import dev.imb11.sounds.config.Profiles;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.config.WorldSoundsConfig;
import dev.imb11.sounds.dynamic.BlockSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSounds;
import dev.imb11.sounds.dynamic.SoundGroup;
import dev.imb11.sounds.dynamic.TagPairHelper;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class SoundsConfigScreen {
    public static Screen create(@Nullable Screen parent) {
        return create(parent, null);
    }

    private static Screen create(@Nullable Screen parent, @Nullable SoundGroup selected) {
        if (Profiles.isLegacy()) {
            return ProfileChoiceScreens.update(parent);
        }

        List<BlockSoundGroup> blocks = TagPairHelper.getGroups();
        List<DynamicSoundGroup<Item>> items = DynamicSounds.ITEMS.getGroups();
        List<DynamicSoundGroup<MenuType<?>>> screens = DynamicSounds.SCREENS.getGroups();
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("sounds.config.static"))
                .category(groups("blocks", new BlockEntries(blocks, group -> reopen(parent, 0, group)), selected, parent))
                .category(groups("items", new ItemEntries(items, group -> reopen(parent, 1, group)), selected, parent))
                .category(groups("screens", new ScreenEntries(screens, group -> reopen(parent, 2, group)), selected, parent))
                .category(category("inventory", inventory(), parent))
                .category(category("actions", actions(), parent))
                .category(category("chat", chat(), parent))
                .category(general(parent))
                .save(() -> Profiles.save(Stream.of(blocks, items, screens).<SoundGroup>flatMap(List::stream).toList()))
                .build()
                .generateScreen(parent);
    }

    private static void reopen(@Nullable Screen parent, int tab, @Nullable SoundGroup selected) {
        Minecraft minecraft = Minecraft.getInstance();
        Screen screen = create(parent, selected);
        minecraft.gui.setScreen(screen);
        ((YACLScreen) screen).tabNavigationBar.selectTab(tab, false);
    }

    private static EntryCategory groups(String id, GroupEntries<?> entries, @Nullable SoundGroup selected, @Nullable Screen parent) {
        EntryCategory category = category(id, entries.sections(), parent);
        Entry entry = selected == null ? null : entries.entry(selected.id());
        if (entry != null) {
            category.select(entry);
        }
        return category;
    }

    private static EntryCategory category(String id, List<EntrySection> sections, @Nullable Screen parent) {
        return new EntryCategory(Component.translatable("sounds.config.tab." + id), sections, new EntryCategory.FooterButton(
                () -> Component.translatable("sounds.config.profile", Profiles.name(Profiles.active())),
                screen -> openProfiles(parent)
        ));
    }

    private static EntrySection section(String id, List<Entry> entries) {
        return new EntrySection(Component.translatable("sounds.config.section." + id), entries, false);
    }

    private static List<EntrySection> inventory() {
        UISoundsConfig config = SoundsConfig.get(UISoundsConfig.class);
        UISoundsConfig defaults = SoundsConfig.getDefaults(UISoundsConfig.class);
        return List.of(
                section("hotbar", List.of(
                        SoundEntries.sound(config.hotbarScrollSoundEffect, defaults.hotbarScrollSoundEffect),
                        SoundEntries.sound(config.hotbarPickSoundEffect, defaults.hotbarPickSoundEffect),
                        SoundEntries.toggle("ignoreEmptyHotbarSlots", defaults.ignoreEmptyHotbarSlots, () -> config.ignoreEmptyHotbarSlots, value -> config.ignoreEmptyHotbarSlots = value)
                )),
                section("items", List.of(
                        SoundEntries.sound(config.itemClickSoundEffect, defaults.itemClickSoundEffect),
                        SoundEntries.sound(config.itemDragSoundEffect, defaults.itemDragSoundEffect),
                        SoundEntries.sound(config.itemDropSoundEffect, defaults.itemDropSoundEffect),
                        SoundEntries.sound(config.itemCopySoundEffect, defaults.itemCopySoundEffect),
                        SoundEntries.sound(config.itemDeleteSoundEffect, defaults.itemDeleteSoundEffect),
                        SoundEntries.toggle("ignoreEmptyInventorySlots", defaults.ignoreEmptyInventorySlots, () -> config.ignoreEmptyInventorySlots, value -> config.ignoreEmptyInventorySlots = value),
                        SoundEntries.toggle("enableDynamicItemSounds", defaults.enableDynamicItemSounds, () -> config.enableDynamicItemSounds, value -> config.enableDynamicItemSounds = value),
                        SoundEntries.cooldown("itemSoundCooldown",
                                cooldownToggle(defaults.enableItemSoundCooldown, () -> config.enableItemSoundCooldown, value -> config.enableItemSoundCooldown = value),
                                SoundOptions.cooldown("itemSoundCooldown", defaults.itemSoundCooldown, () -> config.itemSoundCooldown, value -> config.itemSoundCooldown = value))
                )),
                section("screens", List.of(
                        SoundEntries.sound(config.inventoryOpenSoundEffect, defaults.inventoryOpenSoundEffect),
                        SoundEntries.sound(config.inventoryCloseSoundEffect, defaults.inventoryCloseSoundEffect),
                        SoundEntries.sound(config.inventoryScrollSoundEffect, defaults.inventoryScrollSoundEffect)
                ))
        );
    }

    private static List<EntrySection> actions() {
        WorldSoundsConfig config = SoundsConfig.get(WorldSoundsConfig.class);
        WorldSoundsConfig defaults = SoundsConfig.getDefaults(WorldSoundsConfig.class);
        return List.of(
                section("combat", List.of(
                        SoundEntries.sound(config.swordSwooshSoundEffect, defaults.swordSwooshSoundEffect),
                        SoundEntries.sound(config.bowPullSoundEffect, defaults.bowPullSoundEffect),
                        SoundEntries.toggle("enableEnderpearlVariety", defaults.enableEnderpearlVariety, () -> config.enableEnderpearlVariety, value -> config.enableEnderpearlVariety = value)
                )),
                section("mechanics", List.of(
                        SoundEntries.sound(config.repeaterUseSoundEffect, defaults.repeaterUseSoundEffect),
                        SoundEntries.sound(config.daylightDetectorUseSoundEffect, defaults.daylightDetectorUseSoundEffect),
                        SoundEntries.sound(config.jukeboxUseSoundEffect, defaults.jukeboxUseSoundEffect),
                        SoundEntries.sound(config.furnaceMinecartFuelSoundEffect, defaults.furnaceMinecartFuelSoundEffect)
                )),
                section("world", List.of(
                        SoundEntries.sound(config.plantPotFillSoundEffect, defaults.plantPotFillSoundEffect),
                        SoundEntries.sound(config.cakeEatSoundEffect, defaults.cakeEatSoundEffect),
                        SoundEntries.sound(config.frostWalkerSoundEffect, defaults.frostWalkerSoundEffect),
                        SoundEntries.sound(config.leadSnappingSoundEffect, defaults.leadSnappingSoundEffect)
                ))
        );
    }

    private static List<EntrySection> chat() {
        ChatSoundsConfig chat = SoundsConfig.get(ChatSoundsConfig.class);
        ChatSoundsConfig chatDefaults = SoundsConfig.getDefaults(ChatSoundsConfig.class);
        UISoundsConfig ui = SoundsConfig.get(UISoundsConfig.class);
        UISoundsConfig uiDefaults = SoundsConfig.getDefaults(UISoundsConfig.class);
        EventSoundsConfig events = SoundsConfig.get(EventSoundsConfig.class);
        EventSoundsConfig eventDefaults = SoundsConfig.getDefaults(EventSoundsConfig.class);

        ListOption<String> keywords = ListOption.<String>createBuilder()
                .name(Component.translatable("sounds.config.mentionKeywords.option"))
                .description(OptionDescription.of(Component.translatable("sounds.config.mentionKeywords.option.description")))
                .binding(List.copyOf(chatDefaults.mentionKeywords), () -> List.copyOf(chat.mentionKeywords), value -> chat.mentionKeywords = new ArrayList<>(value))
                .controller(StringControllerBuilder::create)
                .initial("")
                .build();

        Option<Boolean> cooldownEnabled = cooldownToggle(chatDefaults.enableChatSoundCooldown, () -> chat.enableChatSoundCooldown, value -> chat.enableChatSoundCooldown = value);
        Option<Float> cooldown = SoundOptions.cooldown("chatSoundCooldown", chatDefaults.chatSoundCooldown, () -> chat.chatSoundCooldown, value -> chat.chatSoundCooldown = value);
        if (LoaderUtils.isModInstalled("chatpatches")) {
            cooldownEnabled.setAvailable(false);
            cooldown.setAvailable(false);
        }

        return List.of(
                section("messaging", List.of(
                        SoundEntries.sound(chat.messageSoundEffect, chatDefaults.messageSoundEffect),
                        SoundEntries.sound(chat.mentionSoundEffect, chatDefaults.mentionSoundEffect, keywords),
                        SoundEntries.sound(ui.typingSoundEffect, uiDefaults.typingSoundEffect),
                        SoundEntries.toggle("ignoreSystemChats", chatDefaults.ignoreSystemChats, () -> chat.ignoreSystemChats, value -> chat.ignoreSystemChats = value),
                        SoundEntries.cooldown("chatSoundCooldown", cooldownEnabled, cooldown)
                )),
                section("effects", List.of(
                        SoundEntries.sound(events.positiveStatusEffectGainSoundEffect, eventDefaults.positiveStatusEffectGainSoundEffect),
                        SoundEntries.sound(events.positiveStatusEffectLoseSoundEffect, eventDefaults.positiveStatusEffectLoseSoundEffect),
                        SoundEntries.sound(events.negativeStatusEffectGainSoundEffect, eventDefaults.negativeStatusEffectGainSoundEffect),
                        SoundEntries.sound(events.negativeStatusEffectLoseSoundEffect, eventDefaults.negativeStatusEffectLoseSoundEffect),
                        SoundEntries.toggle("ignoreSilencedStatusEffects", eventDefaults.ignoreSilencedStatusEffects, () -> events.ignoreSilencedStatusEffects, value -> events.ignoreSilencedStatusEffects = value)
                ))
        );
    }

    private static ConfigCategory general(@Nullable Screen parent) {
        ModConfig config = SoundsConfig.get(ModConfig.class);
        ModConfig defaults = SoundsConfig.getDefaults(ModConfig.class);
        ConfigCategory.Builder category = ConfigCategory.createBuilder()
                .name(Component.translatable("sounds.config.tab.general"))
                .option(SoundOptions.slider(
                        Component.translatable("sounds.config.option.globalVolume"),
                        SoundEntries.description("globalVolume"),
                        SoundOptions::percentage,
                        defaults.globalVolume, () -> config.globalVolume, value -> config.globalVolume = value))
                .option(SoundOptions.toggle(
                        Component.translatable("sounds.config.option.hideSoundsButtonInSoundMenu"),
                        SoundEntries.description("hideSoundsButtonInSoundMenu"),
                        defaults.hideSoundsButtonInSoundMenu, () -> config.hideSoundsButtonInSoundMenu, value -> config.hideSoundsButtonInSoundMenu = value))
                .option(ButtonOption.createBuilder()
                        .name(Component.translatable("sounds.config.profiles"))
                        .description(OptionDescription.of(Component.translatable("sounds.config.profiles.description")))
                        .text(Component.translatable("sounds.config.open"))
                        .action(screen -> {
                            if (!screen.pendingChanges()) {
                                openProfiles(parent);
                            }
                        })
                        .build())
                .option(link("discord", "https://discord.imb11.dev/"));
        if (LoaderUtils.isDevelopmentEnvironment()) {
            Minecraft minecraft = Minecraft.getInstance();
            category.option(ButtonOption.createBuilder()
                    .name(Component.literal("Preview gallery"))
                    .text(Component.translatable("sounds.config.open"))
                    .action(screen -> minecraft.gui.setScreen(new PreviewGalleryScreen(screen)))
                    .build());
            category.option(ButtonOption.createBuilder()
                    .name(Component.literal("Show onboarding"))
                    .text(Component.translatable("sounds.config.open"))
                    .action(screen -> minecraft.gui.setScreen(ProfileChoiceScreens.firstLaunch(() -> minecraft.gui.setScreen(create(parent)))))
                    .build());
        }
        return category.build();
    }

    private static Option<Boolean> cooldownToggle(boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return SoundOptions.toggle(
                Component.translatable("sounds.config.cooldown.enabled"),
                OptionDescription.of(Component.translatable("sounds.config.cooldown.enabled.description")),
                defaultValue, getter, setter
        );
    }

    private static ButtonOption link(String id, String url) {
        return ButtonOption.createBuilder()
                .name(Component.translatable("sounds.config." + id))
                .description(OptionDescription.of(Component.translatable("sounds.config." + id + ".description")))
                .text(Component.translatable("sounds.config.open"))
                //? if >=26.3 {
                .action(screen -> Blaze3D.openUri(URI.create(url)))
                //?} else {
                /*.action(screen -> Util.getPlatform().openUri(url))
                *///?}
                .build();
    }

    private static void openProfiles(@Nullable Screen parent) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new ProfilesScreen(parent));
    }
}
