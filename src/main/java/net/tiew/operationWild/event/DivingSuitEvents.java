package net.tiew.operationWild.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.custom.DivingSuitItem;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class DivingSuitEvents {

    private static final int AIR_REFILL = 4;
    private static final double SEABED_REACH = 1.0;
    private static final AttributeModifier SEABED_SLOWDOWN = new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "diving_suit_seabed_slowdown"), -0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    @SubscribeEvent
    public static void onBreathe(LivingBreatheEvent event) {
        if (!event.getEntity().isEyeInFluid(FluidTags.WATER) || !DivingSuitItem.isFullyWorn(event.getEntity())) return;
        event.setCanBreathe(true);
        event.setRefillAirAmount(AIR_REFILL);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        AttributeInstance swimSpeed = player.getAttribute(NeoForgeMod.SWIM_SPEED);
        if (swimSpeed == null) return;

        boolean slowed = DivingSuitItem.isFullyWorn(player) && isOnSeabed(player);
        if (slowed == swimSpeed.hasModifier(SEABED_SLOWDOWN.id())) return;

        if (slowed) swimSpeed.addTransientModifier(SEABED_SLOWDOWN);
        else swimSpeed.removeModifier(SEABED_SLOWDOWN.id());
    }

    private static boolean isOnSeabed(Player player) {
        return player.isUnderWater() && !player.isPassenger() && !player.isSpectator() && !player.getAbilities().flying
                && !player.level().noCollision(player, player.getBoundingBox().move(0.0, -SEABED_REACH, 0.0));
    }
}
