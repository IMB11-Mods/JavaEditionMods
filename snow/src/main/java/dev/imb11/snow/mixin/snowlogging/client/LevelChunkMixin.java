//? if fabric && <26 {
/*package dev.imb11.snow.mixin.snowlogging.client;

import dev.imb11.snow.snowlogging.SnowloggedPlants;
import dev.imb11.snow.snowlogging.Snowlogging;
import dev.imb11.snow.snowlogging.SnowloggingAttachment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin extends ChunkAccess {
    private LevelChunkMixin() {
        super(null, null, null, null, 0, null, null);
    }

    @Shadow
    public abstract Level getLevel();

    @Override
    public <A> @Nullable A setAttached(AttachmentType<A> type, @Nullable A value) {
        A previous = super.setAttached(type, value);
        if (type == SnowloggingAttachment.TYPE && this.getLevel().isClientSide()) {
            Snowlogging.listener().plantsChanged(this.getLevel(), (SnowloggedPlants) previous, (SnowloggedPlants) value);
        }

        return previous;
    }
}
*///?}
