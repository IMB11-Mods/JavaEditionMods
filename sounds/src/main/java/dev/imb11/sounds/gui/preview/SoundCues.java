package dev.imb11.sounds.gui.preview;

import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SoundCues {
    public static final Object DEFAULT = ItemStack.EMPTY;

    public static Map<Integer, Object> at(float... ticks) {
        Map<Integer, Object> cues = new HashMap<>();
        for (float tick : ticks) {
            cues.put((int) Math.ceil(tick), DEFAULT);
        }
        return cues;
    }

    public static Map<Integer, Object> at(List<Integer> ticks) {
        Map<Integer, Object> cues = new HashMap<>();
        ticks.forEach(tick -> cues.put(tick, DEFAULT));
        return cues;
    }

    public static Map<Integer, Object> every(int interval, List<?> subjects) {
        Map<Integer, Object> cues = new HashMap<>();
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i) != ItemStack.EMPTY) {
                cues.put(i * interval, subjects.get(i));
            }
        }
        return cues;
    }
}
