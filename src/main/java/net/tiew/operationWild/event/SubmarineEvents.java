package net.tiew.operationWild.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.Submarine;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class SubmarineEvents {

    private SubmarineEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob hunter) || hunter.level().isClientSide()) return;
        LivingEntity next = event.getNewAboutToBeSetTarget();
        LivingEntity prey = next == null || event.isCanceled() ? hunter.getTarget() : next;
        if (prey == null || !(prey.getRootVehicle() instanceof Submarine submarine) || !submarine.isHiddenFrom(hunter)) return;
        if (event.getTargetType() != LivingChangeTargetEvent.LivingTargetType.MOB_TARGET) {
            event.setCanceled(true);
            return;
        }
        event.setCanceled(false);
        event.setNewAboutToBeSetTarget(null);
    }
}
