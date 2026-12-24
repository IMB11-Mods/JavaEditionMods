package dev.imb11.inventoryanimations.compat;

import cc.cassian.mru.Platform;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class InventoryAnimationsMixinPlugin implements IMixinConfigPlugin {
    private static final Map<String, List<String>> MIXINS = Map.of(
            "emi", List.of("EmiScreenManagerMixin"),
            "jei", List.of("GuiEventHandlerMixin"),
            "polytone", List.of("SlotifyScreenMixin"),
            "rei", List.of("ScreenOverlayImplMixin")
    );

    @Override
    public List<String> getMixins() {
        List<String> mixins = new ArrayList<>();
        MIXINS.forEach((alias, names) -> {
            if (!Platform.INSTANCE.isLoadingLoaded(InventoryAnimationsCompat.MOD_IDS.get(alias))) return;
            for (String name : names) {
                String mixin = "compat." + alias + "." + name;
                if (InventoryAnimationsMixinPlugin.class.getClassLoader().getResource("dev/imb11/inventoryanimations/mixin/" + mixin.replace('.', '/') + ".class") != null) {
                    mixins.add(mixin);
                }
            }
        });
        return mixins;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
