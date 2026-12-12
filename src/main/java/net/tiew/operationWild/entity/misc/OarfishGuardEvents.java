package net.tiew.operationWild.entity.misc;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OarfishGuardEvents {

    private OarfishGuardEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide() || event.getAmount() <= 0f) return;
        float remaining = OarfishEntity.redirectGuardedDamage(event.getEntity(), event.getSource(), event.getAmount());
        if (remaining <= 0f) event.setCanceled(true);
        else if (remaining != event.getAmount()) event.setAmount(remaining);
    }
}
