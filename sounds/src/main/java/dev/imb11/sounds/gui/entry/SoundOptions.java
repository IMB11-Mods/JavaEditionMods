package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.PickerScreen;
import dev.imb11.mru.yacl.ClearableSliderController;
import dev.imb11.mru.yacl.PickerController;
import dev.imb11.sounds.util.MixinStatics;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.api.controller.ValueFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class SoundOptions {
    public static Option<Boolean> toggle(Component name, OptionDescription description, boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder()
                .name(name)
                .description(description)
                .binding(defaultValue, getter, setter)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    public static Option<Float> volume(float defaultValue, Supplier<Float> getter, Consumer<Float> setter) {
        return slider(Component.translatable("sounds.config.volume.name"), OptionDescription.of(Component.translatable("sounds.config.volume.description")), SoundOptions::percentage, defaultValue, getter, setter);
    }

    public static Option<Float> pitch(float defaultValue, Supplier<Float> getter, Consumer<Float> setter) {
        return slider(Component.translatable("sounds.config.pitch.name"), OptionDescription.of(Component.translatable("sounds.config.pitch.description")), SoundOptions::percentage, defaultValue, getter, setter);
    }

    public static Option<Float> optional(String id, Optional<Float> defaultValue, Supplier<Optional<Float>> getter, Consumer<Optional<Float>> setter) {
        return Option.<Float>createBuilder()
                .name(Component.translatable("sounds.config." + id + ".name"))
                .description(OptionDescription.of(Component.translatable("sounds.config." + id + ".unset.description")))
                .binding(
                        defaultValue.orElse(ClearableSliderController.UNSET),
                        () -> getter.get().orElse(ClearableSliderController.UNSET),
                        value -> setter.accept(value.isNaN() ? Optional.empty() : Optional.of(value))
                )
                .customController(option -> new ClearableSliderController(option, 0.05, 2, 0.05, SoundOptions::percentage))
                .build();
    }

    public static Option<Float> cooldown(String id, float defaultValue, Supplier<Float> getter, Consumer<Float> setter) {
        return slider(
                Component.translatable("sounds.config.cooldown.name"),
                OptionDescription.of(Component.translatable("sounds.config.option.description." + id)),
                value -> Component.translatable("sounds.config.cooldown.value", String.format("%.2f", value)),
                defaultValue, getter, setter
        );
    }

    public static Option<Float> slider(Component name, OptionDescription description, ValueFormatter<Float> formatter, float defaultValue, Supplier<Float> getter, Consumer<Float> setter) {
        return Option.<Float>createBuilder()
                .name(name)
                .description(description)
                .binding(defaultValue, getter, setter)
                .controller(option -> FloatSliderControllerBuilder.create(option).range(0f, 2f).step(0.05f).formatValue(formatter))
                .build();
    }

    public static Option<Identifier> event(Component owner, Identifier defaultValue, Supplier<Identifier> getter, Consumer<Identifier> setter, Consumer<Identifier> preview) {
        return sound(
                Component.translatable("sounds.config.event.name"),
                OptionDescription.of(Component.translatable("sounds.config.event.description")),
                Component.translatable("sounds.config.event.picker", owner),
                defaultValue, getter, setter, preview
        );
    }

    public static Option<Identifier> sound(Component name, OptionDescription description, Component pickerTitle, Identifier defaultValue, Supplier<Identifier> getter, Consumer<Identifier> setter, Consumer<Identifier> preview) {
        return Option.<Identifier>createBuilder()
                .name(name)
                .description(description)
                .binding(defaultValue, getter, setter)
                .customController(option -> new PickerController<>(
                        option,
                        sound -> Component.literal(sound.toString()),
                        () -> preview.accept(option.pendingValue()),
                        screen -> new PickerScreen(
                                screen,
                                pickerTitle,
                                null,
                                MixinStatics.FOUND_SOUND_EVENTS.stream()
                                        .map(Identifier::toString)
                                        .sorted()
                                        .map(sound -> new PickerScreen.Choice(sound, Component.literal(sound), null, null))
                                        .toList(),
                                List.of(option.pendingValue().toString()),
                                false,
                                sound -> preview.accept(Identifier.parse(sound)),
                                sounds -> option.requestSet(Identifier.parse(sounds.get(0)))
                        )
                ))
                .build();
    }

    public static Option<List<String>> list(Component name, OptionDescription description, Function<List<String>, Component> count, List<String> defaultValue, Supplier<List<String>> getter, Consumer<List<String>> setter, Component pickerTitle, Component hint, Supplier<List<PickerScreen.Choice>> choices, BiConsumer<Option<List<String>>, List<String>> onDone) {
        return Option.<List<String>>createBuilder()
                .name(name)
                .description(description)
                .binding(List.copyOf(defaultValue), getter, setter)
                .customController(option -> new PickerController<>(
                        option,
                        count::apply,
                        null,
                        screen -> new PickerScreen(screen, pickerTitle, hint, choices.get(), option.pendingValue(), true, null, values -> onDone.accept(option, values))
                ))
                .build();
    }

    public static Component percentage(float value) {
        return Component.literal(Math.round(value * 100) + "%");
    }
}
