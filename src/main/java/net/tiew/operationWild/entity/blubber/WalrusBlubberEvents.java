package net.tiew.operationWild.entity.blubber;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class WalrusBlubberEvents {

    private WalrusBlubberEvents() {
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        Projectile projectile = event.getProjectile();
        Entity victim = hit.getEntity();

        WalrusEntity thrower = WalrusBlubber.returnedBy(projectile.level(), projectile);
        if (thrower != null && (thrower.isWallAlly(victim) || isReturnedBy(thrower, victim))) {
            event.setCanceled(true);
            return;
        }

        if (!(victim.getRootVehicle() instanceof WalrusEntity walrus) || !walrus.isBlubberCatching()) return;
        if (projectile.level() instanceof ServerLevel level) {
            if (walrus.getBlubber().capture(level, projectile)) event.setCanceled(true);
        } else if (walrus.canStickOnClient(projectile)) {
            event.setCanceled(true);
        }
    }

    private static boolean isReturnedBy(WalrusEntity walrus, Entity entity) {
        return entity instanceof Projectile other && WalrusBlubber.returnedBy(other.level(), other) == walrus;
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || event.getAmount() <= 0f) return;

        if (event.getSource().getDirectEntity() instanceof Projectile projectile) {
            WalrusEntity thrower = WalrusBlubber.returnedBy(victim.level(), projectile);
            if (thrower != null && thrower.isWallAlly(victim)) {
                event.setCanceled(true);
                return;
            }
        }

        if (victim instanceof WalrusEntity walrus) {
            event.setAmount(walrus.shareDamageWithWall(event.getSource(), event.getAmount()));
        } else if (victim.getVehicle() instanceof WalrusEntity walrus) {
            boolean handedToMount = event.getSource().getEntity() instanceof Mob mob && !(mob instanceof OWEntity);
            if (!handedToMount) event.setAmount(walrus.shareDamageWithWall(event.getSource(), event.getAmount()));
        }
    }
}
