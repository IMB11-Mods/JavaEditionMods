package dev.imb11.sounds.gui.preview.render;

public record FakeCamera(float viewHeight, float yaw, float pitch, float x, float y, float z) {
    public static FakeCamera at(float viewHeight, float x, float y) {
        return new FakeCamera(viewHeight, -22, 15, x, y, 0);
    }
}
