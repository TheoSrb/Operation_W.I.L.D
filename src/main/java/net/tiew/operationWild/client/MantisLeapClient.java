package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.render.misc.MantisLeapAimPreview;
import net.tiew.operationWild.event.MantisLeapHandler;
import net.tiew.operationWild.item.custom.DoubleMantisBladeItem;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class MantisLeapClient {

    private static final float ZOOM = 0.12f;
    private static final double BRAKE_REACH = 0.55;

    private static boolean stalking = false;
    private static int leapTicks = 0;
    private static Vec3 last = Vec3.ZERO;

    private MantisLeapClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            stalking = false;
            leapTicks = 0;
            return;
        }
        if (Minecraft.getInstance().isPaused()) return;

        boolean stalks = DoubleMantisBladeItem.isStalking(player);
        if (stalks && player.getTicksUsingItem() == DoubleMantisBladeItem.FULL_CHARGE_TICKS) player.playSound(SoundEvents.TRIPWIRE_CLICK_ON, 0.5f, 1.6f);
        if (stalking && !stalks && player.getMainHandItem().getItem() instanceof DoubleMantisBladeItem blade && player.getCooldowns().isOnCooldown(blade)) {
            leapTicks = MantisLeapHandler.LEAP_TICKS;
        }
        stalking = stalks;
        if (leapTicks > 0) brake(player);
        last = player.position();
    }

    private static void brake(LocalPlayer player) {
        leapTicks--;
        if (player.level().getEntitiesOfClass(LivingEntity.class, MantisLeapHandler.claws(player, last, BRAKE_REACH),
                target -> DoubleMantisBladeItem.canStrike(player, target)).isEmpty()) return;
        leapTicks = 0;
        player.setDeltaMovement(0, Math.min(player.getDeltaMovement().y, 0.05), 0);
    }

    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        if (!DoubleMantisBladeItem.isStalking(event.getPlayer())) return;
        float power = DoubleMantisBladeItem.power(event.getPlayer().getTicksUsingItem());
        event.setNewFovModifier(event.getNewFovModifier() * (1f - power * ZOOM));
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) MantisLeapAimPreview.render(event);
    }
}
