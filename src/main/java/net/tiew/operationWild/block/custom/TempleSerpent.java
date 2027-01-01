package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.bosses.BasiliskEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class TempleSerpent {

    private static final double BEHIND_LIPS = 1.5;
    private static final int SEARCH = 60;
    private static final int DEFAULT_LIPS = -12;
    private static final int THROAT = 5;
    private static final int APRON = 5;
    private static final int HALF_WIDTH = 8;
    private static final int MOUTH_HEIGHT = 6;
    private static final int CEILING = 21;
    private static final int STONES = 34;

    private final ServerLevel level;
    private final BlockPos altar;
    private final Direction out;
    private final int lips;
    private final Map<BlockPos, BlockState> before = new LinkedHashMap<>();
    private @Nullable BasiliskEntity beast;

    TempleSerpent(ServerLevel level, BlockPos altar, Direction out) {
        this.level = level;
        this.altar = altar;
        this.out = out;
        this.lips = findLips();
    }

    Vec3 lips() {
        return Vec3.atBottomCenterOf(spot(lips, -1, 0));
    }

    private int findLips() {
        for (int forward = -1; forward > -SEARCH; forward--) {
            if (level.getBlockState(spot(forward, -1, 0)).getBlock() instanceof TempleJawBlock) return forward;
        }
        return DEFAULT_LIPS;
    }

    void openMouth() {
        List<BlockPos> jaw = new ArrayList<>();
        for (BlockPos pos : mouth()) if (level.getBlockState(pos).getBlock() instanceof TempleJawBlock) jaw.add(pos);
        if (jaw.isEmpty()) return;
        jaw.forEach(this::keep);
        TempleJawBlock.open(level, jaw.get(0));
    }

    void release() {
        beast = OWEntityRegistry.BASILISK.get().create(level);
        if (beast == null) return;
        Vec3 lair = lips().subtract(Vec3.atLowerCornerOf(out.getNormal()).scale(BEHIND_LIPS));
        float yaw = out.toYRot();
        beast.stage();
        beast.moveTo(lair.x, lair.y, lair.z, yaw, 0.0F);
        beast.setYBodyRot(yaw);
        beast.setYHeadRot(yaw);
        beast.emerge();
        level.addFreshEntity(beast);
    }

    void collapse() {
        RandomSource random = level.random;
        for (int i = 0; i < STONES; i++) {
            BlockPos top = spot(lips + 2 + random.nextInt(7), CEILING - random.nextInt(7), random.nextInt(15) - 7);
            if (level.getBlockState(top).isAir()) FallingBlockEntity.fall(level, top, OWBlocks.CRACKED_TEMPLE_BRICKS.get().defaultBlockState()).disableDrop();
        }
        level.playSound(null, altar, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 3.0F, 0.4F);
    }

    void bury() {
        if (beast != null) beast.discard();
        beast = null;
        BlockState rubble = OWBlocks.CRACKED_TEMPLE_BRICKS.get().defaultBlockState();
        for (BlockPos pos : mouth()) {
            BlockState state = level.getBlockState(pos);
            if (!state.canBeReplaced() && !(state.getBlock() instanceof TempleJawBlock) && !(state.getBlock() instanceof TempleGloomBlock)) continue;
            if (pos.getY() - altar.getY() + 1 >= heap(pos) || level.players().stream().anyMatch(player -> player.position().closerThan(Vec3.atCenterOf(pos), 2.0))) continue;
            keep(pos);
            level.setBlock(pos, rubble, Block.UPDATE_ALL);
        }
        Vec3 heart = Vec3.atCenterOf(spot(lips + 1, 2, 0));
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, rubble), heart.x, heart.y, heart.z, 320, 2.5, 2.5, 3.5, 0.3);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, heart.x, heart.y, heart.z, 90, 2.5, 2.0, 3.5, 0.02);
        level.playSound(null, altar, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 3.0F, 0.6F);
    }

    void undo() {
        if (beast != null) beast.discard();
        beast = null;
        before.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_CLIENTS));
        before.clear();
    }

    private double heap(BlockPos pos) {
        int forward = (pos.getX() - altar.getX()) * out.getStepX() + (pos.getZ() - altar.getZ()) * out.getStepZ();
        int across = Math.abs((pos.getX() - altar.getX()) * out.getStepZ()) + Math.abs((pos.getZ() - altar.getZ()) * out.getStepX());
        double slope = Math.max(0, forward - lips + 1) * 1.5 + across * 0.3;
        return MOUTH_HEIGHT + 1.0 - slope + Math.floorMod(pos.getX() * 7 + pos.getZ() * 13, 3) * 0.6;
    }

    private void keep(BlockPos pos) {
        before.putIfAbsent(pos, level.getBlockState(pos));
    }

    private BlockPos spot(int forward, int up, int across) {
        return altar.relative(out, forward).relative(out.getClockWise(), across).above(up);
    }

    private List<BlockPos> mouth() {
        List<BlockPos> mouth = new ArrayList<>();
        for (int up = -1; up < MOUTH_HEIGHT - 1; up++) {
            for (int forward = lips - THROAT; forward <= lips + APRON; forward++) {
                for (int across = -HALF_WIDTH; across <= HALF_WIDTH; across++) mouth.add(spot(forward, up, across));
            }
        }
        return mouth;
    }
}
