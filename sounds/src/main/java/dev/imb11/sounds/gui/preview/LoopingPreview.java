package dev.imb11.sounds.gui.preview;

import dev.imb11.mru.animation.Animation;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakeLevelRenderer;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;

import java.util.Map;
import java.util.function.Supplier;

public class LoopingPreview extends Preview {
    private final float length;
    private final boolean fades;
    private final Drawing<PreviewGraphics> drawing;
    private Supplier<Map<Integer, Object>> cues = Map::of;

    private LoopingPreview(float length, boolean fades, Drawing<PreviewGraphics> drawing) {
        this.length = length;
        this.fades = fades;
        this.drawing = drawing;
    }

    public static LoopingPreview seamless(float length, Drawing<PreviewGraphics> drawing) {
        return new LoopingPreview(length, false, drawing);
    }

    public static LoopingPreview fading(float length, Drawing<PreviewGraphics> drawing) {
        return new LoopingPreview(length, true, drawing);
    }

    public static LoopingPreview seamless(Animation animation, FakeCamera camera, Drawing<FakeLevelRenderer> drawing) {
        return seamless(animation.length(), inLevel(camera, drawing));
    }

    public static LoopingPreview fading(Animation animation, FakeCamera camera, Drawing<FakeLevelRenderer> drawing) {
        return fading(animation.length(), inLevel(camera, drawing));
    }

    private static Drawing<PreviewGraphics> inLevel(FakeCamera camera, Drawing<FakeLevelRenderer> drawing) {
        return (graphics, time) -> graphics.level(camera, level -> drawing.draw(level, time));
    }

    public LoopingPreview cues(Supplier<Map<Integer, Object>> cues) {
        this.cues = cues;
        return this;
    }

    @Override
    protected Map<Integer, Object> createCues() {
        return this.cues.get();
    }

    @Override
    protected float length() {
        return this.length;
    }

    @Override
    protected void draw(PreviewGraphics graphics, float time) {
        this.drawing.draw(graphics, time);
    }

    @Override
    protected boolean fades() {
        return this.fades;
    }

    @FunctionalInterface
    public interface Drawing<T> {
        void draw(T target, float time);
    }
}
