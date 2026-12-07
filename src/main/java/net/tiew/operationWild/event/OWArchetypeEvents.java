package net.tiew.operationWild.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;

import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWArchetypeEvents {

    private OWArchetypeEvents() {
    }

    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || attacker == victim) return;

        OWEntity hitter = beastOf(attacker);
        if (hitter != null) hitter.markCombat();

        if (attacker instanceof LivingEntity) {
            OWEntity hit = beastOf(victim);
            if (hit != null) hit.markCombat();
        }
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        OWEntity killer = beastOf(event.getSource().getEntity());
        if (killer == null || killer == victim || !killer.isScout()) return;
        killer.setVitalEnergy(0f);
    }

    @Nullable
    private static OWEntity beastOf(@Nullable Entity entity) {
        if (entity instanceof OWEntity beast) return beast;
        if (entity instanceof Player player && player.getRootVehicle() instanceof OWEntity mount) return mount;
        return null;
    }
}
