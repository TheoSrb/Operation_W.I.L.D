package net.tiew.operationWild.event;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.FoliageColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;

public class ColorEvents {

    public static void register(IEventBus modBus) {
        modBus.addListener(ColorEvents::registerBlockColors);
        modBus.addListener(ColorEvents::registerItemColors);
    }

    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, world, pos, tintIndex) -> {
            if (world != null && pos != null) {
                return BiomeColors.getAverageFoliageColor(world, pos);
            }
            return FoliageColor.getDefaultColor();
        }, OWBlocks.REDWOOD_LEAVES.get(), OWBlocks.EBONY_LEAVES.get(), OWBlocks.CYPRESS_LEAVES.get(), OWBlocks.BAOBAB_LEAVES.get(), OWBlocks.PINE_LEAVES.get(), OWBlocks.LARCH_LEAVES.get(), OWBlocks.PALM_LEAVES.get(), OWBlocks.WILLOW_LEAVES.get());
    }

    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            return FoliageColor.getDefaultColor();
        }, OWBlocks.REDWOOD_LEAVES.get(), OWBlocks.EBONY_LEAVES.get(), OWBlocks.PINE_LEAVES.get(), OWBlocks.LARCH_LEAVES.get(), OWBlocks.PALM_LEAVES.get());
        event.register((stack, tintIndex) -> 0xFF5E7450, OWBlocks.CYPRESS_LEAVES.get());
        event.register((stack, tintIndex) -> 0xFF587A3A, OWBlocks.BAOBAB_LEAVES.get());
        event.register((stack, tintIndex) -> 0xFF9CB85C, OWBlocks.WILLOW_LEAVES.get());
    }
}