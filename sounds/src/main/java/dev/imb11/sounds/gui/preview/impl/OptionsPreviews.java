package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.VolumeAndPitch;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

public class OptionsPreviews {
    public static Preview globalVolume() {
        Component label = Component.translatable("sounds.config.option.globalVolume");
        return LoopingPreview.seamless(110, (graphics, time) -> graphics.fit(132, 20, () -> {
            float volume = globalVolumeAt(time);
            slider(graphics, 0, 132, label, volume, volume, true);
        })).cues(() -> everyHalfSecond(110, tick -> new VolumeAndPitch(globalVolumeAt(tick), 1)));
    }

    private static float globalVolumeAt(float time) {
        return PreviewUtils.interpolate(time, 10, 0.5f, 34, 1, 46, 1, 78, 0.1f, 90, 0.1f, 108, 0.5f);
    }

    public static Preview volumeAndPitch() {
        Component volumeLabel = Component.translatable("sounds.config.volume.name");
        Component pitchLabel = Component.translatable("sounds.config.pitch.name");
        return LoopingPreview.seamless(130, (graphics, time) -> graphics.fit(132, 44, () -> {
            float volume = volumeAt(time);
            float pitch = pitchAt(time);
            boolean adjustingPitch = time >= 34 && time < 64 || time >= 94 && time < 124;
            slider(graphics, 0, 132, volumeLabel, volume, volume, !adjustingPitch);
            slider(graphics, 24, 132, pitchLabel, pitch / 2, pitch, adjustingPitch);
        })).cues(() -> everyHalfSecond(130, tick -> new VolumeAndPitch(volumeAt(tick), pitchAt(tick))));
    }

    private static float volumeAt(float time) {
        return PreviewUtils.interpolate(time, 10, 0.8f, 30, 0.35f, 70, 0.35f, 90, 0.8f);
    }

    private static float pitchAt(float time) {
        return PreviewUtils.interpolate(time, 38, 1, 58, 1.5f, 100, 1.5f, 118, 1);
    }

    private static Map<Integer, Object> everyHalfSecond(int length, IntFunction<VolumeAndPitch> sound) {
        return SoundCues.every(10, IntStream.range(0, length / 10).mapToObj(i -> sound.apply(i * 10)).toList());
    }

    public static Preview soundsButton() {
        Component title = Component.translatable("options.sounds.title");
        Component master = Component.translatable("soundCategory.master");
        Component button = Component.translatable("sounds.config.static");
        return LoopingPreview.seamless(84, (graphics, time) -> graphics.fit(172, 44, () -> {
            graphics.label(title, 1, 6, 0xFFFFFFFF);
            if (time < 42) {
                int buttonWidth = graphics.textWidth(button) + 10;
                graphics.sprite("widget/button", 172 - buttonWidth, 0, buttonWidth, 20);
                graphics.label(button, 177 - buttonWidth, 6, 0xFFFFFFFF);
            }
            slider(graphics, 24, 172, master, 1, 1, false);
        }));
    }

    private static void slider(PreviewGraphics graphics, int y, int width, Component label, float position, float value, boolean focused) {
        Component text = Component.translatable("options.percent_value", label, Math.round(value * 100));
        graphics.sprite("widget/slider", 0, y, width, 20);
        graphics.push();
        graphics.move(position * (width - 8), 0);
        graphics.sprite(focused ? "widget/slider_handle_highlighted" : "widget/slider_handle", 0, y, 8, 20);
        graphics.pop();
        graphics.label(text, (width - graphics.textWidth(text)) / 2, y + 6, 0xFFFFFFFF);
    }
}
