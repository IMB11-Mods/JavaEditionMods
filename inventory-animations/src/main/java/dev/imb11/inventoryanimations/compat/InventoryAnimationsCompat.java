package dev.imb11.inventoryanimations.compat;

import dev.imb11.mru.LoaderUtils;

import java.util.Map;

public final class InventoryAnimationsCompat {
    public static final Map<String, String> MOD_IDS = Map.ofEntries(
            Map.entry("advancementplaques", "advancementplaques"),
            Map.entry("blurplus", "blur"),
            Map.entry("colossalchests", "colossalchests"),
            Map.entry("emi", "emi"),
            Map.entry("immersiveui", "immersiveui"),
            //~ if >=26 'eg-inventory-blur' -> 'eg_inventory_blur'
            Map.entry("inventoryblur", "eg_inventory_blur"),
            //~ if >=26 '"inventory_tabs")' -> '"inventorytabs")'
            Map.entry("inventorytabs", "inventorytabs"),
            Map.entry("jei", "jei"),
            Map.entry("legendarytooltips", "legendarytooltips"),
            Map.entry("packedup", "packedup"),
            Map.entry("polytone", "polytone"),
            Map.entry("rechiseled", "rechiseled"),
            Map.entry("rei", "roughlyenoughitems"),
            Map.entry("sophisticated", "sophisticatedbackpacks"),
            Map.entry("storagedrawers", "storagedrawers"),
            Map.entry("stylisheffects", "stylisheffects"),
            Map.entry("trashslot", "trashslot"),
            Map.entry("travelersbackpack", "travelersbackpack"),
            //~ if >=26 '"trinkets")' -> '"trinkets_updated")'
            Map.entry("trinkets", "trinkets_updated"),
            Map.entry("wthit", "wthit"),
            Map.entry("wynntils", "wynntils")
    );

    public static boolean isLoaded(String alias) {
        return LoaderUtils.isModInstalled(MOD_IDS.get(alias));
    }
}
