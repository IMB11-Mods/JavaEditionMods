package dev.imb11.sounds.sound;

import com.mojang.serialization.Codec;
import dev.imb11.sounds.SoundsClient;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class RemovedSounds {
    private static final Map<Identifier, Identifier> REPLACEMENTS = Map.ofEntries(
            Map.entry("ui.inventory.scroll", "block.note_block.hat"),
            Map.entry("ui.inventory.pick", "block.stone.hit"),
            Map.entry("ui.inventory.copy", "block.lava.extinguish"),
            Map.entry("ui.inventory.delete", "block.lava.extinguish"),
            Map.entry("ui.inventory.drop", "entity.egg.throw"),
            Map.entry("event.status_effect.gain_positive", "item.trident.thunder"),
            Map.entry("event.status_effect.gain_negative", "entity.illusioner.mirror_move"),
            Map.entry("event.status_effect.lose", "item.trident.riptide_1"),
            Map.entry("item.dynamic.crop_food", "block.crop.break"),
            Map.entry("item.dynamic.soup", "entity.mooshroom.milk"),
            Map.entry("item.dynamic.meat_and_fish", "entity.puffer_fish.flop"),
            Map.entry("block.wood.hit", "block.wood.hit"),
            Map.entry("block.bamboo_wood.hit", "block.bamboo_wood.hit"),
            Map.entry("item.axe.strip", "item.axe.strip"),
            Map.entry("block.smithing_table.open", "entity.iron_golem.step"),
            Map.entry("block.anvil.fall", "block.stone.hit"),
            Map.entry("block.trial_spawner.spawn_item_begin", "block.trial_spawner.spawn_item_begin"),
            Map.entry("item.wind_charge.dynamic", "entity.wind_charge.wind_burst"),
            Map.entry("item.armor.equip_chain", "item.armor.equip_chain"),
            Map.entry("item.armor.equip_copper", "item.armor.equip_copper"),
            Map.entry("item.armor.equip_diamond", "item.armor.equip_diamond"),
            Map.entry("item.armor.equip_elytra", "item.armor.equip_elytra"),
            Map.entry("item.armor.equip_generic", "item.armor.equip_generic"),
            Map.entry("item.armor.equip_gold", "item.armor.equip_gold"),
            Map.entry("item.armor.equip_iron", "item.armor.equip_iron"),
            Map.entry("item.armor.equip_leather", "item.armor.equip_leather"),
            Map.entry("item.armor.equip_netherite", "item.armor.equip_netherite"),
            Map.entry("item.armor.equip_turtle", "item.armor.equip_turtle"),
            Map.entry("item.armor.equip_wolf", "item.armor.equip_wolf"),
            Map.entry("block.enchantment_table.use", "block.end_portal_frame.fill"),
            Map.entry("item.bottle.fill", "item.bottle.fill"),
            Map.entry("block.wool.hit", "block.wool.hit"),
            Map.entry("item.trident", "item.trident.hit"),
            Map.entry("item.bow", "entity.arrow.shoot"),
            Map.entry("block.stone.place", "block.stone.place"),
            Map.entry("block.amethyst_block.resonate", "block.amethyst_block.resonate"),
            Map.entry("block.anvil.use", "block.anvil.land"),
            Map.entry("item.flintandsteel.use", "item.flintandsteel.use"),
            Map.entry("block.smoker.use", "block.campfire.crackle"),
            Map.entry("block.furnace.use", "block.fire.ambient"),
            Map.entry("block.lectern.use", "item.book.page_turn"),
            Map.entry("block.stonecutter.use", "ui.stonecutter.take_result"),
            Map.entry("block.cartography_table.use", "ui.cartography_table.take_result"),
            Map.entry("block.brewing_stand.use", "item.bottle.empty"),
            Map.entry("block.loom.use", "block.tripwire.detach"),
            Map.entry("item.bowl.dynamic", "block.bamboo_sapling.hit"),
            Map.entry("item.fishing_rods.dynamic", "block.pointed_dripstone.drip_water_into_cauldron"),
            Map.entry("item.dye.dynamic", "item.dye.use"),
            Map.entry("item.paper.dynamic", "item.book.page_turn"),
            Map.entry("item.fireworks.dynamic", "block.bamboo_sapling.hit"),
            Map.entry("item.ingots.dynamic", "block.stone.place"),
            Map.entry("item.shiny_metals.dynamic", "block.amethyst_block.hit"),
            Map.entry("item.minecarts.dynamic", "block.metal_pressure_plate.click_on"),
            Map.entry("item.dirty_metals.dynamic", "block.gravel.hit"),
            Map.entry("item.shards.dynamic", "block.decorated_pot.hit"),
            Map.entry("item.egg.dynamic", "block.sniffer_egg.plop"),
            Map.entry("item.bone.dynamic", "block.bone_block.hit"),
            Map.entry("item.sculk.dynamic", "block.sculk.hit"),
            Map.entry("item.bucket.dynamic", "item.bucket.fill"),
            Map.entry("item.wet_mob_drops.dynamic", "block.slime_block.hit")
    ).entrySet().stream().collect(Collectors.toMap(entry -> SoundsClient.id(entry.getKey()), entry -> Identifier.withDefaultNamespace(entry.getValue())));

    public static final Codec<Identifier> CODEC = Identifier.CODEC.xmap(id -> REPLACEMENTS.getOrDefault(id, id), Function.identity());
}
