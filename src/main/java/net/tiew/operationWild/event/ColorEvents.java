package net.tiew.operationWild.event;

import net.minecraft.world.level.LightLayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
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
    private static final int DEEP_KELP_TINT = 0xFF72C2FF;
    private static final int DEEP_MOSS_TINT = 0xFFA6D8FF;
    private static final int DEEP_MUSHROOM_TINT = 0xFF94B6FF;
    private static final int MIDNIGHT_CAP_TINT = 0xFF9098A8;
    private static final int MIDNIGHT_PLANT_TINT = 0xFFA0A8B8;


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
        event.register((state, world, pos, tintIndex) -> world != null && pos != null && world.getBrightness(LightLayer.SKY, pos) == 0 ? DEEP_KELP_TINT : 0xFFFFFFFF,
                OWBlocks.ABYSSAL_KELP.get(), OWBlocks.GLOWING_KELP.get(),
                OWBlocks.ABYSSAL_ALGAE.get(), OWBlocks.ABYSSAL_FERN.get(), OWBlocks.ABYSSAL_FLOWER.get(),
                OWBlocks.POTTED_ABYSSAL_KELP.get(), OWBlocks.POTTED_GLOWING_KELP.get(),
                OWBlocks.POTTED_ABYSSAL_ALGAE.get(), OWBlocks.POTTED_ABYSSAL_FERN.get(), OWBlocks.POTTED_ABYSSAL_FLOWER.get());
        event.register((state, world, pos, tintIndex) -> world != null && pos != null && isBuried(world, pos) ? DEEP_MOSS_TINT : 0xFFFFFFFF, OWBlocks.ABYSSAL_MOSS.get(), OWBlocks.ABYSSAL_MOSS_VEIL.get());
        event.register((state, world, pos, tintIndex) -> world != null && pos != null && world.getBrightness(LightLayer.SKY, pos) == 0 ? DEEP_MUSHROOM_TINT : 0xFFFFFFFF, OWBlocks.ABYSSAL_MUSHROOM.get(), OWBlocks.POTTED_ABYSSAL_MUSHROOM.get());
        event.register((state, world, pos, tintIndex) -> world != null && pos != null && world.getBrightness(LightLayer.SKY, pos) == 0 ? MIDNIGHT_CAP_TINT : 0xFFFFFFFF, OWBlocks.VIOLET_MIDNIGHT_MUSHROOM_BLOCK.get(), OWBlocks.PINK_MIDNIGHT_MUSHROOM_BLOCK.get(), OWBlocks.MIDNIGHT_MUSHROOM_GILLS.get());
        event.register((state, world, pos, tintIndex) -> world != null && pos != null && world.getBrightness(LightLayer.SKY, pos) == 0 ? MIDNIGHT_PLANT_TINT : 0xFFFFFFFF, OWBlocks.MIDNIGHT_ALGAE.get(), OWBlocks.TALL_MIDNIGHT_ALGAE.get(), OWBlocks.MIDNIGHT_ANEMONE.get(), OWBlocks.MIDNIGHT_FLOWER.get(),
                OWBlocks.POTTED_MIDNIGHT_ANEMONE.get(), OWBlocks.POTTED_MIDNIGHT_FLOWER.get());
    }

    private static boolean isBuried(BlockAndTintGetter world, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (world.getBrightness(LightLayer.SKY, pos.relative(side)) > 0) return false;
        }
        return true;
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