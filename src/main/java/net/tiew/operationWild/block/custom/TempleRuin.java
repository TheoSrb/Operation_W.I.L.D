package net.tiew.operationWild.block.custom;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.misc.TempleRubbleEntity;
import net.tiew.operationWild.particle.OWParticles;
import org.joml.Vector3f;

final class TempleRuin {

    private static final int ACROSS = 4;
    private static final int HIGH = 7;
    private static final int LOW = 3;
    private static final int LARGEST_SLICE = 420;
    private static final int SLABS_PER_SLICE = 8;
    private static final int PUFFS = 12;
    private static final int SOUND_TICKS = 16;
    private static final int CRACKS = 40;
    private static final int CRACK_IDS = -74000;
    private static final int CRACKS_AT_ONCE = 3;
    private static final int CRACK_SCAN = 14;
    private static final double AWAY = 3.5;
    private static final double CLEARING = 2.5;
    private static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(0.46F, 0.40F, 0.34F), 4.0F);

    private final ServerLevel level;
    private final Map<BlockPos, BlockState> before = new LinkedHashMap<>();
    private final List<TempleRubbleEntity> slabs = new ArrayList<>();
    private long lastSound;
    private int crack;

    TempleRuin(ServerLevel level) {
        this.level = level;
    }

    void advance(Vec3 spot, ServerPlayer player) {
        RandomSource random = level.random;
        List<BlockPos> room = room(BlockPos.containing(spot.x, spot.y + 0.5, spot.z));
        Set<BlockPos> open = new HashSet<>(room);
        List<BlockPos> ceiling = new ArrayList<>();
        for (BlockPos pos : room) {
            if (!open.contains(pos.above()) && (level.getBlockState(pos.above()).blocksMotion() || pos.getY() - spot.y > HIGH - 2)) ceiling.add(pos);
            if (!open.contains(pos.below()) && level.getBlockState(pos.below()).blocksMotion()) heap(pos, spot, open, player);
        }
        for (int i = 0; i < SLABS_PER_SLICE && !ceiling.isEmpty(); i++) {
            BlockPos top = ceiling.remove(random.nextInt(ceiling.size()));
            if (!level.getBlockState(top).isAir()) continue;
            BlockPos ground = top;
            while (open.contains(ground.below())) ground = ground.below();
            slabs.add(TempleRubbleEntity.fall(level, Vec3.atCenterOf(top), ground.getY(), 0.8F + random.nextFloat() * 1.1F));
        }
        BlockPos center = BlockPos.containing(spot);
        if (level.getGameTime() - lastSound < SOUND_TICKS) return;
        lastSound = level.getGameTime();
        level.playSound(null, center, SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.HOSTILE, 2.2F, 0.4F + random.nextFloat() * 0.15F);
    }

    void crack(ServerPlayer player) {
        RandomSource random = level.random;
        Vec3 move = player.getKnownMovement().multiply(1.0, 0.0, 1.0);
        Vec3 way = move.lengthSqr() > 0.001 ? move.normalize() : player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        for (int i = 0; i < CRACKS_AT_ONCE; i++) {
            Vec3 spot = player.position().add(way.scale(2.0 + random.nextDouble() * 9.0)).add((random.nextDouble() - 0.5) * 7.0, 1.2, (random.nextDouble() - 0.5) * 7.0);
            BlockPos pos = BlockPos.containing(spot);
            if (level.getBlockState(pos).blocksMotion()) continue;
            for (int up = 0; up < CRACK_SCAN && !level.getBlockState(pos).blocksMotion(); up++) pos = pos.above();
            BlockState ceiling = level.getBlockState(pos);
            if (!ceiling.blocksMotion()) continue;
            level.destroyBlockProgress(CRACK_IDS - crack, pos, 4 + random.nextInt(6));
            crack = (crack + 1) % CRACKS;
            level.sendParticles(player, new BlockParticleOption(ParticleTypes.FALLING_DUST, ceiling), true, pos.getX() + 0.5, pos.getY() - 0.1, pos.getZ() + 0.5, 14, 0.35, 0.0, 0.35, 0.0);
            level.sendParticles(player, OWParticles.TEMPLE_DUST.get(), true, pos.getX() + 0.5, pos.getY() - 0.4, pos.getZ() + 0.5, 0, 0.0, -0.09, 0.0, 1.0);
        }
    }

    void smoke(Vec3 spot, ServerPlayer player) {
        List<BlockPos> room = room(BlockPos.containing(spot.x, spot.y + 1.0, spot.z));
        if (room.isEmpty()) return;
        RandomSource random = level.random;
        for (int i = 0; i < PUFFS; i++) {
            Vec3 puff = Vec3.atCenterOf(room.get(random.nextInt(room.size())));
            Vec3 push = player.position().subtract(spot).multiply(1.0, 0.0, 1.0).normalize().scale(0.12 + random.nextDouble() * 0.2);
            if (i % 2 == 0) level.sendParticles(player, OWParticles.TEMPLE_DUST.get(), true, puff.x, puff.y, puff.z, 0, push.x, 0.02 + random.nextDouble() * 0.05, push.z, 1.0);
            if (i % 3 == 0) level.sendParticles(player, DUST, true, puff.x, puff.y, puff.z, 3, 0.5, 0.5, 0.5, 0.0);
            if (i % 4 == 0) level.sendParticles(player, new BlockParticleOption(ParticleTypes.BLOCK, stone(BlockPos.containing(puff))), true, puff.x, puff.y, puff.z, 6, 0.5, 0.5, 0.5, 0.15);
        }
    }

    void tick(Vec3 near) {
        slabs.removeIf(Entity::isRemoved);
        for (Iterator<Map.Entry<BlockPos, BlockState>> iterator = before.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<BlockPos, BlockState> entry = iterator.next();
            if (!Vec3.atCenterOf(entry.getKey()).closerThan(near, CLEARING)) continue;
            level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_CLIENTS);
            iterator.remove();
        }
    }

    void undo() {
        slabs.forEach(Entity::discard);
        slabs.clear();
        for (int i = 0; i < CRACKS; i++) level.destroyBlockProgress(CRACK_IDS - i, BlockPos.ZERO, -1);
        before.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_CLIENTS));
        before.clear();
    }

    private void heap(BlockPos floor, Vec3 spot, Set<BlockPos> open, ServerPlayer player) {
        double away = Math.hypot(floor.getX() + 0.5 - spot.x, floor.getZ() + 0.5 - spot.z);
        int height = (int) Math.round(HIGH - 1.0 - away * 0.7 - level.random.nextDouble() * 2.2);
        BlockPos pos = floor;
        for (int i = 0; i < height && open.contains(pos); i++, pos = pos.above()) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() || Vec3.atCenterOf(pos).closerThan(player.position(), AWAY)) return;
            before.putIfAbsent(pos, state);
            level.setBlock(pos, stone(pos), Block.UPDATE_CLIENTS);
        }
    }

    private static BlockState stone(BlockPos pos) {
        return switch (Math.floorMod(pos.getX() * 7 + pos.getY() * 5 + pos.getZ() * 13, 4)) {
            case 0 -> Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            case 1 -> Blocks.TUFF.defaultBlockState();
            default -> OWBlocks.CRACKED_TEMPLE_BRICKS.get().defaultBlockState();
        };
    }

    private List<BlockPos> room(BlockPos start) {
        List<BlockPos> room = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty() && room.size() < LARGEST_SLICE) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);
            if (state.blocksMotion() || !level.getFluidState(pos).isEmpty()) continue;
            room.add(pos);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (Math.abs(next.getX() - start.getX()) > ACROSS || Math.abs(next.getZ() - start.getZ()) > ACROSS || next.getY() - start.getY() > HIGH || start.getY() - next.getY() > LOW) continue;
                if (seen.add(next)) queue.add(next);
            }
        }
        return room;
    }
}
