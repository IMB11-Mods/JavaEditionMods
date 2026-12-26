package dev.imb11.mru.worldconfigs;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import sun.reflect.ReflectionFactory;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;

public class ActorLevel extends ServerLevel {
    public static final int GROUND = 64;
    private static final ServerScoreboard SCOREBOARD = new ServerScoreboard(null);
    private static final RegistryAccess REGISTRIES = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    private static final WorldBorder BORDER = new WorldBorder();

    ClientLevel.ClientLevelData data;
    private ActorChunk chunk;
    private int entities;

    ActorLevel() {
        //? if >=26.4 {
        super(null, null, null, null, null, null, null, false);
        //?} else if >=26 {
        /*super(null, null, null, null, null, null, false, 0, null, false);
        *///?} else {
        /*super(null, null, null, null, null, null, null, false, 0, null, false, null);
        *///?}
    }

    public static ActorLevel create() {
        return allocate(ActorLevel.class);
    }

    static <T extends ActorLevel> T allocate(Class<T> type) {
        try {
            T level = type.cast(ReflectionFactory.getReflectionFactory()
                .newConstructorForSerialization(type, Object.class.getDeclaredConstructor())
                .newInstance());
            level.data = new ClientLevel.ClientLevelData(Difficulty.NORMAL, false, false);
            ((ActorLevel) level).chunk = ActorChunk.create(level);
            for (Field field : Level.class.getDeclaredFields()) {
                if (field.getType() == RandomSource.class) {
                    field.setAccessible(true);
                    field.set(level, RandomSource.create());
                } else if (NeighborUpdater.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(level, new CollectingNeighborUpdater(level, 1000000));
                }
            }
            return level;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public int getHeight(Heightmap.Types type, int x, int z) {
        return GROUND;
    }

    @Override
    public int getHeight() {
        return 384;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return Blocks.AIR.defaultBlockState();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public boolean hasChunk(int x, int z) {
        return true;
    }

    @Override
    public ChunkAccess getChunk(int x, int z, ChunkStatus status, boolean load) {
        return chunk;
    }

    @Override
    public boolean isLoaded(BlockPos pos) {
        return true;
    }

    @Override
    public boolean addFreshEntity(Entity entity) {
        return false;
    }

    @Override
    public List<ServerPlayer> players() {
        return List.of();
    }

    @Override
    public List<Entity> getEntities(Entity except, AABB box, Predicate<? super Entity> filter) {
        return List.of();
    }

    @Override
    public <T extends Entity> void getEntities(EntityTypeTest<Entity, T> type, AABB box, Predicate<? super T> filter, List<? super T> found, int limit) {
    }

    @Override
    public void gameEvent(Holder<GameEvent> event, Vec3 pos, GameEvent.Context context) {
    }

    @Override
    public ServerScoreboard getScoreboard() {
        return SCOREBOARD;
    }

    @Override
    public long getGameTime() {
        return data.getGameTime();
    }

    @Override
    public LevelData getLevelData() {
        return data;
    }

    @Override
    public RegistryAccess registryAccess() {
        return REGISTRIES;
    }

    @Override
    public FeatureFlagSet enabledFeatures() {
        return FeatureFlags.VANILLA_SET;
    }

    @Override
    public WorldBorder getWorldBorder() {
        return BORDER;
    }

    //? neoforge {
    /*@Override
    public void invalidateCapabilities(BlockPos pos) {
    }
    *///?}

    //? if >=26 {
    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public void playSeededSound(@Nullable Entity except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) {
    }

    @Override
    public void levelEvent(@Nullable Entity source, int type, BlockPos pos, int data) {
    }

    @Override
    public int getNextEntityId() {
        return ++entities;
    }

    @Override
    public int getBrightness(LightLayer layer, BlockPos pos) {
        return 15;
    }
    //?} else {
    /*@Override
    public int getMinBuildHeight() {
        return 0;
    }

    @Override
    public ProfilerFiller getProfiler() {
        return InactiveProfiler.INSTANCE;
    }

    @Override
    public void playSeededSound(@Nullable Player except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) {
    }

    @Override
    public void levelEvent(@Nullable Player source, int type, BlockPos pos, int data) {
    }
    *///?}
}
