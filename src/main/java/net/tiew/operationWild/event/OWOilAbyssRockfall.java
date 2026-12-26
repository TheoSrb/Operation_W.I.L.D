package net.tiew.operationWild.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.FallingRockEntity;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWOilAbyssRockfall {
    private static final int INTERVAL = 20;
    private static final int RARITY = 45;
    private static final int MAX_ROCKS = 4;
    private static final int CEILING_REACH = 100;
    private static final int MIN_DROP = 7;
    private static final double SPREAD = 11.0D;
    private static final float OVERHEAD = 0.3F;
    private static final double MAX_LEAD = 45.0D;
    private static final double FALL_SPEED = 0.62D;
    private static final double FALL_START = 12.0D;
    private static final double OMEN_HEIGHT = 9.0D;

    private OWOilAbyssRockfall() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % INTERVAL != 0) return;
        if (player.isCreative() || player.isSpectator() || !player.isAlive() || player.getRandom().nextInt(RARITY) != 0) return;
        ServerLevel level = player.serverLevel();
        if (level.getBiome(player.blockPosition()).is(OWBiomes.OIL_ABYSS_BIOME)) collapse(level, OWOilAbyssHazards.exposed(player), player.getRandom());
    }

    public static int collapse(ServerLevel level, Entity target, RandomSource random) {
        double head = target.getY() + target.getBbHeight();
        int above = ceiling(level, BlockPos.containing(target.getX(), head + 1.0D, target.getZ()));
        double lead = FallingRockEntity.WARNING_TICKS + FALL_START + (above == Integer.MIN_VALUE ? 0.0D : (above - head) / FALL_SPEED);
        Vec3 drift = target.getDeltaMovement().multiply(lead, 0.0D, lead);
        if (drift.length() > MAX_LEAD) drift = drift.normalize().scale(MAX_LEAD);
        boolean overhead = random.nextFloat() < OVERHEAD;
        int rocks = 1 + random.nextInt(MAX_ROCKS);
        int fallen = 0;
        for (int i = 0; i < rocks; i++) {
            double away = overhead && i == 0 ? 0.0D : 3.0D + random.nextDouble() * (SPREAD - 3.0D);
            double angle = random.nextDouble() * Mth.TWO_PI;
            double x = target.getX() + drift.x + Math.cos(angle) * away;
            double z = target.getZ() + drift.z + Math.sin(angle) * away;
            int ceiling = ceiling(level, BlockPos.containing(x, head + 1.0D, z));
            if (ceiling == Integer.MIN_VALUE) continue;
            float size = Mth.lerp(random.nextFloat() * random.nextFloat(), FallingRockEntity.MIN_SIZE, FallingRockEntity.MAX_SIZE);
            FallingRockEntity.hang(level, new Vec3(x, ceiling, z), size, i * (4 + random.nextInt(10)), head + OMEN_HEIGHT);
            fallen++;
        }
        return fallen;
    }

    private static int ceiling(ServerLevel level, BlockPos from) {
        if (!level.isLoaded(from)) return Integer.MIN_VALUE;
        BlockPos.MutableBlockPos cursor = from.mutable();
        for (int rise = 0; rise < CEILING_REACH; rise++, cursor.move(0, 1, 0)) {
            BlockState state = level.getBlockState(cursor);
            if (state.isSolid()) return rise >= MIN_DROP && isLooseRock(state) ? cursor.getY() : Integer.MIN_VALUE;
            if (!state.getFluidState().is(Fluids.WATER)) return Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    private static boolean isLooseRock(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.SMOOTH_BASALT);
    }
}
