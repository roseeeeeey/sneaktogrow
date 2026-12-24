package sneaktogrow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;

public final class SneakToGrow implements ModInitializer {
    public static final String MOD_ID = "sneaktogrow";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        SneakConfig.HANDLER.load();
        ServerTickEvents.END_WORLD_TICK.register(CropGrowth::tick);
    }
}
