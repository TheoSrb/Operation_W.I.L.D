package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleBlaze {

    static final int SMOULDER_TICKS = 28;
    static final int SPREAD_TICKS = 5;
    private static final List<TempleBlaze> BURNING = new ArrayList<>();

    private final ServerLevel level;
    private final BlockPos start;
    private final Set<BlockPos> plants;
    private int age;

    private TempleBlaze(ServerLevel level, BlockPos start, Collection<BlockPos> plants) {
        this.level = level;
        this.start = start;
        this.plants = new HashSet<>(plants);
    }

    static void ignite(ServerLevel level, BlockPos start, Collection<BlockPos> plants) {
        if (BURNING.stream().anyMatch(blaze -> blaze.level == level && blaze.plants.contains(start))) return;
        BURNING.add(new TempleBlaze(level, start, plants));
        level.playSound(null, start, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 2.0F, 0.8F);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!BURNING.isEmpty()) BURNING.removeIf(TempleBlaze::tick);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        BURNING.forEach(blaze -> blaze.plants.forEach(blaze::clear));
        BURNING.clear();
    }

    private boolean tick() {
        age++;
        if (age < SMOULDER_TICKS) {
            if (age % 2 == 0) level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, start.getX() + 0.5, start.getY() + 0.6, start.getZ() + 0.5, 1, 0.5, 0.3, 0.5, 0.01);
            level.sendParticles(ParticleTypes.SMALL_FLAME, start.getX() + 0.5, start.getY() + 0.2, start.getZ() + 0.5, 1, 0.5, 0.2, 0.5, 0.01);
            return false;
        }
        if (age == SMOULDER_TICKS) level.playSound(null, start, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.5F, 0.6F);
        double reach = (age - SMOULDER_TICKS) / (double) SPREAD_TICKS + 0.5;
        for (BlockPos pos : List.copyOf(plants)) {
            double distance = Math.sqrt(pos.distSqr(start));
            if (distance <= reach) {
                plants.remove(pos);
                clear(pos);
                level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.35, 0.35, 0.35, 0.02);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2, 0.35, 0.35, 0.35, 0.02);
            } else if (distance <= reach + 1.6) {
                level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0.45, 0.45, 0.45, 0.01);
            }
        }
        return plants.isEmpty();
    }

    private void clear(BlockPos pos) {
        if (TempleEmbers.isPlant(level.getBlockState(pos))) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
}
