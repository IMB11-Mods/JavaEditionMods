package dev.imb11.snow.client.frost.compat;

import cc.cassian.mru.Platform;
import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBlockColorOverrideEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBlockStateWrapperCreatedEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiEventParam;
import dev.imb11.snow.client.frost.FrostWeather;
import dev.imb11.snow.client.frost.LeafFrost;
import net.minecraft.core.Holder;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class DistantHorizonsCompat {
    private static final boolean LOADED = Platform.INSTANCE.isLoaded("distanthorizons");
    private static volatile boolean frosted;
    private static volatile boolean frostableLods;

    public static void init() {
        if (LOADED) {
            Access.register();
        }
    }

    public static void levelChanged() {
        frostableLods = false;
        frosted = shouldFrost();
    }

    public static void tick() {
        if (!LOADED || frosted == shouldFrost()) {
            return;
        }

        frosted = !frosted;
        if (frostableLods) {
            Access.reload();
        }
    }

    private static boolean shouldFrost() {
        return FrostWeather.INSTANCE.progress() >= 0.5F;
    }

    private static final class Access {
        private static void register() {
            DhApiEventRegister.on(DhApiBlockStateWrapperCreatedEvent.class, new AllowLeafColors());
            DhApiEventRegister.on(DhApiBlockColorOverrideEvent.class, new FrostLeaves());
        }

        private static void reload() {
            DhApi.Delayed.renderProxy.reloadRenderDataCache();
        }
    }

    private static final class AllowLeafColors extends DhApiBlockStateWrapperCreatedEvent {
        @Override
        public void blockStateWrapperCreated(DhApiEventParam<EventParam> event) {
            if (event.value.getBlockStateWrapper().getWrappedMcObject() instanceof BlockState state && state.getBlock() instanceof LeavesBlock) {
                event.value.setAllowApiColorOverride(true);
            }
        }
    }

    private static final class FrostLeaves extends DhApiBlockColorOverrideEvent {
        @Override
        @SuppressWarnings("unchecked")
        public void onBlockColorOverridden(DhApiEventParam<EventParam> event) {
            EventParam param = event.value;
            if (!(param.getBlockStateWrapper().getWrappedMcObject() instanceof BlockState state) || !(param.getBiomeWrapper().getWrappedMcObject() instanceof Holder<?> biome)) {
                return;
            }

            float weight = LeafFrost.biomeWeight((Holder<Biome>) biome, state, param.getBlockPosY());
            if (weight <= 0.0F) {
                return;
            }

            frostableLods = true;
            if (frosted) {
                int untinted = param.getBaseColorAsInt();
                param.setColor(
                        Mth.lerpInt(weight, param.getRed(), ARGB.red(untinted)),
                        Mth.lerpInt(weight, param.getGreen(), ARGB.green(untinted)),
                        Mth.lerpInt(weight, param.getBlue(), ARGB.blue(untinted))
                );
            }
        }
    }
}
