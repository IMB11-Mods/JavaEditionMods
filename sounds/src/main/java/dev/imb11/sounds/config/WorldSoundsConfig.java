package dev.imb11.sounds.config;

import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.imb11.sounds.sound.CustomSounds;
import dev.imb11.sounds.sound.context.ItemStackSoundContext;
import dev.imb11.sounds.sound.context.RepeaterSoundContext;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public class WorldSoundsConfig extends ConfigGroup<WorldSoundsConfig> {
    /// == MECHANICS == ///
    @SerialEntry
    public DynamicConfiguredSound<Integer, RepeaterSoundContext> repeaterUseSoundEffect = new DynamicConfiguredSound<>("repeaterUse", CustomSounds.REPEATER_CLICK, true, 0.95F, 0.3F, true);
    @SerialEntry
    public ConfiguredSound jukeboxUseSoundEffect = new ConfiguredSound("jukeboxUse", SoundEvents.NOTE_BLOCK_BASEDRUM, true, 0.8F, 0.75F);
    @SerialEntry
    public ConfiguredSound daylightDetectorUseSoundEffect = new ConfiguredSound("daylightDetectorUse", CustomSounds.DAYLIGHT_DETECTOR_USE, true, 0.8F, 0.45F);
    @SerialEntry
    public ConfiguredSound furnaceMinecartFuelSoundEffect = new ConfiguredSound("furnaceMinecartFuel", CustomSounds.FURNACE_MINECART_USE, true, 1.9F, 0.2F);

    /// == ACTIONS == ///
    @SerialEntry
    public ConfiguredSound swordSwooshSoundEffect = new ConfiguredSound("swordSwoosh", CustomSounds.ITEM_SWORD_SWOOSH, true, 1.3F, 0.3F);
    @SerialEntry
    public ConfiguredSound frostWalkerSoundEffect = new ConfiguredSound("frostWalker", SoundEvents.POWDER_SNOW.fallSound().orElseThrow().value(), true, 2.0F, 0.5F);
    @SerialEntry
    //~ if >=26 'LEASH_KNOT_BREAK' -> 'LEAD_BREAK'
    public ConfiguredSound leadSnappingSoundEffect = new ConfiguredSound("leadSnapping", SoundEvents.LEAD_BREAK, true, 1.0F, 0.5F);
    @SerialEntry
    public ConfiguredSound bowPullSoundEffect = new ConfiguredSound("bowPull", SoundEvents.CROSSBOW_LOADING_MIDDLE, true, 1.0F, 0.25F);
    @SerialEntry
    public DynamicConfiguredSound<ItemStack, ItemStackSoundContext> plantPotFillSoundEffect = new DynamicConfiguredSound<>("plantPotFill", SoundEvents.GRASS.placeSound().orElseThrow().value(), true, 1.1F, 0.4F, true);
    @SerialEntry
    public ConfiguredSound cakeEatSoundEffect = new ConfiguredSound("cakeEat", SoundEvents.GENERIC_EAT, true, 1.2F, 0.7F);
    @SerialEntry
    public boolean enableEnderpearlVariety = true;
    @SerialEntry
    public boolean disableBlocksEntirely = false;
    @SerialEntry
    public List<String> ignoredBlocks = new ArrayList<>();

    public WorldSoundsConfig() {
        super(WorldSoundsConfig.class);
    }

    @Override
    public String getID() {
        return "world";
    }
}
