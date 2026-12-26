package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;

import java.util.List;

final class SeaTitanDrill {

    private static final float DIGGING_SPEED = 14.0f;
    private static final float HARDNESS_DIVISOR = 30.0f;
    private static final float MAX_PROGRESS_PER_TICK = 0.34f;
    private static final int SPIN_UP_TICKS = 5;
    private static final int MOTOR_SOUND_INTERVAL = 14;
    private static final int GRIND_SOUND_INTERVAL = 4;
    private static final int WOUND_INTERVAL = 10;
    private static final int DRAIN_INTERVAL = 100;
    private static final int CRACK_STAGES = 10;

    private final SeaTitanEntity titan;
    private final boolean right;

    private boolean held;
    private int spinTicks;
    private int diggingTicks;
    private BlockPos pos;
    private float progress;

    SeaTitanDrill(SeaTitanEntity titan, boolean right) {
        this.titan = titan;
        this.right = right;
    }

    void setHeld(boolean held) {
        this.held = held;
    }

    void tick() {
        if (titan.getArm(right) != SeaTitanArm.DRILL || !(titan.getControllingPassenger() instanceof ServerPlayer) || titan.isOff() || !titan.isAlive()) {
            held = false;
        }
        titan.publishDrilling(right, held);
        if (!held) {
            spinTicks = 0;
            leave();
            return;
        }

        ServerPlayer pilot = (ServerPlayer) titan.getControllingPassenger();
        if (spinTicks++ % MOTOR_SOUND_INTERVAL == 0) titan.playSound(SoundEvents.GRINDSTONE_USE, 0.45f, 1.5f);
        if (spinTicks < SPIN_UP_TICKS) return;
        if (spinTicks % WOUND_INTERVAL == 0) titan.drillThrough(pilot, right);

        BlockHitResult target = titan.findDrillTarget(pilot, right);
        if (target == null) leave();
        else dig(pilot, target);
    }

    private void dig(ServerPlayer pilot, BlockHitResult target) {
        ServerLevel level = (ServerLevel) titan.level();
        BlockPos aimed = target.getBlockPos();
        BlockState state = level.getBlockState(aimed);
        float hardness = state.getDestroySpeed(level, aimed);
        if (hardness < 0.0f || !level.mayInteract(pilot, aimed)) {
            leave();
            return;
        }
        if (!aimed.equals(pos)) {
            leave();
            pos = aimed.immutable();
        }

        progress += hardness == 0.0f ? MAX_PROGRESS_PER_TICK : Math.min(MAX_PROGRESS_PER_TICK, DIGGING_SPEED / (hardness * HARDNESS_DIVISOR));
        diggingTicks++;
        if (diggingTicks % DRAIN_INTERVAL == 0) titan.drainBattery();
        if (diggingTicks % GRIND_SOUND_INTERVAL == 0) {
            SoundType sound = state.getSoundType(level, pos, titan);
            level.playSound(null, pos, sound.getHitSound(), titan.getSoundSource(), (sound.getVolume() + 1.0f) / 4.0f, sound.getPitch() * 0.6f);
        }
        Vec3 bite = target.getLocation();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), bite.x, bite.y, bite.z, 5, 0.15, 0.15, 0.15, 0.1);

        if (progress + titan.drillOf(!right).progressOn(pos) < 1.0f) {
            level.destroyBlockProgress(crackId(), pos, (int) (progress * CRACK_STAGES));
            return;
        }
        shatter(level, pilot, pos, state);
        leave();
    }

    private float progressOn(BlockPos other) {
        return other.equals(pos) ? progress : 0.0f;
    }

    private void shatter(ServerLevel level, ServerPlayer pilot, BlockPos broken, BlockState state) {
        if (CommonHooks.fireBlockBreak(level, pilot.gameMode.getGameModeForPlayer(), pilot, broken, state).isCanceled()) return;
        BlockEntity blockEntity = level.getBlockEntity(broken);
        ItemStack bit = bitFor(state);
        boolean yields = !pilot.isCreative() && (!state.requiresCorrectToolForDrops() || bit.isCorrectToolForDrops(state));
        List<ItemStack> drops = yields ? Block.getDrops(state, level, broken, blockEntity, pilot, bit) : List.of();
        int experience = yields ? state.getExpDrop(level, broken, blockEntity, pilot, bit) : 0;
        if (!level.destroyBlock(broken, false, pilot)) return;

        pilot.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
        for (ItemStack drop : drops) {
            ItemStack rest = titan.storeInHold(drop);
            if (!rest.isEmpty()) Block.popResource(level, broken, rest);
        }
        if (!yields) return;
        if (experience > 0) state.getBlock().popExperience(level, broken, experience);
        state.spawnAfterBreak(level, broken, bit, false);
    }

    private static ItemStack bitFor(BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) return new ItemStack(Items.DIAMOND_AXE);
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) return new ItemStack(Items.DIAMOND_SHOVEL);
        if (state.is(BlockTags.MINEABLE_WITH_HOE)) return new ItemStack(Items.DIAMOND_HOE);
        return new ItemStack(Items.DIAMOND_PICKAXE);
    }

    private void leave() {
        if (pos != null) titan.level().destroyBlockProgress(crackId(), pos, -1);
        pos = null;
        progress = 0.0f;
    }

    private int crackId() {
        return -(titan.getId() * 2 + (right ? 1 : 0)) - 1;
    }
}
