package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.event.OWOilAbyssHazards;
import net.tiew.operationWild.particle.OWParticles;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWOilAbyssClient {
    private static final SimplexNoise PATCHES = new SimplexNoise(new LegacyRandomSource(7321L));
    private static final double PATCH_SCALE = 1.0D / 34.0D;
    private static final double PATCH_EDGE = 0.1D;
    private static final int TRIES = 5;
    private static final int REACH = 26;
    private static final int DROP = 18;
    private static final int HAZARD_INTERVAL = 5;
    private static OWOilAbyssHazards.Hazard hazard = OWOilAbyssHazards.Hazard.NONE;

    private OWOilAbyssClient() {
    }

    public static OWOilAbyssHazards.Hazard hazard() {
        return hazard;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            hazard = OWOilAbyssHazards.Hazard.NONE;
            return;
        }
        if (minecraft.isPaused()) return;
        if (minecraft.player.tickCount % HAZARD_INTERVAL == 0) {
            hazard = OWOilAbyssHazards.hazardAt(level, OWOilAbyssHazards.exposed(minecraft.player).getBoundingBox());
        }
        Vec3 eye = minecraft.gameRenderer.getMainCamera().getPosition();
        if (level.getBiome(BlockPos.containing(eye)).is(OWBiomes.OIL_ABYSS_BIOME)) spreadHaze(level, eye);
    }

    private static void spreadHaze(ClientLevel level, Vec3 eye) {
        RandomSource random = level.random;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i < TRIES; i++) {
            double x = eye.x + (random.nextDouble() * 2.0D - 1.0D) * REACH;
            double z = eye.z + (random.nextDouble() * 2.0D - 1.0D) * REACH;
            if (PATCHES.getValue(x * PATCH_SCALE, z * PATCH_SCALE) < PATCH_EDGE) continue;
            cursor.set(x, eye.y + 4.0D, z);
            for (int step = 0; step < DROP; step++) {
                BlockState below = level.getBlockState(cursor.below());
                if (below.isSolid()) break;
                cursor.move(0, -1, 0);
            }
            if (!level.getBlockState(cursor.below()).isSolid() || !level.isWaterAt(cursor) || level.getBlockState(cursor).isSolid()) continue;
            level.addParticle(OWParticles.GROUND_HAZE.get(), x, cursor.getY() + 0.35D + random.nextDouble() * 0.5D, z,
                    (random.nextDouble() - 0.5D) * 0.03D, 0.001D, (random.nextDouble() - 0.5D) * 0.03D);
        }
    }
}
