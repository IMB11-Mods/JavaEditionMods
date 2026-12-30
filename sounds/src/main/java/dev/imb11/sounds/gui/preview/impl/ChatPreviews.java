package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.IntStream;

public class ChatPreviews {
    private static final int WIDTH = 124;

    public static Preview message() {
        return repeating(30, chat("Alex", "hi"), chat("Steve", "o/"), chat("Alex", "nether?"), chat("Noor", "omw"), chat("Steve", "gg")).cues(() -> SoundCues.at(0, 30, 60, 90, 120));
    }

    public static Preview mention() {
        Component name = Component.literal("@" + Minecraft.getInstance().getUser().getName()).withStyle(ChatFormatting.YELLOW);
        return repeating(30, chat("Alex", "hi"), chat("Noor", "o/"), chat("Alex", name), chat("Steve", "gg"), chat("Alex", ":)")).cues(() -> SoundCues.at(60));
    }

    public static Preview systemMessages() {
        return repeating(28, system("multiplayer.player.joined", "Alex"), chat("Alex", "hi"), system("multiplayer.player.left", "Kai"), system("multiplayer.player.joined", "Noor")).cues(() -> SoundCues.at(28));
    }

    private static LoopingPreview repeating(int interval, Line... lines) {
        return LoopingPreview.seamless(interval * lines.length, (graphics, time) -> graphics.fit(WIDTH, 36, () -> lines(graphics, List.of(lines), (int) (time / interval), 4)));
    }

    public static Preview burst() {
        List<Line> lines = List.of(chat("Alex", "gg"), chat("Steve", "gg"), chat("Noor", "gg!"), chat("Efe", "gg"), chat("Zuri", "ggs"), chat("Kai", "gg :D"));
        return LoopingPreview.seamless(64, (graphics, time) -> graphics.fit(WIDTH, 36, () -> lines(graphics, lines, PreviewUtils.count(time, 10, 4, lines.size()), 4)))
                .cues(() -> SoundCues.at(10, 22));
    }

    public static Preview typing() {
        String command = "/time set day";
        List<Line> lines = List.of(chat("Alex", "hi"), chat("Steve", "o/"), chat("Noor", "zzz"));
        return LoopingPreview.fading(92, (graphics, time) -> graphics.fit(WIDTH, 50, () -> {
            lines(graphics, lines, 0, 3);
            graphics.fill(0, 36, WIDTH, 48, 0x80000000);
            Component text = Component.literal(command.substring(0, PreviewUtils.count(time, 10, 4, command.length())));
            graphics.label(text, 3, 38, 0xFFE0E0E0);
            if (time % 12 < 6) {
                graphics.label(Component.literal("_"), 3 + graphics.textWidth(text), 38, 0xFFE0E0E0);
            }
        })).cues(() -> SoundCues.at(IntStream.range(0, command.length()).mapToObj(i -> 10 + i * 4).toList()));
    }

    private static void lines(PreviewGraphics graphics, List<Line> lines, int latest, int rows) {
        for (int row = 0; row < rows; row++) {
            Line line = lines.get(Math.floorMod(latest - rows + 1 + row, lines.size()));
            int y = row * 9;
            graphics.fill(0, y, WIDTH, y + 9, 0x80000000);
            if (line.system) {
                graphics.fill(0, y, 2, y + 9, 0xFFD0D0D0);
            }
            graphics.label(line.text, 4, y + 1, 0xFFFFFFFF);
        }
    }

    private static Line chat(String sender, Object message) {
        return new Line(Component.translatable("chat.type.text", sender, message), false);
    }

    private static Line system(String key, String player) {
        return new Line(Component.translatable(key, player).withStyle(ChatFormatting.YELLOW), true);
    }

    private record Line(Component text, boolean system) {
    }
}
