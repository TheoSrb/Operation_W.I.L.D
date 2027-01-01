package net.tiew.operationWild.datagen;

import net.tiew.operationWild.block.custom.DateClusterBlock;
import net.tiew.operationWild.block.custom.DragonFruitBlock;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.MeatBlock;
import net.tiew.operationWild.block.custom.SavageBerryBushBlock;
import net.tiew.operationWild.item.OWItems;

import java.util.Set;
import java.util.stream.Collectors;

public class OWBlockLootTableProvider extends BlockLootSubProvider {

    protected OWBlockLootTableProvider(HolderLookup.Provider provider) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), provider);
    }

    private LootTable.Builder berryBush(Block block, Item berries) {
        HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.applyExplosionDecay(
                block,LootTable.lootTable().withPool(LootPool.lootPool().when(
                                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SavageBerryBushBlock.AGE, 3))
                                ).add(LootItem.lootTableItem(berries))
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 3.0F)))
                                .apply(ApplyBonusCount.addUniformBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))
                ).withPool(LootPool.lootPool().when(
                                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SavageBerryBushBlock.AGE, 2))
                                ).add(LootItem.lootTableItem(berries))
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                                .apply(ApplyBonusCount.addUniformBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))
                ));
    }

    private LootPool.Builder dragonFruitPool(Block block, Item fruit, boolean halved) {
        return applyExplosionCondition(block, LootPool.lootPool().add(LootItem.lootTableItem(fruit)
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DragonFruitBlock.HALVED, halved)))));
    }

    private LootTable.Builder intactMeat(Block block) {
        return LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool().add(LootItem.lootTableItem(block)
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(MeatBlock.BITES, 0))))));
    }

    @Override
    protected void generate() {
        /*dropSelf(OWBlocks.JADE_ORE.get());
        this.add(OWBlocks.JADE_ORE.get(), block -> createOreDrop(OWBlocks.JADE_ORE.get(), OWItems.JADE.get()));*/

        this.add(OWBlocks.JADE_ORE.get(), block -> createMultipleOreDrops(OWBlocks.JADE_ORE.get(), OWItems.JADE.get(), 1, 1));
        this.add(OWBlocks.DEEPSLATE_JADE_ORE.get(), block -> createMultipleOreDrops(OWBlocks.DEEPSLATE_JADE_ORE.get(), OWItems.JADE.get(), 1, 1));

        this.add(OWBlocks.RUBY_ORE.get(), block -> createMultipleOreDrops(OWBlocks.RUBY_ORE.get(), OWItems.RUBY.get(), 1, 1));
        this.add(OWBlocks.DEEPSLATE_RUBY_ORE.get(), block -> createMultipleOreDrops(OWBlocks.DEEPSLATE_RUBY_ORE.get(), OWItems.RUBY.get(), 1, 1));

        this.add(OWBlocks.TOPAZ_ORE.get(), block -> createMultipleOreDrops(OWBlocks.TOPAZ_ORE.get(), OWItems.TOPAZ.get(), 1, 1));
        this.add(OWBlocks.DEEPSLATE_TOPAZ_ORE.get(), block -> createMultipleOreDrops(OWBlocks.DEEPSLATE_TOPAZ_ORE.get(), OWItems.TOPAZ.get(), 1, 1));

        dropSelf(OWBlocks.STEEL_BLOCK.get());
        dropSelf(OWBlocks.FIRN.get());
        dropWhenSilkTouch(OWBlocks.ICICLE.get());
        this.add(OWBlocks.GLOWING_FROST.get(), block -> createMultifaceBlockDrops(block, HAS_SHEARS));
        dropSelf(OWBlocks.DEPLETED_OIL_DEPOSIT.get());
        dropSelf(OWBlocks.MIDNIGHT_ROCK.get());
        dropSelf(OWBlocks.SCORCHED_ROCK.get());
        dropSelf(OWBlocks.INCANDESCENT_ROCK.get());
        dropSelf(OWBlocks.ABYSSAL_MOSS.get());
        dropSelf(OWBlocks.ABYSSAL_MOSS_VEIL.get());
        dropSelf(OWBlocks.ABYSSAL_TENDON.get());
        dropSelf(OWBlocks.BLACK_SMOKER.get());
        dropSelf(OWBlocks.BLAZING_CORAL.get());
        dropSelf(OWBlocks.SULFUR_SPONGE.get());
        this.add(OWBlocks.GIANT_TUBE_WORMS.get(), block -> createSinglePropConditionTable(block, net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
        dropSelf(OWBlocks.VIOLET_MIDNIGHT_MUSHROOM_BLOCK.get());
        dropSelf(OWBlocks.PINK_MIDNIGHT_MUSHROOM_BLOCK.get());
        dropSelf(OWBlocks.MIDNIGHT_MUSHROOM_GILLS.get());
        dropSelf(OWBlocks.MIDNIGHT_MUSHROOM_STEM.get());
        dropSelf(OWBlocks.MIDNIGHT_ALGAE.get());
        dropSelf(OWBlocks.MIDNIGHT_ANEMONE.get());
        dropSelf(OWBlocks.MIDNIGHT_FLOWER.get());
        this.add(OWBlocks.TALL_MIDNIGHT_ALGAE.get(), block -> createSinglePropConditionTable(block, net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
        this.add(OWBlocks.OIL_DEPOSIT.get(), block -> LootTable.lootTable().withPool(net.minecraft.world.level.storage.loot.LootPool.lootPool().add(LootItem.lootTableItem(OWItems.CRUDE_OIL.get())
                .apply(ApplyBonusCount.addUniformBonusCount(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))))));
        dropSelf(OWBlocks.SADDLER.get());
        dropSelf(OWBlocks.SUBMARINE_SHIPYARD.get());
        dropSelf(OWBlocks.SUBMARINE_UPGRADE_TABLE.get());
        dropSelf(OWBlocks.CORRODED_STEEL_PLATING.get());
        dropSelf(OWBlocks.CORRODED_STEEL_FLOOR.get());
        dropSelf(OWBlocks.CORRODED_STEEL_FLOOR_STAIRS.get());
        dropSelf(OWBlocks.CORRODED_STEEL_BEAM.get());
        dropSelf(OWBlocks.CORRODED_STEEL_GRATE.get());
        dropSelf(OWBlocks.CORRODED_STEEL_LAMP.get());
        dropSelf(OWBlocks.PATINATED_STEEL_PLATING.get());
        dropSelf(OWBlocks.PATINATED_STEEL_FLOOR.get());
        dropSelf(OWBlocks.PATINATED_STEEL_FLOOR_STAIRS.get());
        dropSelf(OWBlocks.PATINATED_STEEL_BEAM.get());
        dropSelf(OWBlocks.PATINATED_STEEL_GRATE.get());
        dropSelf(OWBlocks.PATINATED_STEEL_LAMP.get());
        dropSelf(OWBlocks.SEATITAN_WRECK_ARM.get());
        dropSelf(OWBlocks.SEATITAN_WRECK_LEG.get());
        dropSelf(OWBlocks.SEATITAN_WRECK_TORSO.get());
        dropSelf(OWBlocks.SEATITAN_WRECK_HUSK.get());
        dropOther(OWBlocks.SEABUG_WRECK_COCKPIT.get(), net.tiew.operationWild.item.OWItems.SEABUG_COCKPIT.get());
        dropOther(OWBlocks.SEABUG_WRECK_HULL.get(), net.tiew.operationWild.item.OWItems.SEABUG_HULL.get());
        dropOther(OWBlocks.SEABUG_WRECK_PORTHOLE.get(), net.tiew.operationWild.item.OWItems.SEABUG_PORTHOLE.get());
        dropSelf(OWBlocks.DNA_ANALYSER.get());


        dropSelf(OWBlocks.REDWOOD_LOG.get());
        dropSelf(OWBlocks.REDWOOD_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_REDWOOD_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_REDWOOD_LOG.get());
        dropSelf(OWBlocks.REDWOOD_PLANKS.get());
        dropSelf(OWBlocks.REDWOOD_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_REDWOOD_SAPLING.get());
        dropOther(OWBlocks.REDWOOD_SIGN.get(), OWItems.REDWOOD_SIGN.get());
        dropOther(OWBlocks.REDWOOD_WALL_SIGN.get(), OWItems.REDWOOD_SIGN.get());
        dropOther(OWBlocks.REDWOOD_HANGING_SIGN.get(), OWItems.REDWOOD_HANGING_SIGN.get());
        dropOther(OWBlocks.REDWOOD_WALL_HANGING_SIGN.get(), OWItems.REDWOOD_HANGING_SIGN.get());
        dropSelf(OWBlocks.REDWOOD_STAIRS.get());
        dropSelf(OWBlocks.REDWOOD_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.REDWOOD_BUTTON.get());
        dropSelf(OWBlocks.REDWOOD_FENCE.get());
        dropSelf(OWBlocks.REDWOOD_FENCE_GATE.get());
        dropSelf(OWBlocks.REDWOOD_TRAPDOOR.get());
        this.add(OWBlocks.REDWOOD_SLAB.get(), block -> createSlabItemTable(OWBlocks.REDWOOD_SLAB.get()));
        this.add(OWBlocks.REDWOOD_DOOR.get(), block -> createDoorTable(OWBlocks.REDWOOD_DOOR.get()));
        this.add(OWBlocks.REDWOOD_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.REDWOOD_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));

        dropSelf(OWBlocks.EBONY_LOG.get());
        dropSelf(OWBlocks.EBONY_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_EBONY_LOG.get());
        dropSelf(OWBlocks.STRIPPED_EBONY_WOOD.get());
        dropSelf(OWBlocks.EBONY_PLANKS.get());
        dropSelf(OWBlocks.EBONY_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_EBONY_SAPLING.get());
        dropSelf(OWBlocks.EBONY_STAIRS.get());
        dropSelf(OWBlocks.EBONY_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.EBONY_BUTTON.get());
        dropSelf(OWBlocks.EBONY_FENCE.get());
        dropSelf(OWBlocks.EBONY_FENCE_GATE.get());
        dropSelf(OWBlocks.EBONY_TRAPDOOR.get());
        dropOther(OWBlocks.EBONY_SIGN.get(), OWItems.EBONY_SIGN.get());
        dropOther(OWBlocks.EBONY_WALL_SIGN.get(), OWItems.EBONY_SIGN.get());
        dropOther(OWBlocks.EBONY_HANGING_SIGN.get(), OWItems.EBONY_HANGING_SIGN.get());
        dropOther(OWBlocks.EBONY_WALL_HANGING_SIGN.get(), OWItems.EBONY_HANGING_SIGN.get());
        this.add(OWBlocks.EBONY_SLAB.get(), block -> createSlabItemTable(OWBlocks.EBONY_SLAB.get()));
        this.add(OWBlocks.EBONY_DOOR.get(), block -> createDoorTable(OWBlocks.EBONY_DOOR.get()));
        this.add(OWBlocks.EBONY_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.EBONY_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(OWBlocks.CYPRESS_LOG.get());
        dropSelf(OWBlocks.CYPRESS_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_CYPRESS_LOG.get());
        dropSelf(OWBlocks.STRIPPED_CYPRESS_WOOD.get());
        dropSelf(OWBlocks.CYPRESS_PLANKS.get());
        dropSelf(OWBlocks.CYPRESS_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_CYPRESS_SAPLING.get());
        dropSelf(OWBlocks.CYPRESS_STAIRS.get());
        dropSelf(OWBlocks.CYPRESS_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.CYPRESS_BUTTON.get());
        dropSelf(OWBlocks.CYPRESS_FENCE.get());
        dropSelf(OWBlocks.CYPRESS_FENCE_GATE.get());
        dropSelf(OWBlocks.CYPRESS_TRAPDOOR.get());
        dropOther(OWBlocks.CYPRESS_SIGN.get(), OWItems.CYPRESS_SIGN.get());
        dropOther(OWBlocks.CYPRESS_WALL_SIGN.get(), OWItems.CYPRESS_SIGN.get());
        dropOther(OWBlocks.CYPRESS_HANGING_SIGN.get(), OWItems.CYPRESS_HANGING_SIGN.get());
        dropOther(OWBlocks.CYPRESS_WALL_HANGING_SIGN.get(), OWItems.CYPRESS_HANGING_SIGN.get());
        this.add(OWBlocks.CYPRESS_SLAB.get(), block -> createSlabItemTable(OWBlocks.CYPRESS_SLAB.get()));
        this.add(OWBlocks.CYPRESS_DOOR.get(), block -> createDoorTable(OWBlocks.CYPRESS_DOOR.get()));
        this.add(OWBlocks.CYPRESS_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.CYPRESS_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(OWBlocks.BAOBAB_LOG.get());
        dropSelf(OWBlocks.BAOBAB_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_BAOBAB_LOG.get());
        dropSelf(OWBlocks.STRIPPED_BAOBAB_WOOD.get());
        dropSelf(OWBlocks.BAOBAB_PLANKS.get());
        dropSelf(OWBlocks.BAOBAB_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_BAOBAB_SAPLING.get());
        dropSelf(OWBlocks.BAOBAB_STAIRS.get());
        dropSelf(OWBlocks.BAOBAB_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.BAOBAB_BUTTON.get());
        dropSelf(OWBlocks.BAOBAB_FENCE.get());
        dropSelf(OWBlocks.BAOBAB_FENCE_GATE.get());
        dropSelf(OWBlocks.BAOBAB_TRAPDOOR.get());
        dropOther(OWBlocks.BAOBAB_SIGN.get(), OWItems.BAOBAB_SIGN.get());
        dropOther(OWBlocks.BAOBAB_WALL_SIGN.get(), OWItems.BAOBAB_SIGN.get());
        dropOther(OWBlocks.BAOBAB_HANGING_SIGN.get(), OWItems.BAOBAB_HANGING_SIGN.get());
        dropOther(OWBlocks.BAOBAB_WALL_HANGING_SIGN.get(), OWItems.BAOBAB_HANGING_SIGN.get());
        this.add(OWBlocks.BAOBAB_SLAB.get(), block -> createSlabItemTable(OWBlocks.BAOBAB_SLAB.get()));
        this.add(OWBlocks.BAOBAB_DOOR.get(), block -> createDoorTable(OWBlocks.BAOBAB_DOOR.get()));
        this.add(OWBlocks.BAOBAB_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.BAOBAB_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(OWBlocks.PINE_LOG.get());
        dropSelf(OWBlocks.PINE_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_PINE_LOG.get());
        dropSelf(OWBlocks.STRIPPED_PINE_WOOD.get());
        dropSelf(OWBlocks.PINE_PLANKS.get());
        dropSelf(OWBlocks.PINE_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_PINE_SAPLING.get());
        dropSelf(OWBlocks.PINE_STAIRS.get());
        dropSelf(OWBlocks.PINE_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.PINE_BUTTON.get());
        dropSelf(OWBlocks.PINE_FENCE.get());
        dropSelf(OWBlocks.PINE_FENCE_GATE.get());
        dropSelf(OWBlocks.PINE_TRAPDOOR.get());
        dropOther(OWBlocks.PINE_SIGN.get(), OWItems.PINE_SIGN.get());
        dropOther(OWBlocks.PINE_WALL_SIGN.get(), OWItems.PINE_SIGN.get());
        dropOther(OWBlocks.PINE_HANGING_SIGN.get(), OWItems.PINE_HANGING_SIGN.get());
        dropOther(OWBlocks.PINE_WALL_HANGING_SIGN.get(), OWItems.PINE_HANGING_SIGN.get());
        this.add(OWBlocks.PINE_SLAB.get(), block -> createSlabItemTable(OWBlocks.PINE_SLAB.get()));
        this.add(OWBlocks.PINE_DOOR.get(), block -> createDoorTable(OWBlocks.PINE_DOOR.get()));
        this.add(OWBlocks.PINE_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.PINE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(OWBlocks.LARCH_LOG.get());
        dropSelf(OWBlocks.LARCH_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_LARCH_LOG.get());
        dropSelf(OWBlocks.STRIPPED_LARCH_WOOD.get());
        dropSelf(OWBlocks.LARCH_PLANKS.get());
        dropSelf(OWBlocks.LARCH_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_LARCH_SAPLING.get());
        dropSelf(OWBlocks.LARCH_STAIRS.get());
        dropSelf(OWBlocks.LARCH_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.LARCH_BUTTON.get());
        dropSelf(OWBlocks.LARCH_FENCE.get());
        dropSelf(OWBlocks.LARCH_FENCE_GATE.get());
        dropSelf(OWBlocks.LARCH_TRAPDOOR.get());
        dropOther(OWBlocks.LARCH_SIGN.get(), OWItems.LARCH_SIGN.get());
        dropOther(OWBlocks.LARCH_WALL_SIGN.get(), OWItems.LARCH_SIGN.get());
        dropOther(OWBlocks.LARCH_HANGING_SIGN.get(), OWItems.LARCH_HANGING_SIGN.get());
        dropOther(OWBlocks.LARCH_WALL_HANGING_SIGN.get(), OWItems.LARCH_HANGING_SIGN.get());
        this.add(OWBlocks.LARCH_SLAB.get(), block -> createSlabItemTable(OWBlocks.LARCH_SLAB.get()));
        this.add(OWBlocks.LARCH_DOOR.get(), block -> createDoorTable(OWBlocks.LARCH_DOOR.get()));
        this.add(OWBlocks.LARCH_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.LARCH_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(OWBlocks.PALM_LOG.get());
        dropSelf(OWBlocks.PALM_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_PALM_LOG.get());
        dropSelf(OWBlocks.STRIPPED_PALM_WOOD.get());
        dropSelf(OWBlocks.PALM_PLANKS.get());
        dropSelf(OWBlocks.PALM_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_PALM_SAPLING.get());
        dropSelf(OWBlocks.PALM_STAIRS.get());
        dropSelf(OWBlocks.PALM_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.PALM_BUTTON.get());
        dropSelf(OWBlocks.PALM_FENCE.get());
        dropSelf(OWBlocks.PALM_FENCE_GATE.get());
        dropSelf(OWBlocks.PALM_TRAPDOOR.get());
        dropOther(OWBlocks.PALM_SIGN.get(), OWItems.PALM_SIGN.get());
        dropOther(OWBlocks.PALM_WALL_SIGN.get(), OWItems.PALM_SIGN.get());
        dropOther(OWBlocks.PALM_HANGING_SIGN.get(), OWItems.PALM_HANGING_SIGN.get());
        dropOther(OWBlocks.PALM_WALL_HANGING_SIGN.get(), OWItems.PALM_HANGING_SIGN.get());
        this.add(OWBlocks.PALM_SLAB.get(), block -> createSlabItemTable(OWBlocks.PALM_SLAB.get()));
        this.add(OWBlocks.PALM_DOOR.get(), block -> createDoorTable(OWBlocks.PALM_DOOR.get()));
        this.add(OWBlocks.PALM_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.PALM_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        this.add(OWBlocks.DATE_CLUSTER.get(), block -> this.applyExplosionDecay(block, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(OWItems.DATES.get())))
                .withPool(LootPool.lootPool().when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(OWBlocks.DATE_CLUSTER.get())
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DateClusterBlock.AGE, DateClusterBlock.MAX_AGE)))
                        .add(LootItem.lootTableItem(OWItems.DATES.get()))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))));
        this.add(OWBlocks.DRAGON_FRUIT.get(), block -> LootTable.lootTable()
                .withPool(dragonFruitPool(block, OWItems.DRAGON_FRUIT.get(), false))
                .withPool(dragonFruitPool(block, OWItems.OPEN_DRAGON_FRUIT.get(), true)));
        dropSelf(OWBlocks.WILLOW_LOG.get());
        dropSelf(OWBlocks.WILLOW_WOOD.get());
        dropSelf(OWBlocks.STRIPPED_WILLOW_LOG.get());
        dropSelf(OWBlocks.STRIPPED_WILLOW_WOOD.get());
        dropSelf(OWBlocks.WILLOW_PLANKS.get());
        dropSelf(OWBlocks.WILLOW_SAPLING.get());
        dropPottedContents(OWBlocks.POTTED_WILLOW_SAPLING.get());
        dropSelf(OWBlocks.WILLOW_STAIRS.get());
        dropSelf(OWBlocks.WILLOW_PRESSURE_PLATE.get());
        dropSelf(OWBlocks.WILLOW_BUTTON.get());
        dropSelf(OWBlocks.WILLOW_FENCE.get());
        dropSelf(OWBlocks.WILLOW_FENCE_GATE.get());
        dropSelf(OWBlocks.WILLOW_TRAPDOOR.get());
        dropOther(OWBlocks.WILLOW_SIGN.get(), OWItems.WILLOW_SIGN.get());
        dropOther(OWBlocks.WILLOW_WALL_SIGN.get(), OWItems.WILLOW_SIGN.get());
        dropOther(OWBlocks.WILLOW_HANGING_SIGN.get(), OWItems.WILLOW_HANGING_SIGN.get());
        dropOther(OWBlocks.WILLOW_WALL_HANGING_SIGN.get(), OWItems.WILLOW_HANGING_SIGN.get());
        this.add(OWBlocks.WILLOW_SLAB.get(), block -> createSlabItemTable(OWBlocks.WILLOW_SLAB.get()));
        this.add(OWBlocks.WILLOW_DOOR.get(), block -> createDoorTable(OWBlocks.WILLOW_DOOR.get()));
        this.add(OWBlocks.WILLOW_LEAVES.get(), block -> createLeavesDrops(block, OWBlocks.WILLOW_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));


        this.add(OWBlocks.SCARIFIED_OAK_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_OAK_LOG.get(), Item.byBlock(Blocks.OAK_LOG), 1, 1));
        this.add(OWBlocks.SCARIFIED_DARK_OAK_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_DARK_OAK_LOG.get(), Item.byBlock(Blocks.DARK_OAK_LOG), 1, 1));
        this.add(OWBlocks.SCARIFIED_SPRUCE_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_SPRUCE_LOG.get(), Item.byBlock(Blocks.SPRUCE_LOG), 1, 1));
        this.add(OWBlocks.SCARIFIED_MANGROVE_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_MANGROVE_LOG.get(), Item.byBlock(Blocks.MANGROVE_LOG), 1, 1));
        this.add(OWBlocks.SCARIFIED_CHERRY_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_CHERRY_LOG.get(), Item.byBlock(Blocks.CHERRY_LOG), 1, 1));
        this.add(OWBlocks.SCARIFIED_BIRCH_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_BIRCH_LOG.get(), Item.byBlock(Blocks.BIRCH_LOG), 1, 1));
        this.add(OWBlocks.SCARIFIED_ACACIA_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_ACACIA_LOG.get(), Item.byBlock(Blocks.ACACIA_LOG), 1, 1));
        this.add(OWBlocks.SCARIFIED_JUNGLE_LOG.get(), block -> createMultipleOreDrops(OWBlocks.SCARIFIED_JUNGLE_LOG.get(), Item.byBlock(Blocks.JUNGLE_LOG), 1, 1));


        this.add(OWBlocks.MARKED_MUD.get(), block -> createMultipleOreDrops(OWBlocks.MARKED_MUD.get(), Item.byBlock(Blocks.MUD), 1, 1));


        dropSelf(OWBlocks.PEACOCK_EGG.get());

        dropSelf(OWBlocks.TEDDY_BEAR.get());
        dropSelf(OWBlocks.IVORY_BLOCK.get());
        dropSelf(OWBlocks.SMOOTH_IVORY.get());
        dropSelf(OWBlocks.SMOOTH_IVORY_STAIRS.get());
        dropSelf(OWBlocks.IVORY_BRICKS.get());
        dropSelf(OWBlocks.IVORY_BRICK_STAIRS.get());
        dropSelf(OWBlocks.IVORY_PILLAR.get());
        dropSelf(OWBlocks.CHISELED_IVORY_BLOCK.get());
        dropSelf(OWBlocks.IVORY_FRIEZE.get());
        this.add(OWBlocks.SMOOTH_IVORY_SLAB.get(), this::createSlabItemTable);
        this.add(OWBlocks.IVORY_BRICK_SLAB.get(), this::createSlabItemTable);
        dropSelf(OWBlocks.TEMPLE_BRICKS.get());
        dropSelf(OWBlocks.TEMPLE_BRICK_STAIRS.get());
        dropSelf(OWBlocks.TEMPLE_BRICK_WALL.get());
        dropSelf(OWBlocks.MOSSY_TEMPLE_BRICKS.get());
        dropSelf(OWBlocks.MOSSY_TEMPLE_BRICK_STAIRS.get());
        dropSelf(OWBlocks.MOSSY_TEMPLE_BRICK_WALL.get());
        dropSelf(OWBlocks.CRACKED_TEMPLE_BRICKS.get());
        dropSelf(OWBlocks.CHISELED_TEMPLE_BRICKS.get());
        dropSelf(OWBlocks.TEMPLE_BLOCK.get());
        this.add(OWBlocks.TEMPLE_BRICK_SLAB.get(), this::createSlabItemTable);
        this.add(OWBlocks.MOSSY_TEMPLE_BRICK_SLAB.get(), this::createSlabItemTable);
        this.add(OWBlocks.MEAT_BLOCK.get(), this::intactMeat);
        this.add(OWBlocks.COOKED_MEAT_BLOCK.get(), this::intactMeat);

        dropSelf(OWBlocks.BEAR_TRAP.get());
        this.add(OWBlocks.TIGER_RUG.get(), block -> createSinglePropConditionTable(block, net.tiew.operationWild.block.custom.HideRugBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        this.add(OWBlocks.LION_RUG.get(), block -> createSinglePropConditionTable(block, net.tiew.operationWild.block.custom.HideRugBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        OWBlocks.TERRARIUMS.forEach(terrarium -> dropSelf(terrarium.get()));

        this.add(OWBlocks.ANIMAL_CARCASS.get(), block -> createMultipleOreDrops(OWBlocks.ANIMAL_CARCASS.get(), Items.BONE, 1, 3));


        dropSelf(OWBlocks.LAVENDER.get());
        this.add(OWBlocks.REED.get(), block -> createSinglePropConditionTable(block, net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
        dropSelf(OWBlocks.CAMELLIA.get());
        dropSelf(OWBlocks.ABYSSAL_KELP.get());
        this.add(OWBlocks.GLOWING_KELP.get(), block -> net.minecraft.world.level.storage.loot.LootTable.lootTable().withPool(net.minecraft.world.level.storage.loot.LootPool.lootPool()
                .add(net.minecraft.world.level.storage.loot.entries.AlternativesEntry.alternatives(
                        net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(block).when(HAS_SHEARS.or(hasSilkTouch())),
                        net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(net.tiew.operationWild.item.OWItems.BIOLUMINESCENT_BULB.get())
                                .when(net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(net.tiew.operationWild.block.custom.GlowingKelpBlock.BULBS, true))),
                        net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(OWBlocks.GLOWING_KELP.get())))));
        dropSelf(OWBlocks.ABYSSAL_ALGAE.get());
        dropSelf(OWBlocks.ABYSSAL_FERN.get());
        dropSelf(OWBlocks.ABYSSAL_FLOWER.get());
        dropSelf(OWBlocks.ABYSSAL_MUSHROOM.get());
        this.add(OWBlocks.RED_ALGAE.get(), block -> createShearsOnlyDrop(block));
        this.add(OWBlocks.PURPLE_ALGAE.get(), block -> createShearsOnlyDrop(block));
        this.add(OWBlocks.TALL_ABYSSAL_ALGAE.get(), block -> createSinglePropConditionTable(block, net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
        this.add(OWBlocks.TALL_ABYSSAL_FERN.get(), block -> createSinglePropConditionTable(block, net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
        this.add(OWBlocks.TALL_RED_ALGAE.get(), createDoublePlantShearsDrop(OWBlocks.RED_ALGAE.get()));
        this.add(OWBlocks.TALL_PURPLE_ALGAE.get(), createDoublePlantShearsDrop(OWBlocks.PURPLE_ALGAE.get()));
        this.add(OWBlocks.POTTED_LAVENDER.get(), createPotFlowerItemTable(OWBlocks.LAVENDER.get()));
        this.add(OWBlocks.POTTED_CAMELLIA.get(), createPotFlowerItemTable(OWBlocks.CAMELLIA.get()));
        OWBlocks.POTTED_SEA_PLANTS.values().forEach(pot -> dropPottedContents(pot.get()));

        this.add(OWBlocks.SAVAGE_BERRY_BUSH.get(), block -> berryBush(block, OWItems.SAVAGE_BERRIES.get()));
        this.add(OWBlocks.ALPINE_BERRY_BUSH.get(), block -> berryBush(block, OWItems.ALPINE_BERRIES.get()));



    }

    protected LootTable.Builder createMultipleOreDrops(Block pBlock, Item item, float minDrops, float maxDrops) {
        HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(
                pBlock, this.applyExplosionDecay(
                        pBlock, LootItem.lootTableItem(item)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(minDrops, maxDrops)))
                                .apply(ApplyBonusCount.addOreBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))
                )
        );
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return OWBlocks.BLOCKS.getEntries().stream().map(DeferredHolder::get).collect(Collectors.toList());
    }
}
