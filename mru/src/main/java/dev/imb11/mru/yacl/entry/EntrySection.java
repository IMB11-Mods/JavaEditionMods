package dev.imb11.mru.yacl.entry;

import net.minecraft.network.chat.Component;

import java.util.List;

public record EntrySection(Component name, List<Entry> entries, boolean toggleAll) {
}
