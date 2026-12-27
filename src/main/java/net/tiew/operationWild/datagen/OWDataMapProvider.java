package net.tiew.operationWild.datagen;

import net.tiew.operationWild.item.OWItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.tiew.operationWild.block.OWBlocks;

import java.util.concurrent.CompletableFuture;

public class OWDataMapProvider extends DataMapProvider {

    public OWDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather() {
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(itemKey(OWBlocks.REDWOOD_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.REDWOOD_LEAVES), new Compostable(0.3F), false);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(itemKey(OWBlocks.EBONY_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.EBONY_LEAVES), new Compostable(0.3F), false);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(itemKey(OWBlocks.CYPRESS_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.CYPRESS_LEAVES), new Compostable(0.3F), false);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(itemKey(OWBlocks.BAOBAB_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.BAOBAB_LEAVES), new Compostable(0.3F), false);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(itemKey(OWBlocks.PINE_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.PINE_LEAVES), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.LARCH_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.LARCH_LEAVES), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.PALM_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.PALM_LEAVES), new Compostable(0.3F), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.BAOBAB_FRUIT.getId()), new Compostable(0.65F), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.DRAGON_FRUIT.getId()), new Compostable(0.65F), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.OPEN_DRAGON_FRUIT.getId()), new Compostable(0.65F), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.MANGO.getId()), new Compostable(0.65F), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.BANANA.getId()), new Compostable(0.65F), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.DATES.getId()), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.WILLOW_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.WILLOW_LEAVES), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.ABYSSAL_KELP), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.ABYSSAL_ALGAE), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.ABYSSAL_FERN), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.TALL_ABYSSAL_ALGAE), new Compostable(0.5F), false)
                .add(itemKey(OWBlocks.TALL_ABYSSAL_FERN), new Compostable(0.5F), false)
                .add(itemKey(OWBlocks.ABYSSAL_FLOWER), new Compostable(0.65F), false)
                .add(itemKey(OWBlocks.ABYSSAL_MUSHROOM), new Compostable(0.65F), false)
                .add(itemKey(OWBlocks.MIDNIGHT_ALGAE), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.TALL_MIDNIGHT_ALGAE), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.MIDNIGHT_ANEMONE), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.MIDNIGHT_FLOWER), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.GIANT_TUBE_WORMS), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.BLAZING_CORAL), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.SULFUR_SPONGE), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.VIOLET_MIDNIGHT_MUSHROOM_BLOCK), new Compostable(0.85F), false)
                .add(itemKey(OWBlocks.PINK_MIDNIGHT_MUSHROOM_BLOCK), new Compostable(0.85F), false)
                .add(itemKey(OWBlocks.MIDNIGHT_MUSHROOM_GILLS), new Compostable(0.85F), false)
                .add(itemKey(OWBlocks.MIDNIGHT_MUSHROOM_STEM), new Compostable(0.85F), false)
                .add(itemKey(OWBlocks.ABYSSAL_MOSS), new Compostable(0.65F), false)
                .add(itemKey(OWBlocks.ABYSSAL_MOSS_VEIL), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.RED_ALGAE), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.PURPLE_ALGAE), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.REED), new Compostable(0.5F), false);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(ResourceKey.create(Registries.ITEM, OWItems.ALPINE_BERRIES.getId()), new Compostable(0.3F), false);
        this.builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(ResourceKey.create(Registries.ITEM, OWItems.WHALE_GREASE.getId()), new FurnaceFuel(24000), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.CRUSTED_LAVA_BUCKET.getId()), new FurnaceFuel(24000), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.CRUDE_OIL.getId()), new FurnaceFuel(8000), false)
                .add(ResourceKey.create(Registries.ITEM, OWItems.FUEL_CAN.getId()), new FurnaceFuel(24000), false);
    }

    private static ResourceKey<Item> itemKey(DeferredBlock<?> block) {
        return ResourceKey.create(Registries.ITEM, block.getId());
    }
}
