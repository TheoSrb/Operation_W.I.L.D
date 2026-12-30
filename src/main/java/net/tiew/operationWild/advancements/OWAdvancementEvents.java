package net.tiew.operationWild.advancements;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.StructureManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity;
import net.tiew.operationWild.entity.OWClimberEntity;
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

    private static void discoverStructures(ServerPlayer player) {
        StructureManager structures = player.serverLevel().structureManager();
        if (!structures.hasAnyStructureAt(player.blockPosition())) return;
        OWAdvancements.STRUCTURES.forEach((structure, id) -> {
            if (structures.getStructureWithPieceAt(player.blockPosition(), holder -> holder.is(structure)).isValid()) OWAdvancementAwards.grant(player, id);
        });
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) OWAdvancementAwards.refreshCollections(player);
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
        if (!player.isSpectator()) discoverStructures(player);
        if (player.getVehicle() instanceof OWClimberEntity climber && climber.hangsUpsideDown()) {
            OWAdvancementAwards.grant(player, OWAdvancements.UPSIDE_DOWN);
        }
        int tarantulas = 0;
        for (Entity passenger : player.getPassengers()) {
            if (!(passenger instanceof IOWCarriedCompanion companion) || !companion.isCarried()) continue;
            OWAdvancementAwards.grant(player, OWAdvancements.SHOULDER_PERCH);
            if (passenger instanceof TarantulaEntity && ++tarantulas == 2) OWAdvancementAwards.grant(player, OWAdvancements.ONE_PER_ARM);
        }
    }
}
