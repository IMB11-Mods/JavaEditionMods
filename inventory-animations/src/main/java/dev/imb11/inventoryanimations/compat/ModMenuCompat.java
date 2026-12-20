/*? if fabric {*/
package dev.imb11.inventoryanimations.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.imb11.inventoryanimations.config.InventoryAnimationsConfig;

public class ModMenuCompat implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> InventoryAnimationsConfig.getInstance().generateScreen(parent);
    }
}
/*?}*/
