package net.tiew.operationWild.event;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.flying.OwlEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Owl;
import net.tiew.operationWild.item.custom.ChainsawItem;
import net.tiew.operationWild.item.custom.SyringeRifleItem;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OwlHearing {

    private OwlHearing() {}

    @SubscribeEvent
    public static void onGameEvent(VanillaGameEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        double loudness = loudness(event.getVanillaEvent(), event.getContext());
        if (loudness > 0) broadcast(level, event.getEventPosition(), loudness);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.tickCount % Owl.CHAINSAW_NOISE_INTERVAL != 0 || !player.swinging || player.isSpectator()) return;
        if (!(player.level() instanceof ServerLevel level) || !(player.getMainHandItem().getItem() instanceof ChainsawItem)) return;
        broadcast(level, player.position(), Owl.HEARING_MACHINE);
    }

    public static void broadcast(ServerLevel level, Vec3 origin, double loudness) {
        AABB area = AABB.ofSize(origin, loudness * 2, loudness * 2, loudness * 2);
        for (OwlEntity owl : level.getEntitiesOfClass(OwlEntity.class, area, OwlEntity::isListening)) {
            Vec3 ears = owl.getEyePosition();
            if (ears.distanceToSqr(origin) > loudness * loudness || isMuffled(level, origin, ears)) continue;
            owl.hearNoise(origin);
        }
    }

    private static double loudness(Holder<GameEvent> event, GameEvent.Context context) {
        if (event.is(GameEvent.EXPLODE) || event.is(GameEvent.LIGHTNING_STRIKE)) return Owl.HEARING_BLAST;

        Entity source = context.sourceEntity();
        Player player = playerBehind(source);
        if (player == null || player.isSpectator()) return 0;

        if (event.is(GameEvent.PROJECTILE_SHOOT) && isHoldingRifle(player)) return Owl.HEARING_MACHINE;
        if (event.is(GameEvent.INSTRUMENT_PLAY)) return Owl.HEARING_BLAST;
        if (source.dampensVibrations()) return 0;
        if (context.affectedState() != null && context.affectedState().is(BlockTags.DAMPENS_VIBRATIONS)) return 0;
        if (event.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING) && player.isSteppingCarefully()) return 0;

        if (event.is(GameEvent.STEP)) return player.isSprinting() || source != player ? Owl.HEARING_SPRINT : Owl.HEARING_STEP;
        if (event.is(GameEvent.HIT_GROUND) || event.is(GameEvent.SPLASH)) return Owl.HEARING_SPRINT;
        if (event.is(GameEvent.BLOCK_DESTROY) || event.is(GameEvent.BLOCK_PLACE)) return Owl.HEARING_BLOCK;
        return event.is(GameEventTags.VIBRATIONS) ? Owl.HEARING_STEP : 0;
    }

    private static @Nullable Player playerBehind(@Nullable Entity source) {
        if (source instanceof Player player) return player;
        if (source instanceof Projectile projectile) return projectile.getOwner() instanceof Player player ? player : null;
        return source != null && source.getControllingPassenger() instanceof Player player ? player : null;
    }

    private static boolean isHoldingRifle(LivingEntity shooter) {
        return shooter.isHolding(stack -> stack.getItem() instanceof SyringeRifleItem);
    }

    private static boolean isMuffled(ServerLevel level, Vec3 origin, Vec3 ears) {
        return level.isBlockInLine(new ClipBlockStateContext(origin, ears, state -> state.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS)))
                .getType() == HitResult.Type.BLOCK;
    }
}
