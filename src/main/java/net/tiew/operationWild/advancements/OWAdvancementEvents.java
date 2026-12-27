package net.tiew.operationWild.advancements;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.animals.flying.CondorEntity;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import net.tiew.operationWild.entity.misc.Submarine;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWAdvancementEvents {

    private static final int CHECK_TICKS = 20;
    private static final double CLOUD_HEIGHT = 192.0;

    private OWAdvancementEvents() {
    }

    private static boolean isFullyLoaded(Submarine submarine) {
        for (int slot = submarine.getFirstModuleSlot(); slot < submarine.getFirstExtraHoldSlot(); slot++) {
            if (submarine.getInventory().getStackInSlot(slot).isEmpty()) return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) OWAdvancementAwards.refreshNotebook(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % CHECK_TICKS != 0) return;
        if (player.getVehicle() instanceof CondorEntity && player.getY() > CLOUD_HEIGHT) {
            OWAdvancementAwards.grant(player, OWAdvancements.ABOVE_THE_CLOUDS);
        }
        if (player.getVehicle() instanceof Submarine submarine) {
            if (submarine instanceof SeaTitanEntity) OWAdvancementAwards.grant(player, OWAdvancements.GIANT_ROBOT);
            if (isFullyLoaded(submarine)) OWAdvancementAwards.grant(player, OWAdvancements.FULLY_LOADED);
        }
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof IOWCarriedCompanion companion && companion.isCarried()) {
                OWAdvancementAwards.grant(player, OWAdvancements.SHOULDER_PERCH);
                return;
            }
        }
    }
}
