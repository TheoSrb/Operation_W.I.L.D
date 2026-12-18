package net.tiew.operationWild.block;

import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.tiew.operationWild.entity.vehicle.OWBoatTypes;
import net.tiew.operationWild.item.OWItems;

public class OWWoodSetup {

    public static void commonSetup() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        flammable(fire, 5, 5, OWBlocks.EBONY_LOG.get(), OWBlocks.EBONY_WOOD.get(), OWBlocks.STRIPPED_EBONY_LOG.get(), OWBlocks.STRIPPED_EBONY_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.EBONY_PLANKS.get(), OWBlocks.EBONY_STAIRS.get(), OWBlocks.EBONY_SLAB.get(), OWBlocks.EBONY_FENCE.get(), OWBlocks.EBONY_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.EBONY_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.CYPRESS_LOG.get(), OWBlocks.CYPRESS_WOOD.get(), OWBlocks.STRIPPED_CYPRESS_LOG.get(), OWBlocks.STRIPPED_CYPRESS_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.CYPRESS_PLANKS.get(), OWBlocks.CYPRESS_STAIRS.get(), OWBlocks.CYPRESS_SLAB.get(), OWBlocks.CYPRESS_FENCE.get(), OWBlocks.CYPRESS_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.CYPRESS_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.BAOBAB_LOG.get(), OWBlocks.BAOBAB_WOOD.get(), OWBlocks.STRIPPED_BAOBAB_LOG.get(), OWBlocks.STRIPPED_BAOBAB_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.BAOBAB_PLANKS.get(), OWBlocks.BAOBAB_STAIRS.get(), OWBlocks.BAOBAB_SLAB.get(), OWBlocks.BAOBAB_FENCE.get(), OWBlocks.BAOBAB_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.BAOBAB_LEAVES.get());

        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.EBONY_SAPLING.getId(), OWBlocks.POTTED_EBONY_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.CYPRESS_SAPLING.getId(), OWBlocks.POTTED_CYPRESS_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.BAOBAB_SAPLING.getId(), OWBlocks.POTTED_BAOBAB_SAPLING);

        Boat.Type ebony = OWBoatTypes.EBONY.getValue();
        DispenserBlock.registerBehavior(OWItems.EBONY_BOAT.get(), new BoatDispenseItemBehavior(ebony));
        DispenserBlock.registerBehavior(OWItems.EBONY_CHEST_BOAT.get(), new BoatDispenseItemBehavior(ebony, true));
        Boat.Type cypress = OWBoatTypes.CYPRESS.getValue();
        DispenserBlock.registerBehavior(OWItems.CYPRESS_BOAT.get(), new BoatDispenseItemBehavior(cypress));
        DispenserBlock.registerBehavior(OWItems.CYPRESS_CHEST_BOAT.get(), new BoatDispenseItemBehavior(cypress, true));
        Boat.Type baobab = OWBoatTypes.BAOBAB.getValue();
        DispenserBlock.registerBehavior(OWItems.BAOBAB_BOAT.get(), new BoatDispenseItemBehavior(baobab));
        DispenserBlock.registerBehavior(OWItems.BAOBAB_CHEST_BOAT.get(), new BoatDispenseItemBehavior(baobab, true));
    }

    public static void addSignBlocks(BlockEntityTypeAddBlocksEvent event) {
        event.modify(BlockEntityType.SIGN, OWBlocks.EBONY_SIGN.get(), OWBlocks.EBONY_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.EBONY_HANGING_SIGN.get(), OWBlocks.EBONY_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.CYPRESS_SIGN.get(), OWBlocks.CYPRESS_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.CYPRESS_HANGING_SIGN.get(), OWBlocks.CYPRESS_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.BAOBAB_SIGN.get(), OWBlocks.BAOBAB_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.BAOBAB_HANGING_SIGN.get(), OWBlocks.BAOBAB_WALL_HANGING_SIGN.get());
    }

    private static void flammable(FireBlock fire, int encouragement, int flammability, Block... blocks) {
        for (Block block : blocks) {
            fire.setFlammable(block, encouragement, flammability);
        }
    }
}
