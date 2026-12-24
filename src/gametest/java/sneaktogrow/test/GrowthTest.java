package sneaktogrow.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import sneaktogrow.CropGrowth;
import sneaktogrow.SneakConfig;

public class GrowthTest {
    private static final BlockPos CROP = new BlockPos(3, 2, 3);

    private static void plant(GameTestHelper helper, int age) {
        helper.setBlock(CROP.below(), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
        helper.setBlock(CROP.above(2), Blocks.GLOWSTONE);
        helper.setBlock(CROP, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, age));
    }

    private static int age(GameTestHelper helper) {
        return helper.getBlockState(CROP).getValue(CropBlock.AGE);
    }

    private static SneakConfig fast() {
        SneakConfig config = new SneakConfig();
        config.chancePercent = 100;
        return config;
    }

    @GameTest
    public void cropInRangeGrows(GameTestHelper helper) {
        plant(helper, 0);
        // Light needs a few ticks to spread before a crop can grow.
        helper.runAfterDelay(10, () -> {
            for (int i = 0; i < 200; i++) {
                CropGrowth.growAround(helper.getLevel(), helper.absolutePos(CROP), fast());
            }
            helper.assertTrue(age(helper) == 7, "wheat should be fully grown, age " + age(helper));
            helper.succeed();
        });
    }

    @GameTest
    public void cropOutOfRangeStays(GameTestHelper helper) {
        plant(helper, 0);
        helper.runAfterDelay(10, () -> {
            SneakConfig config = fast();
            config.radius = 1;
            for (int i = 0; i < 200; i++) {
                CropGrowth.growAround(helper.getLevel(), helper.absolutePos(CROP).offset(3, 0, 0), config);
            }
            // Vanilla random ticks are far too rare to reach full growth here.
            helper.assertTrue(age(helper) < 3, "wheat out of range grew, age " + age(helper));
            helper.succeed();
        });
    }

    @GameTest
    public void matureCropStays(GameTestHelper helper) {
        plant(helper, 7);
        helper.runAfterDelay(10, () -> {
            CropGrowth.growAround(helper.getLevel(), helper.absolutePos(CROP), fast());
            helper.assertTrue(age(helper) == 7, "mature wheat changed");
            helper.succeed();
        });
    }

    // The only test that uses the shared settings, set to full speed so that a broken check shows up.
    @GameTest(maxTicks = 500)
    public void onlySneakingPlayerGrowsCrops(GameTestHelper helper) {
        plant(helper, 0);
        SneakConfig config = SneakConfig.get();
        config.intervalTicks = 1;
        config.chancePercent = 100;
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        BlockPos at = helper.absolutePos(CROP);
        player.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(age(helper) < 3, "wheat grew without sneaking, age " + age(helper));
            config.enabled = false;
            player.setShiftKeyDown(true);
        });
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(age(helper) < 3, "wheat grew while disabled, age " + age(helper));
            config.enabled = true;
        });
        helper.runAfterDelay(450, () -> {
            int age = age(helper);
            config.intervalTicks = 10;
            config.chancePercent = 50;
            player.connection.disconnect(Component.literal("done"));
            helper.assertTrue(age == 7, "wheat should be fully grown while sneaking, age " + age);
            helper.succeed();
        });
    }
}
