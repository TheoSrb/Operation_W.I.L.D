package net.tiew.operationWild.manuscript;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.bosses.OWBossEntity;

import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWManuscriptBosses {

    private static final double WITNESS_RADIUS = 96.0;

    private OWManuscriptBosses() {
    }

    public static List<EntityType<? extends OWBossEntity>> types() {
        return List.of(OWEntityRegistry.PLANT_EMPRESS.get(), OWEntityRegistry.MORVETH.get(), OWEntityRegistry.MAYA_GUARDIAN.get());
    }

    public static List<EntityType<? extends OWBossEntity>> playable() {
        return List.of(OWEntityRegistry.PLANT_EMPRESS.get());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof OWBossEntity boss) || boss.getServer() == null) return;
        OWManuscriptLedger ledger = OWManuscriptLedger.get(boss.getServer());
        for (ServerPlayer player : boss.getServer().getPlayerList().getPlayers()) {
            if (player.level() == boss.level() && !player.isSpectator() && player.distanceToSqr(boss) <= WITNESS_RADIUS * WITNESS_RADIUS) {
                ledger.recordBoss(player, boss.getType());
            }
        }
    }
}
