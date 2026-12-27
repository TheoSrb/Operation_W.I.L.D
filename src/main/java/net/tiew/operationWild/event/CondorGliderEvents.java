package net.tiew.operationWild.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.item.custom.CondorGliderItem;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class CondorGliderEvents {

    private static final double LONG_GLIDE = 100.0;
    private static final Map<ServerPlayer, Double> TAKEOFF_HEIGHTS = new WeakHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack glider = CondorGliderItem.held(player);
        if (glider.isEmpty()) {
            TAKEOFF_HEIGHTS.remove(player);
            return;
        }

        boolean open = CondorGliderItem.isOpen(glider);
        if (!CondorGliderItem.canGlide(player)) {
            if (open) glider.remove(OWDataComponentTypes.GLIDER_OPEN.get());
            TAKEOFF_HEIGHTS.remove(player);
            return;
        }
        if (!open) {
            if (player.fallDistance < CondorGliderItem.OPENING_FALL) return;
            glider.set(OWDataComponentTypes.GLIDER_OPEN.get(), true);
            player.level().playSound(null, player.getX(), player.getY(1.0), player.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.8f, 0.8f);
        }

        player.resetFallDistance();
        if (TAKEOFF_HEIGHTS.merge(player, player.getY(), Math::max) - player.getY() >= LONG_GLIDE) {
            OWAdvancementAwards.grant(player, OWAdvancements.GROWING_WINGS);
        }
        if (player.tickCount % CondorGliderItem.WEAR_INTERVAL_TICKS == 0) {
            glider.hurtAndBreak(1, player, glider == player.getMainHandItem() ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
    }
}
