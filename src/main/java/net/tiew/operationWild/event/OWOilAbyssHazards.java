package net.tiew.operationWild.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.custom.AbyssMistBlock;
import net.tiew.operationWild.block.custom.AbyssalLavaBlock;
import net.tiew.operationWild.block.custom.BlackSmokerBlock;
import net.tiew.operationWild.block.custom.MidnightVaporBlock;
import net.tiew.operationWild.block.custom.OilDepositBlock;
import net.tiew.operationWild.block.custom.ToxicMistBlock;
import net.tiew.operationWild.core.OWDamageSources;
import net.tiew.operationWild.entity.misc.Submarine;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWOilAbyssHazards {
    private static final int INTERVAL = 20;
    private static final float BODY_DAMAGE = 2.0F;
    private static final float HULL_DAMAGE = 0.025F;
    private static final float HULL_LAVA_DAMAGE = 0.05F;
    private static final double FIRE_HEIGHT = 2.5D;
    private static final double FIRE_REACH = 0.5D;
    private static final float BLAST_REACH = 1.5F;

    public enum Hazard {
        NONE, TOXIC, FIRE, LAVA
    }

    private OWOilAbyssHazards() {
    }

    public static Hazard hazardAt(Level level, AABB body) {
        AABB heat = body.inflate(FIRE_REACH, 0.0D, FIRE_REACH).expandTowards(0.0D, -FIRE_HEIGHT, 0.0D);
        boolean toxic = false;
        boolean fire = false;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(heat.minX, heat.minY, heat.minZ), BlockPos.containing(heat.maxX, heat.maxY, heat.maxZ))) {
            BlockState state = level.getBlockState(pos);
            if (AbyssalLavaBlock.touches(body, pos, state)) return Hazard.LAVA;
            if (OilDepositBlock.isBurning(state) || state.getBlock() instanceof BlackSmokerBlock) fire = true;
            if (!toxic && state.getBlock() instanceof ToxicMistBlock) toxic = body.intersects(mist(pos, state));
        }
        return fire ? Hazard.FIRE : toxic ? Hazard.TOXIC : Hazard.NONE;
    }

    public static boolean isInMist(Level level, Vec3 point) {
        return mistAt(level, point) instanceof ToxicMistBlock;
    }

    public static boolean isInVapor(Level level, Vec3 point) {
        return mistAt(level, point) instanceof MidnightVaporBlock;
    }

    private static @Nullable AbyssMistBlock mistAt(Level level, Vec3 point) {
        BlockPos pos = BlockPos.containing(point);
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof AbyssMistBlock block && mist(pos, state).contains(point) ? block : null;
    }

    private static AABB mist(BlockPos pos, BlockState state) {
        return new AABB(pos).setMaxY(pos.getY() + (state.getValue(ToxicMistBlock.SURFACE) ? ToxicMistBlock.SURFACE_HEIGHT : 1.0D));
    }

    public static Entity exposed(Entity rider) {
        return rider.getVehicle() == null ? rider : rider.getRootVehicle();
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % INTERVAL != 0) return;
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;
        ServerLevel level = player.serverLevel();
        Entity exposed = exposed(player);
        Hazard hazard = hazardAt(level, exposed.getBoundingBox());
        if (hazard == Hazard.NONE) return;
        if (hazard == Hazard.LAVA && !(exposed instanceof Submarine)) return;
        DamageSource source = switch (hazard) {
            case LAVA -> level.damageSources().lava();
            case FIRE -> level.damageSources().inFire();
            default -> OWDamageSources.createToxicMistDamage(level);
        };
        exposed.invulnerableTime = 0;
        if (exposed instanceof Submarine submarine) {
            submarine.hurt(source, submarine.getMaxHealth() * (hazard == Hazard.LAVA ? HULL_LAVA_DAMAGE : HULL_DAMAGE));
            return;
        }
        player.hurt(source, BODY_DAMAGE);
        if (exposed != player && exposed instanceof LivingEntity mount) mount.hurt(source, BODY_DAMAGE);
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide) return;
        double reach = event.getExplosion().radius() * BLAST_REACH + 1.0D;
        Vec3 center = event.getExplosion().center();
        int span = (int) Math.ceil(reach);
        BlockPos middle = BlockPos.containing(center);
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-span, -span, -span), middle.offset(span, span, span))) {
            if (pos.distToCenterSqr(center) <= reach * reach) OilDepositBlock.ignite(event.getLevel(), pos.immutable());
        }
    }
}
