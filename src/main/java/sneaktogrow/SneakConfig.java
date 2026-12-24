package sneaktogrow;

import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;

/** Settings stored in config/sneaktogrow.json. */
public final class SneakConfig {
    public static final int MIN_RADIUS = 1;
    public static final int MAX_RADIUS = 8;
    public static final int MIN_INTERVAL = 1;
    public static final int MAX_INTERVAL = 100;
    public static final int MIN_CHANCE = 1;
    public static final int MAX_CHANCE = 100;

    public static final ConfigClassHandler<SneakConfig> HANDLER = ConfigClassHandler.createBuilder(SneakConfig.class)
            .id(SneakToGrow.id("config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("sneaktogrow.json"))
                    .build())
            .build();

    @SerialEntry
    public boolean enabled = true;
    @SerialEntry
    public int radius = 4;
    @SerialEntry
    public int intervalTicks = 10;
    @SerialEntry
    public int chancePercent = 50;
    @SerialEntry
    public boolean particles = true;

    public static SneakConfig get() {
        return HANDLER.instance();
    }

    // The file can be edited by hand, so the values are limited where they are read.
    public int safeRadius() {
        return Math.clamp(radius, MIN_RADIUS, MAX_RADIUS);
    }

    public int safeInterval() {
        return Math.clamp(intervalTicks, MIN_INTERVAL, MAX_INTERVAL);
    }

    public int safeChance() {
        return Math.clamp(chancePercent, MIN_CHANCE, MAX_CHANCE);
    }
}
