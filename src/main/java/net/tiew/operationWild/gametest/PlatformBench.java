package net.tiew.operationWild.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.platform.OWPlatform;

@GameTestHolder(OperationWild.MOD_ID)
@PrefixGameTestTemplate(false)
public class PlatformBench {

    @GameTest(template = "platform_bench", timeoutTicks = 300)
    public static void whalePushed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        AABB bounds = helper.getBounds();
        int minX = (int) bounds.minX, minZ = (int) bounds.minZ;
        int floor = level.getSeaLevel() - 7;
        for (int x = 0; x < 48; x++) for (int z = 0; z < 48; z++) {
            level.setBlockAndUpdate(new BlockPos(minX + x, floor, minZ + z), Blocks.STONE.defaultBlockState());
            for (int y = 1; y <= 6; y++) level.setBlockAndUpdate(new BlockPos(minX + x, floor + y, minZ + z), Blocks.WATER.defaultBlockState());
        }
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        WhaleEntity whale = OWEntityRegistry.WHALE.get().create(level);
        whale.setScale(1.3f);
        whale.moveTo(minX + 24.5, floor + 3, minZ + 24.5, 0f, 0f);
        whale.setNoAi(true);
        level.addFreshEntity(whale);
        whale.setTame(true, owner);
        ItemStack platformItem = new ItemStack(whale.acceptPlatform());
        whale.getInventory().setStackInSlot(0, platformItem);
        whale.setSaddle(true);
        whale.setPlatformEquipped(true, platformItem);
        OWPlatform platform = whale.getPlatform();
        platform.tick();
        Mob rider = EntityType.ZOMBIE.create(level);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 deck = platform.current().toWorld(2.5, 0.2, 3.5);
        player.setPos(deck);
        level.addFreshEntity(player);
        rider.moveTo(platform.current().toWorld(1.5, 0.3, 1.5));
        level.addFreshEntity(rider);
        Vec3 start = whale.position();
        int[] tick = {0};
        helper.onEachTick(() -> {
            tick[0]++;
            if (tick[0] < 200) {
                Vec3 keep = platform.current().toWorld(2.5, 0.0, 3.5);
                player.setPos(keep.x, keep.y, keep.z);
                player.setDeltaMovement(Vec3.ZERO);
            }
            if (tick[0] % 40 == 0) System.out.println("[PLATFORM] t=" + tick[0] + " whale moved=" + whale.position().distanceTo(start)
                    + " delta=" + whale.getDeltaMovement() + " playerGrid=" + platform.current().toGrid(player.position()) + " scale=" + whale.getScale());
            if (tick[0] == 210) {
                double moved = whale.position().horizontalDistanceSqr() >= 0 ? Math.hypot(whale.getX() - start.x, whale.getZ() - start.z) : 0;
                if (moved > 0.2) helper.fail("whale pushed " + moved);
                else helper.succeed();
            }
        });
    }
}
