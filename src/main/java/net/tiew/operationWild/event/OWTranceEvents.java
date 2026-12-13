package net.tiew.operationWild.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.effect.OWTrance;
import net.tiew.operationWild.networking.packets.to_client.TranceSyncPacket;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWTranceEvents {

    private OWTranceEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != victim && OWTrance.isEntranced(attacker)) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().getEntity() != null && event.getSource().getEntity() != victim && OWTrance.isEntranced(victim)) {
            OWTrance.breakTrance(victim);
        }
    }

    @SubscribeEvent
    public static void onCarrierFall(LivingFallEvent event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof net.minecraft.world.entity.player.Player player)) return;
        if (net.tiew.operationWild.entity.animals.flying.ToucanEntity.protectsFall(player)) {
            event.setDistance(0f);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() != null && OWTrance.isEntranced(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getTarget() instanceof LivingEntity target)) return;
        MobEffectInstance trance = target.getEffect(OWEffects.TRANCE);
        if (trance == null) return;
        PacketDistributor.sendToPlayer(player, new TranceSyncPacket(target.getId(), trance.getDuration()));
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEntity().level().isClientSide() || event.getEffectInstance().getEffect().value() != OWEffects.TRANCE.get()) return;
        OWTrance.sync(event.getEntity(), event.getEffectInstance().getDuration());
    }

    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEntity().level().isClientSide() || event.getEffect().value() != OWEffects.TRANCE.get()) return;
        OWTrance.sync(event.getEntity(), 0);
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        if (event.getEntity().level().isClientSide() || event.getEffectInstance() == null
                || event.getEffectInstance().getEffect().value() != OWEffects.TRANCE.get()) return;
        OWTrance.sync(event.getEntity(), 0);
    }
}
