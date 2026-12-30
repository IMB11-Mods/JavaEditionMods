package dev.imb11.sounds.dynamic;

import dev.imb11.mru.RegistryUtils;
import net.minecraft.resources.Identifier;

import java.util.function.Function;
//? if >=26.4 {
import java.util.Optional;
import net.minecraft.core.Holder;
//?}
import net.minecraft.sounds.SoundEvent;
//~ if >=26.4 'block.SoundType' -> 'block.sounds.BlockSoundSet'
import net.minecraft.world.level.block.sounds.BlockSoundSet;

public class DynamicSoundHelper {
    public enum BlockSoundType {
        //? if >=26.4 {
        PLACE(t -> getId(t.placeSound())),
        HIT(t -> getId(t.hitSound())),
        BREAK(t -> getId(t.breakSound())),
        FALL(t -> getId(t.fallSound())),
        STEP(t -> getId(t.stepSound()));
        //?} else {
        /*PLACE(t -> RegistryUtils.getId(t.getPlaceSound())),
        HIT(t -> RegistryUtils.getId(t.getHitSound())),
        BREAK(t -> RegistryUtils.getId(t.getBreakSound())),
        FALL(t -> RegistryUtils.getId(t.getFallSound())),
        STEP(t -> RegistryUtils.getId(t.getStepSound()));
        *///?}

        //~ if >=26.4 'SoundType,' -> 'BlockSoundSet,'
        private final Function<BlockSoundSet, Identifier> transformer;

        //~ if >=26.4 'SoundType,' -> 'BlockSoundSet,'
        BlockSoundType(Function<BlockSoundSet, Identifier> transformer) {
            this.transformer = transformer;
        }

        //~ if >=26.4 'SoundType,' -> 'BlockSoundSet,'
        public Function<BlockSoundSet, Identifier> getTransformer() {
            return transformer;
        }
    }

    //? if >=26.4 {
    private static Identifier getId(Optional<Holder<SoundEvent>> sound) {
        return sound.map(holder -> RegistryUtils.getId(holder.value())).orElse(Identifier.withDefaultNamespace("intentionally_empty"));
    }
    //?}
}
