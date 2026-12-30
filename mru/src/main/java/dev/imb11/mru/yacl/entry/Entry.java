package dev.imb11.mru.yacl.entry;

import com.google.common.collect.ImmutableList;
import dev.imb11.mru.gui.IconRenderer;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public record Entry(
        Component name,
        OptionDescription description,
        List<OptionGroup> groups,
        @Nullable Option<Boolean> toggle,
        @Nullable Component lock,
        @Nullable IconRenderer icon,
        Supplier<Component> note,
        @Nullable Runnable preview,
        @Nullable Consumer<YACLScreen> action,
        @Nullable Consumer<YACLScreen> onDelete
) {
    public static Builder builder(Component name) {
        return new Builder(name);
    }

    boolean changed() {
        return this.groups.stream().flatMap(group -> group.options().stream()).anyMatch(Option::changed);
    }

    boolean canToggle() {
        return this.toggle != null && this.toggle.available() && this.lock == null;
    }

    public static class Builder {
        private final Component name;
        private final List<Option<?>> options = new ArrayList<>();
        private final List<OptionGroup> groups = new ArrayList<>();
        private OptionDescription description = OptionDescription.EMPTY;
        private @Nullable Option<Boolean> toggle;
        private @Nullable Component lock;
        private @Nullable IconRenderer icon;
        private Supplier<Component> note = () -> CommonComponents.EMPTY;
        private @Nullable Runnable preview;
        private @Nullable Consumer<YACLScreen> action;
        private @Nullable Consumer<YACLScreen> onDelete;

        private Builder(Component name) {
            this.name = name;
        }

        public Builder description(OptionDescription description) {
            this.description = description;
            return this;
        }

        public Builder toggle(Option<Boolean> toggle) {
            this.toggle = toggle;
            this.options.add(0, toggle);
            return this;
        }

        public Builder lock(@Nullable Component lock) {
            this.lock = lock;
            return this;
        }

        public Builder options(List<? extends Option<?>> options) {
            this.options.addAll(options);
            return this;
        }

        public Builder group(OptionGroup group) {
            this.groups.add(group);
            return this;
        }

        public Builder icon(IconRenderer icon) {
            this.icon = icon;
            return this;
        }

        public Builder note(Supplier<Component> note) {
            this.note = note;
            return this;
        }

        public Builder preview(Runnable preview) {
            this.preview = preview;
            return this;
        }

        public Builder action(Consumer<YACLScreen> action) {
            this.action = action;
            return this;
        }

        public Builder onDelete(Consumer<YACLScreen> onDelete) {
            this.onDelete = onDelete;
            return this;
        }

        public Entry build() {
            List<OptionGroup> groups = new ArrayList<>(this.groups);
            if (!this.options.isEmpty()) {
                groups.add(0, new Options(ImmutableList.copyOf(this.options)));
            }
            return new Entry(this.name, this.description, List.copyOf(groups), this.toggle, this.lock, this.icon, this.note, this.preview, this.action, this.onDelete);
        }
    }

    private record Options(ImmutableList<Option<?>> options) implements OptionGroup {
        @Override
        public Component name() {
            return CommonComponents.EMPTY;
        }

        @Override
        public OptionDescription description() {
            return OptionDescription.EMPTY;
        }

        @Override
        public Component tooltip() {
            return CommonComponents.EMPTY;
        }

        @Override
        public boolean collapsed() {
            return false;
        }

        @Override
        public boolean isRoot() {
            return true;
        }
    }
}
