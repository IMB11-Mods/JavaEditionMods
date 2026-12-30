package dev.imb11.sounds.gui.preview;

import dev.imb11.mru.yacl.ClickableImage;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Consumer;

public abstract class Preview implements ClickableImage {
    private static @Nullable Object audible;
    private static long audibleUntil;

    private Object channel = this;
    private Consumer<Object> speaker = subject -> {
    };
    private @Nullable Map<Integer, Object> cues;
    private long startedAt = -1;
    private int heard = -1;
    private int muteButtonX;
    private int muteButtonY;

    public Preview speaker(Consumer<Object> speaker) {
        this.speaker = speaker;
        return this;
    }

    public Preview channel(Object channel) {
        this.channel = channel;
        return this;
    }

    public static boolean isAnyAudible() {
        return audible != null && Util.getMillis() < audibleUntil;
    }

    public boolean isMuted() {
        return audible != channel;
    }

    public void setMuted(boolean muted) {
        if (muted != isMuted()) {
            audible = muted ? null : channel;
        }
    }

    public void restart() {
        startedAt = Util.getMillis();
        heard = -1;
        cues = null;
    }

    public void restartAtCue() {
        restart();
        setMuted(false);
        int cue = mainCue();
        if (cue < length()) {
            startedAt -= cue * 50L;
            heard = cue;
        }
    }

    protected int mainCue() {
        return cues().keySet().stream().mapToInt(Integer::intValue).min().orElse(0);
    }

    protected final Map<Integer, Object> cues() {
        if (cues == null) {
            cues = createCues();
        }
        return cues;
    }

    protected abstract Map<Integer, Object> createCues();

    protected abstract float length();

    public static int height(int width) {
        return Math.clamp(width * 3 / 8, 48, 110);
    }

    @Override
    public int render(GuiGraphicsExtractor graphics, int x, int y, int width, float delta) {
        if (startedAt < 0) {
            restart();
        }
        if (!isMuted()) {
            audibleUntil = Util.getMillis() + 500;
        }

        int background = 0xFF16161A;
        int height = height(width);
        graphics.fill(x, y, x + width, y + height, 0xFF4A4A52);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, background);
        graphics.enableScissor(x + 1, y + 1, x + width - 1, y + height - 1);
        PreviewGraphics preview = new PreviewGraphics(graphics, x + 1, y + 1, width - 2, height - 2);
        float elapsed = (Util.getMillis() - startedAt) / 50f;
        float time = elapsed % length();
        draw(preview, time);
        float fade = Math.max(1 - time / 4, 1 - (length() - time) / 4);
        if (fades() && fade > 0) {
            preview.cover(background & 0xFFFFFF | (int) (fade * 255) << 24);
        }
        if (!cues().isEmpty()) {
            playCues((int) elapsed);
            muteButtonX = x + width - 18;
            muteButtonY = y + 2;
            preview.muteButton(muteButtonX, muteButtonY, isMuted());
        }
        graphics.disableScissor();
        return height;
    }

    private void playCues(int tick) {
        if (!isMuted()) {
            for (int i = Math.max(heard + 1, tick - 3); i <= tick; i++) {
                Object subject = cues().get(i % (int) length());
                if (subject != null) {
                    speaker.accept(subject);
                }
            }
        }
        heard = Math.max(heard, tick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (cues().isEmpty() || !PreviewGraphics.overMuteButton(muteButtonX, muteButtonY, mouseX, mouseY)) {
            return false;
        }
        setMuted(!isMuted());
        return true;
    }

    protected abstract void draw(PreviewGraphics graphics, float time);

    protected boolean fades() {
        return false;
    }

    @Override
    public void close() {
    }
}
