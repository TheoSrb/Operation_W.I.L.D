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
        flammable(fire, 5, 5, OWBlocks.REDWOOD_LOG.get(), OWBlocks.REDWOOD_WOOD.get(), OWBlocks.STRIPPED_REDWOOD_LOG.get(), OWBlocks.STRIPPED_REDWOOD_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.REDWOOD_PLANKS.get(), OWBlocks.REDWOOD_STAIRS.get(), OWBlocks.REDWOOD_SLAB.get(), OWBlocks.REDWOOD_FENCE.get(), OWBlocks.REDWOOD_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.REDWOOD_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.EBONY_LOG.get(), OWBlocks.EBONY_WOOD.get(), OWBlocks.STRIPPED_EBONY_LOG.get(), OWBlocks.STRIPPED_EBONY_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.EBONY_PLANKS.get(), OWBlocks.EBONY_STAIRS.get(), OWBlocks.EBONY_SLAB.get(), OWBlocks.EBONY_FENCE.get(), OWBlocks.EBONY_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.EBONY_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.CYPRESS_LOG.get(), OWBlocks.CYPRESS_WOOD.get(), OWBlocks.STRIPPED_CYPRESS_LOG.get(), OWBlocks.STRIPPED_CYPRESS_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.CYPRESS_PLANKS.get(), OWBlocks.CYPRESS_STAIRS.get(), OWBlocks.CYPRESS_SLAB.get(), OWBlocks.CYPRESS_FENCE.get(), OWBlocks.CYPRESS_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.CYPRESS_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.BAOBAB_LOG.get(), OWBlocks.BAOBAB_WOOD.get(), OWBlocks.STRIPPED_BAOBAB_LOG.get(), OWBlocks.STRIPPED_BAOBAB_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.BAOBAB_PLANKS.get(), OWBlocks.BAOBAB_STAIRS.get(), OWBlocks.BAOBAB_SLAB.get(), OWBlocks.BAOBAB_FENCE.get(), OWBlocks.BAOBAB_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.BAOBAB_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.PINE_LOG.get(), OWBlocks.PINE_WOOD.get(), OWBlocks.STRIPPED_PINE_LOG.get(), OWBlocks.STRIPPED_PINE_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.PINE_PLANKS.get(), OWBlocks.PINE_STAIRS.get(), OWBlocks.PINE_SLAB.get(), OWBlocks.PINE_FENCE.get(), OWBlocks.PINE_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.PINE_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.LARCH_LOG.get(), OWBlocks.LARCH_WOOD.get(), OWBlocks.STRIPPED_LARCH_LOG.get(), OWBlocks.STRIPPED_LARCH_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.LARCH_PLANKS.get(), OWBlocks.LARCH_STAIRS.get(), OWBlocks.LARCH_SLAB.get(), OWBlocks.LARCH_FENCE.get(), OWBlocks.LARCH_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.LARCH_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.PALM_LOG.get(), OWBlocks.PALM_WOOD.get(), OWBlocks.STRIPPED_PALM_LOG.get(), OWBlocks.STRIPPED_PALM_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.PALM_PLANKS.get(), OWBlocks.PALM_STAIRS.get(), OWBlocks.PALM_SLAB.get(), OWBlocks.PALM_FENCE.get(), OWBlocks.PALM_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.PALM_LEAVES.get());
        flammable(fire, 5, 5, OWBlocks.WILLOW_LOG.get(), OWBlocks.WILLOW_WOOD.get(), OWBlocks.STRIPPED_WILLOW_LOG.get(), OWBlocks.STRIPPED_WILLOW_WOOD.get());
        flammable(fire, 5, 20, OWBlocks.WILLOW_PLANKS.get(), OWBlocks.WILLOW_STAIRS.get(), OWBlocks.WILLOW_SLAB.get(), OWBlocks.WILLOW_FENCE.get(), OWBlocks.WILLOW_FENCE_GATE.get());
        flammable(fire, 30, 60, OWBlocks.WILLOW_LEAVES.get());

        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.REDWOOD_SAPLING.getId(), OWBlocks.POTTED_REDWOOD_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.EBONY_SAPLING.getId(), OWBlocks.POTTED_EBONY_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.CYPRESS_SAPLING.getId(), OWBlocks.POTTED_CYPRESS_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.BAOBAB_SAPLING.getId(), OWBlocks.POTTED_BAOBAB_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.PINE_SAPLING.getId(), OWBlocks.POTTED_PINE_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.LARCH_SAPLING.getId(), OWBlocks.POTTED_LARCH_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.PALM_SAPLING.getId(), OWBlocks.POTTED_PALM_SAPLING);
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.WILLOW_SAPLING.getId(), OWBlocks.POTTED_WILLOW_SAPLING);
        OWBlocks.POTTED_SEA_PLANTS.forEach((plant, pot) -> ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(plant.getId(), pot));

        DispenserBlock.registerBehavior(OWItems.CRUSTED_LAVA_BUCKET.get(), new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() {
            @Override
            protected net.minecraft.world.item.ItemStack execute(net.minecraft.core.dispenser.BlockSource source, net.minecraft.world.item.ItemStack stack) {
                net.minecraft.core.BlockPos front = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                boolean poured = ((net.tiew.operationWild.item.custom.CrustedLavaBucketItem) stack.getItem()).emptyContents(null, source.level(), front, null);
                return poured ? this.consumeWithRemainder(source, stack, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BUCKET)) : super.execute(source, stack);
            }
        });

        DispenserBlock.registerBehavior(OWItems.BATHYNOME_BUCKET.get(), new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() {
            @Override
            protected net.minecraft.world.item.ItemStack execute(net.minecraft.core.dispenser.BlockSource source, net.minecraft.world.item.ItemStack stack) {
                net.minecraft.core.BlockPos front = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                net.minecraft.world.item.BucketItem bucket = (net.minecraft.world.item.BucketItem) stack.getItem();
                if (!bucket.emptyContents(null, source.level(), front, null, stack)) return super.execute(source, stack);
                bucket.checkExtraContent(null, source.level(), stack, front);
                return this.consumeWithRemainder(source, stack, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BUCKET));
            }
        });

        Boat.Type redwood = OWBoatTypes.REDWOOD.getValue();
        DispenserBlock.registerBehavior(OWItems.REDWOOD_BOAT.get(), new BoatDispenseItemBehavior(redwood));
        DispenserBlock.registerBehavior(OWItems.REDWOOD_CHEST_BOAT.get(), new BoatDispenseItemBehavior(redwood, true));
        Boat.Type ebony = OWBoatTypes.EBONY.getValue();
        DispenserBlock.registerBehavior(OWItems.EBONY_BOAT.get(), new BoatDispenseItemBehavior(ebony));
        DispenserBlock.registerBehavior(OWItems.EBONY_CHEST_BOAT.get(), new BoatDispenseItemBehavior(ebony, true));
        Boat.Type cypress = OWBoatTypes.CYPRESS.getValue();
        DispenserBlock.registerBehavior(OWItems.CYPRESS_BOAT.get(), new BoatDispenseItemBehavior(cypress));
        DispenserBlock.registerBehavior(OWItems.CYPRESS_CHEST_BOAT.get(), new BoatDispenseItemBehavior(cypress, true));
        Boat.Type baobab = OWBoatTypes.BAOBAB.getValue();
        DispenserBlock.registerBehavior(OWItems.BAOBAB_BOAT.get(), new BoatDispenseItemBehavior(baobab));
        DispenserBlock.registerBehavior(OWItems.BAOBAB_CHEST_BOAT.get(), new BoatDispenseItemBehavior(baobab, true));
        Boat.Type pine = OWBoatTypes.PINE.getValue();
        DispenserBlock.registerBehavior(OWItems.PINE_BOAT.get(), new BoatDispenseItemBehavior(pine));
        DispenserBlock.registerBehavior(OWItems.PINE_CHEST_BOAT.get(), new BoatDispenseItemBehavior(pine, true));
        Boat.Type larch = OWBoatTypes.LARCH.getValue();
        DispenserBlock.registerBehavior(OWItems.LARCH_BOAT.get(), new BoatDispenseItemBehavior(larch));
        DispenserBlock.registerBehavior(OWItems.LARCH_CHEST_BOAT.get(), new BoatDispenseItemBehavior(larch, true));
        Boat.Type palm = OWBoatTypes.PALM.getValue();
        DispenserBlock.registerBehavior(OWItems.PALM_BOAT.get(), new BoatDispenseItemBehavior(palm));
        DispenserBlock.registerBehavior(OWItems.PALM_CHEST_BOAT.get(), new BoatDispenseItemBehavior(palm, true));
        Boat.Type willow = OWBoatTypes.WILLOW.getValue();
        DispenserBlock.registerBehavior(OWItems.WILLOW_BOAT.get(), new BoatDispenseItemBehavior(willow));
        DispenserBlock.registerBehavior(OWItems.WILLOW_CHEST_BOAT.get(), new BoatDispenseItemBehavior(willow, true));
    }

    public static void addSignBlocks(BlockEntityTypeAddBlocksEvent event) {
        event.modify(BlockEntityType.SIGN, OWBlocks.REDWOOD_SIGN.get(), OWBlocks.REDWOOD_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.REDWOOD_HANGING_SIGN.get(), OWBlocks.REDWOOD_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.EBONY_SIGN.get(), OWBlocks.EBONY_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.EBONY_HANGING_SIGN.get(), OWBlocks.EBONY_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.CYPRESS_SIGN.get(), OWBlocks.CYPRESS_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.CYPRESS_HANGING_SIGN.get(), OWBlocks.CYPRESS_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.BAOBAB_SIGN.get(), OWBlocks.BAOBAB_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.BAOBAB_HANGING_SIGN.get(), OWBlocks.BAOBAB_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.PINE_SIGN.get(), OWBlocks.PINE_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.PINE_HANGING_SIGN.get(), OWBlocks.PINE_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.LARCH_SIGN.get(), OWBlocks.LARCH_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.LARCH_HANGING_SIGN.get(), OWBlocks.LARCH_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.PALM_SIGN.get(), OWBlocks.PALM_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.PALM_HANGING_SIGN.get(), OWBlocks.PALM_WALL_HANGING_SIGN.get());
        event.modify(BlockEntityType.SIGN, OWBlocks.WILLOW_SIGN.get(), OWBlocks.WILLOW_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN, OWBlocks.WILLOW_HANGING_SIGN.get(), OWBlocks.WILLOW_WALL_HANGING_SIGN.get());
    }

    private static void flammable(FireBlock fire, int encouragement, int flammability, Block... blocks) {
        for (Block block : blocks) {
            fire.setFlammable(block, encouragement, flammability);
        }
    }
}
