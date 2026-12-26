package net.tiew.operationWild.client;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.custom.CondorGliderItem;
import net.tiew.operationWild.item.custom.IvoryBowItem;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class CondorGliderController {

    private static final float BOW_ZOOM = 0.15f;

    private static boolean gliding = false;
    private static double sink = 0;

    private CondorGliderController() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() || !player.isLocalPlayer()) return;

        if (!CondorGliderItem.canGlide(player)) {
            gliding = false;
            return;
        }
        if (!gliding && player.fallDistance < CondorGliderItem.OPENING_FALL) return;

        Vec3 motion = player.getDeltaMovement();
        if (!gliding) sink = Math.max(0, -motion.y);
        gliding = true;
        sink += (CondorGliderItem.SINK - sink) * CondorGliderItem.SINK_RESPONSE;

        double ahead = CondorGliderItem.DRIFT_SPEED;
        if (player.zza > 0) ahead = CondorGliderItem.FORWARD_SPEED;
        else if (player.zza < 0) ahead = 0;
        Vec3 heading = Vec3.directionFromRotation(0f, player.getYRot());
        Vec3 left = new Vec3(heading.z, 0, -heading.x);
        Vec3 wanted = heading.scale(ahead).add(left.scale(Math.signum(player.xxa) * CondorGliderItem.SIDE_SPEED));
        double x = motion.x + (wanted.x - motion.x) * CondorGliderItem.STEERING;
        double z = motion.z + (wanted.z - motion.z) * CondorGliderItem.STEERING;

        player.setDeltaMovement(x, -sink, z);
        player.resetFallDistance();
    }

    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (!player.isUsingItem() || !(player.getUseItem().getItem() instanceof IvoryBowItem)) return;
        float draw = Math.min(1f, IvoryBowItem.drawProgress(player.getUseItem(), player));
        event.setNewFovModifier(event.getNewFovModifier() * (1f - draw * draw * BOW_ZOOM));
    }
}
