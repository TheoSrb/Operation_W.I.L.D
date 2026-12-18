package net.tiew.operationWild.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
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
                .add(itemKey(OWBlocks.EBONY_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.EBONY_LEAVES), new Compostable(0.3F), false);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(itemKey(OWBlocks.CYPRESS_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.CYPRESS_LEAVES), new Compostable(0.3F), false);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(itemKey(OWBlocks.BAOBAB_SAPLING), new Compostable(0.3F), false)
                .add(itemKey(OWBlocks.BAOBAB_LEAVES), new Compostable(0.3F), false);
    }

    private static ResourceKey<Item> itemKey(DeferredBlock<?> block) {
        return ResourceKey.create(Registries.ITEM, block.getId());
    }
}
