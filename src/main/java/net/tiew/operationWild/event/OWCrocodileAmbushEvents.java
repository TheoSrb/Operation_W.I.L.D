package net.tiew.operationWild.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWCrocodileAmbushEvents {

    private OWCrocodileAmbushEvents() {}

    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof CrocodileEntity) return;
        if (event.getEntity().getVehicle() instanceof CrocodileEntity croc && croc.isAmbushStealthed()) {
            event.modifyVisibility(croc.ambushVisibilityFactor(event.getLookingEntity()));
        }
    }
}
