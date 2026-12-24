package sneaktogrow.client;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import sneaktogrow.SneakConfig;

final class ConfigScreen {
    private ConfigScreen() {
    }

    static Screen create(Screen parent) {
        SneakConfig config = SneakConfig.get();
        SneakConfig defaults = SneakConfig.HANDLER.defaults();
        return YetAnotherConfigLib.createBuilder()
                .title(text("title"))
                .category(ConfigCategory.createBuilder()
                        .name(text("title"))
                        .option(toggle("enabled", defaults.enabled, () -> config.enabled, v -> config.enabled = v))
                        .option(slider("radius", defaults.radius, config::safeRadius, v -> config.radius = v,
                                SneakConfig.MIN_RADIUS, SneakConfig.MAX_RADIUS))
                        .option(slider("interval", defaults.intervalTicks, config::safeInterval,
                                v -> config.intervalTicks = v, SneakConfig.MIN_INTERVAL, SneakConfig.MAX_INTERVAL))
                        .option(slider("chance", defaults.chancePercent, config::safeChance,
                                v -> config.chancePercent = v, SneakConfig.MIN_CHANCE, SneakConfig.MAX_CHANCE))
                        .option(toggle("particles", defaults.particles, () -> config.particles,
                                v -> config.particles = v))
                        .build())
                .save(SneakConfig.HANDLER::save)
                .build()
                .generateScreen(parent);
    }

    private static Component text(String key) {
        return Component.translatable("config.sneaktogrow." + key);
    }

    private static Option<Boolean> toggle(String key, boolean def, Supplier<Boolean> get, Consumer<Boolean> set) {
        return Option.<Boolean>createBuilder()
                .name(text(key))
                .description(OptionDescription.of(text(key + ".description")))
                .binding(def, get, set)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static Option<Integer> slider(String key, int def, Supplier<Integer> get, Consumer<Integer> set,
            int min, int max) {
        return Option.<Integer>createBuilder()
                .name(text(key))
                .description(OptionDescription.of(text(key + ".description")))
                .binding(def, get, set)
                .controller(option -> IntegerSliderControllerBuilder.create(option).range(min, max).step(1))
                .build();
    }
}
