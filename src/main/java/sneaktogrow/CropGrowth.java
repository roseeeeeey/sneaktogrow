package sneaktogrow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Gives crops near sneaking players extra random ticks, so vanilla growth rules still apply. */
public final class CropGrowth {
    public static final TagKey<Block> GROWABLE = TagKey.create(Registries.BLOCK, SneakToGrow.id("growable"));
    private static final int VERTICAL_RADIUS = 1;

    private CropGrowth() {
    }

    public static void tick(ServerLevel level) {
        SneakConfig config = SneakConfig.get();
        // A frozen world (/tick freeze) must not grow anything.
        if (!config.enabled || !level.tickRateManager().runsNormally()
                || level.getServer().getTickCount() % config.safeInterval() != 0) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isShiftKeyDown() && !player.isSpectator() && player.isAlive()) {
                growAround(level, player.blockPosition(), config);
            }
        }
    }

    public static void growAround(ServerLevel level, BlockPos center, SneakConfig config) {
        int radius = config.safeRadius();
        float chance = config.safeChance() / 100.0F;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -VERTICAL_RADIUS, -radius),
                center.offset(radius, VERTICAL_RADIUS, radius))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.is(GROWABLE) || !state.isRandomlyTicking() || level.getRandom().nextFloat() >= chance) {
                continue;
            }
            state.randomTick(level, pos, level.getRandom());
            if (config.particles && level.getBlockState(pos) != state) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 5, 0.25, 0.2, 0.25, 0.0);
            }
        }
    }
}
