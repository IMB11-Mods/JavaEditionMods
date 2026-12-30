package dev.imb11.sounds.gui.preview;

import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import dev.imb11.sounds.gui.preview.impl.BlockPreview;
import dev.imb11.sounds.gui.preview.impl.ChatPreviews;
import dev.imb11.sounds.gui.preview.impl.CombatPreviews;
import dev.imb11.sounds.gui.preview.impl.HotbarPreviews;
import dev.imb11.sounds.gui.preview.impl.InventoryPreviews;
import dev.imb11.sounds.gui.preview.impl.MobEffectPreviews;
import dev.imb11.sounds.gui.preview.impl.OptionsPreviews;
import dev.imb11.sounds.gui.preview.impl.RedstonePreviews;
import dev.imb11.sounds.gui.preview.impl.WorldPreviews;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class Previews {
    private static final Map<String, Supplier<Preview>> PREVIEWS = new LinkedHashMap<>();

    static {
        PREVIEWS.put("profileMinimal", HotbarPreviews::minimalProfile);
        PREVIEWS.put("profileRecommended", WorldPreviews::walkOnBlocks);
        PREVIEWS.put("profileCustom", OptionsPreviews::volumeAndPitch);
        PREVIEWS.put("hotbarScroll", HotbarPreviews::scroll);
        PREVIEWS.put("hotbarPick", HotbarPreviews::pickBlocks);
        PREVIEWS.put("ignoreEmptyHotbarSlots", HotbarPreviews::emptySlots);
        PREVIEWS.put("itemPick", InventoryPreviews::pick);
        PREVIEWS.put("itemDrag", InventoryPreviews::drag);
        PREVIEWS.put("itemDrop", WorldPreviews::dropItem);
        PREVIEWS.put("itemCopy", InventoryPreviews::copy);
        PREVIEWS.put("itemDelete", InventoryPreviews::delete);
        PREVIEWS.put("ignoreEmptyInventorySlots", InventoryPreviews::emptySlots);
        PREVIEWS.put("enableDynamicItemSounds", InventoryPreviews::itemTypes);
        PREVIEWS.put("ignoredItems", InventoryPreviews::ignoredItems);
        PREVIEWS.put("itemSoundCooldown", InventoryPreviews::quickMove);
        PREVIEWS.put("inventoryOpen", () -> InventoryPreviews.chest(true));
        PREVIEWS.put("inventoryClose", () -> InventoryPreviews.chest(false));
        PREVIEWS.put("inventoryScroll", InventoryPreviews::scroll);
        PREVIEWS.put("swordSwoosh", CombatPreviews::swingSword);
        PREVIEWS.put("bowPull", CombatPreviews::shootBow);
        PREVIEWS.put("enableEnderpearlVariety", CombatPreviews::throwEnderPearls);
        PREVIEWS.put("repeaterUse", RedstonePreviews::useRepeater);
        PREVIEWS.put("daylightDetectorUse", RedstonePreviews::useDaylightDetector);
        PREVIEWS.put("jukeboxUse", RedstonePreviews::useJukebox);
        PREVIEWS.put("furnaceMinecartFuel", RedstonePreviews::fuelFurnaceMinecart);
        PREVIEWS.put("plantPotFill", WorldPreviews::fillFlowerPot);
        PREVIEWS.put("cakeEat", WorldPreviews::eatCake);
        PREVIEWS.put("frostWalker", WorldPreviews::frostWalker);
        PREVIEWS.put("leadSnapping", WorldPreviews::snapLead);
        PREVIEWS.put("message", ChatPreviews::message);
        PREVIEWS.put("mention", ChatPreviews::mention);
        PREVIEWS.put("typing", ChatPreviews::typing);
        PREVIEWS.put("ignoreSystemChats", ChatPreviews::systemMessages);
        PREVIEWS.put("chatSoundCooldown", ChatPreviews::burst);
        PREVIEWS.put("positiveStatusEffectGain", MobEffectPreviews::gainPositive);
        PREVIEWS.put("positiveStatusEffectLose", MobEffectPreviews::losePositive);
        PREVIEWS.put("negativeStatusEffectGain", MobEffectPreviews::gainNegative);
        PREVIEWS.put("negativeStatusEffectLose", MobEffectPreviews::loseNegative);
        PREVIEWS.put("ignoreSilencedStatusEffects", MobEffectPreviews::silenced);
        PREVIEWS.put("globalVolume", OptionsPreviews::globalVolume);
        PREVIEWS.put("hideSoundsButtonInSoundMenu", OptionsPreviews::soundsButton);
    }

    public static Set<String> ids() {
        return PREVIEWS.keySet();
    }

    public static Preview get(String id) {
        return PREVIEWS.get(id).get().speaker(subject -> PreviewSounds.play(id, subject));
    }

    public static BlockPreview block(BlockState state, BlockSoundType action) {
        BlockPreview preview = new BlockPreview(state, action);
        preview.speaker(subject -> PreviewSounds.playBlock(preview.state(), (BlockSoundType) subject));
        return preview;
    }
}
