package dev.imb11.mru.worldconfigs;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Consumer;
import java.util.function.Function;

final class SceneMeshes<M, O> {
    private final Scene scene;
    private final Function<BoundingBox, M> compiler;
    private final Consumer<M> free;
    private final Function<SceneDefinition.Area, @Nullable O> outliner;
    private final Consumer<O> freeOutline;
    private final Map<BoundingBox, M> built = new HashMap<>();
    private final Queue<BoundingBox> pending;
    private @Nullable O outline;
    private @Nullable String outlinedZone;
    private int outlinedVersion;

    SceneMeshes(Scene scene, Function<BoundingBox, M> compiler, Consumer<M> free, Function<SceneDefinition.Area, @Nullable O> outliner, Consumer<O> freeOutline) {
        this.scene = scene;
        this.compiler = compiler;
        this.free = free;
        this.outliner = outliner;
        this.freeOutline = freeOutline;
        this.pending = new ArrayDeque<>(scene.sections());
    }

    boolean build(long budgetNanos) {
        scene.volume().drainDirty().stream().filter(built::containsKey).forEach(this::compile);
        long deadline = System.nanoTime() + budgetNanos;
        while (!pending.isEmpty() && System.nanoTime() < deadline) {
            compile(pending.remove());
        }
        return pending.isEmpty();
    }

    private void compile(BoundingBox section) {
        M old = built.put(section, compiler.apply(section));
        if (old != null) {
            free.accept(old);
        }
    }

    List<M> visible() {
        return scene.sections().stream().map(built::get).toList();
    }

    @Nullable O outline(String zone) {
        int version = scene.volume().version();
        if (!zone.equals(outlinedZone) || version != outlinedVersion) {
            closeOutline();
            outline = outliner.apply(scene.definition().zones().get(zone));
            outlinedZone = zone;
            outlinedVersion = version;
        }
        return outline;
    }

    private void closeOutline() {
        if (outline != null) {
            freeOutline.accept(outline);
        }
        outline = null;
        outlinedZone = null;
    }

    void close() {
        pending.clear();
        built.values().forEach(free);
        built.clear();
        closeOutline();
    }
}
