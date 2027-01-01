package net.tiew.operationWild.block.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleGates;
import net.tiew.operationWild.block.custom.TempleNight;
import net.tiew.operationWild.block.custom.TempleNightEyeBlock;
import net.tiew.operationWild.block.custom.TempleNightEyeBlock.Lid;

public class TempleNightEyeBlockEntity extends BlockEntity {

    private static final int PERIOD = 170;
    private static final int AJAR_TICKS = 34;
    private static final int OPEN_TICKS = 60;
    private static final int GRACE_TICKS = 8;
    private static final double SIGHT = 30.0;
    private static final double FIELD = 0.25;
    private static final float DAMAGE = 4.0F;
    private static final int DARKNESS_TICKS = 90;
    private static final double PUSH = 0.9;

    private final Set<UUID> struck = new HashSet<>();

    public TempleNightEyeBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_NIGHT_EYE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TempleNightEyeBlockEntity eye) {
        if (!(level instanceof ServerLevel server)) return;
        int phase = (int) Math.floorMod(level.getGameTime(), (long) PERIOD);
        Lid lid = !state.getValue(TempleNightEyeBlock.AWAKE) || phase >= AJAR_TICKS + OPEN_TICKS ? Lid.CLOSED : phase < AJAR_TICKS ? Lid.AJAR : Lid.OPEN;
        if (state.getValue(TempleNightEyeBlock.LID) != lid) {
            level.setBlock(pos, state.setValue(TempleNightEyeBlock.LID, lid), Block.UPDATE_CLIENTS);
            if (lid == Lid.AJAR) level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.6F, 0.5F);
            else if (lid == Lid.OPEN) level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2F, 0.5F);
            else eye.struck.clear();
        }
        if (lid == Lid.OPEN && phase >= AJAR_TICKS + GRACE_TICKS) eye.watch(server, pos, state.getValue(TempleNightEyeBlock.FACING));
    }

    private void watch(ServerLevel level, BlockPos pos, Direction facing) {
        Vec3 out = Vec3.atLowerCornerOf(facing.getNormal());
        Vec3 pupil = Vec3.atCenterOf(pos).add(out.scale(0.6));
        for (ServerPlayer player : level.players()) {
            if (!TempleGates.plays(player) || struck.contains(player.getUUID()) || !TempleNight.carriesLight(player)) continue;
            Vec3 face = player.getEyePosition();
            Vec3 ray = face.subtract(pupil);
            if (ray.length() > SIGHT || ray.normalize().dot(out) < FIELD) continue;
            if (level.clip(new ClipContext(pupil, face, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() != HitResult.Type.MISS) continue;
            strike(level, player, pupil, ray);
        }
    }

    private void strike(ServerLevel level, ServerPlayer player, Vec3 pupil, Vec3 ray) {
        struck.add(player.getUUID());
        for (double along = 0.0; along < ray.length(); along += 0.5) {
            Vec3 spark = pupil.add(ray.normalize().scale(along));
            level.sendParticles(ParticleTypes.END_ROD, spark.x, spark.y, spark.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        player.hurt(level.damageSources().magic(), DAMAGE);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, DARKNESS_TICKS, 0, false, false));
        Vec3 push = ray.multiply(1.0, 0.0, 1.0).normalize().scale(PUSH);
        player.push(push.x, 0.25, push.z);
        player.hurtMarked = true;
        level.playSound(null, player.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.BLOCKS, 0.6F, 1.3F);
    }
}
