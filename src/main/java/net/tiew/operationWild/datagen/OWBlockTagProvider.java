package net.tiew.operationWild.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.core.OWTags;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class OWBlockTagProvider extends BlockTagsProvider {

    public OWBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, OperationWild.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(OWTags.Blocks.RED_PANDA_SWEETS)
                .add(Blocks.CAKE)
                .add(Blocks.HONEY_BLOCK);

        tag(OWTags.Blocks.MOLE_DIGGABLE)
                .addTag(BlockTags.DIRT)
                .addTag(BlockTags.SAND)
                .add(Blocks.GRAVEL)
                .add(Blocks.SUSPICIOUS_GRAVEL)
                .add(Blocks.CLAY)
                .add(Blocks.FARMLAND)
                .add(Blocks.DIRT_PATH)
                .add(Blocks.SNOW_BLOCK)
                .add(Blocks.POWDER_SNOW)
                .add(Blocks.SOUL_SAND)
                .add(Blocks.SOUL_SOIL);

        tag(BlockTags.LOGS_THAT_BURN)
                .add(OWBlocks.REDWOOD_LOG.get())
                .add(OWBlocks.REDWOOD_WOOD.get())
                .add(OWBlocks.STRIPPED_REDWOOD_LOG.get())
                .add(OWBlocks.STRIPPED_REDWOOD_WOOD.get());


        tag(BlockTags.FENCES)
                .add(OWBlocks.REDWOOD_FENCE.get());
        tag(BlockTags.FENCE_GATES)
                .add(OWBlocks.REDWOOD_FENCE_GATE.get());
        tag(BlockTags.LEAVES)
                .add(OWBlocks.REDWOOD_LEAVES.get());
        tag(BlockTags.PLANKS)
                .add(OWBlocks.REDWOOD_PLANKS.get());


        tag(OWTags.Blocks.EBONY_LOGS)
                .add(OWBlocks.EBONY_LOG.get())
                .add(OWBlocks.EBONY_WOOD.get())
                .add(OWBlocks.STRIPPED_EBONY_LOG.get())
                .add(OWBlocks.STRIPPED_EBONY_WOOD.get());
        tag(BlockTags.LOGS_THAT_BURN).addTag(OWTags.Blocks.EBONY_LOGS);
        tag(BlockTags.PLANKS).add(OWBlocks.EBONY_PLANKS.get());
        tag(BlockTags.WOODEN_STAIRS).add(OWBlocks.EBONY_STAIRS.get());
        tag(BlockTags.WOODEN_SLABS).add(OWBlocks.EBONY_SLAB.get());
        tag(BlockTags.WOODEN_FENCES).add(OWBlocks.EBONY_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(OWBlocks.EBONY_FENCE_GATE.get());
        tag(BlockTags.WOODEN_DOORS).add(OWBlocks.EBONY_DOOR.get());
        tag(BlockTags.WOODEN_TRAPDOORS).add(OWBlocks.EBONY_TRAPDOOR.get());
        tag(BlockTags.WOODEN_BUTTONS).add(OWBlocks.EBONY_BUTTON.get());
        tag(BlockTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.EBONY_PRESSURE_PLATE.get());
        tag(BlockTags.LEAVES).add(OWBlocks.EBONY_LEAVES.get());
        tag(BlockTags.SAPLINGS).add(OWBlocks.EBONY_SAPLING.get());
        tag(BlockTags.FLOWER_POTS).add(OWBlocks.POTTED_EBONY_SAPLING.get());
        tag(BlockTags.STANDING_SIGNS).add(OWBlocks.EBONY_SIGN.get());
        tag(BlockTags.WALL_SIGNS).add(OWBlocks.EBONY_WALL_SIGN.get());
        tag(BlockTags.CEILING_HANGING_SIGNS).add(OWBlocks.EBONY_HANGING_SIGN.get());
        tag(BlockTags.WALL_HANGING_SIGNS).add(OWBlocks.EBONY_WALL_HANGING_SIGN.get());
        tag(OWTags.Blocks.CYPRESS_LOGS)
                .add(OWBlocks.CYPRESS_LOG.get())
                .add(OWBlocks.CYPRESS_WOOD.get())
                .add(OWBlocks.STRIPPED_CYPRESS_LOG.get())
                .add(OWBlocks.STRIPPED_CYPRESS_WOOD.get());
        tag(BlockTags.LOGS_THAT_BURN).addTag(OWTags.Blocks.CYPRESS_LOGS);
        tag(BlockTags.PLANKS).add(OWBlocks.CYPRESS_PLANKS.get());
        tag(BlockTags.WOODEN_STAIRS).add(OWBlocks.CYPRESS_STAIRS.get());
        tag(BlockTags.WOODEN_SLABS).add(OWBlocks.CYPRESS_SLAB.get());
        tag(BlockTags.WOODEN_FENCES).add(OWBlocks.CYPRESS_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(OWBlocks.CYPRESS_FENCE_GATE.get());
        tag(BlockTags.WOODEN_DOORS).add(OWBlocks.CYPRESS_DOOR.get());
        tag(BlockTags.WOODEN_TRAPDOORS).add(OWBlocks.CYPRESS_TRAPDOOR.get());
        tag(BlockTags.WOODEN_BUTTONS).add(OWBlocks.CYPRESS_BUTTON.get());
        tag(BlockTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.CYPRESS_PRESSURE_PLATE.get());
        tag(BlockTags.LEAVES).add(OWBlocks.CYPRESS_LEAVES.get());
        tag(BlockTags.SAPLINGS).add(OWBlocks.CYPRESS_SAPLING.get());
        tag(BlockTags.FLOWER_POTS).add(OWBlocks.POTTED_CYPRESS_SAPLING.get());
        tag(BlockTags.STANDING_SIGNS).add(OWBlocks.CYPRESS_SIGN.get());
        tag(BlockTags.WALL_SIGNS).add(OWBlocks.CYPRESS_WALL_SIGN.get());
        tag(BlockTags.CEILING_HANGING_SIGNS).add(OWBlocks.CYPRESS_HANGING_SIGN.get());
        tag(BlockTags.WALL_HANGING_SIGNS).add(OWBlocks.CYPRESS_WALL_HANGING_SIGN.get());
        tag(OWTags.Blocks.BAOBAB_LOGS)
                .add(OWBlocks.BAOBAB_LOG.get())
                .add(OWBlocks.BAOBAB_WOOD.get())
                .add(OWBlocks.STRIPPED_BAOBAB_LOG.get())
                .add(OWBlocks.STRIPPED_BAOBAB_WOOD.get());
        tag(BlockTags.LOGS_THAT_BURN).addTag(OWTags.Blocks.BAOBAB_LOGS);
        tag(BlockTags.PLANKS).add(OWBlocks.BAOBAB_PLANKS.get());
        tag(BlockTags.WOODEN_STAIRS).add(OWBlocks.BAOBAB_STAIRS.get());
        tag(BlockTags.WOODEN_SLABS).add(OWBlocks.BAOBAB_SLAB.get());
        tag(BlockTags.WOODEN_FENCES).add(OWBlocks.BAOBAB_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(OWBlocks.BAOBAB_FENCE_GATE.get());
        tag(BlockTags.WOODEN_DOORS).add(OWBlocks.BAOBAB_DOOR.get());
        tag(BlockTags.WOODEN_TRAPDOORS).add(OWBlocks.BAOBAB_TRAPDOOR.get());
        tag(BlockTags.WOODEN_BUTTONS).add(OWBlocks.BAOBAB_BUTTON.get());
        tag(BlockTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.BAOBAB_PRESSURE_PLATE.get());
        tag(BlockTags.LEAVES).add(OWBlocks.BAOBAB_LEAVES.get());
        tag(BlockTags.SAPLINGS).add(OWBlocks.BAOBAB_SAPLING.get());
        tag(BlockTags.FLOWER_POTS).add(OWBlocks.POTTED_BAOBAB_SAPLING.get());
        tag(BlockTags.STANDING_SIGNS).add(OWBlocks.BAOBAB_SIGN.get());
        tag(BlockTags.WALL_SIGNS).add(OWBlocks.BAOBAB_WALL_SIGN.get());
        tag(BlockTags.CEILING_HANGING_SIGNS).add(OWBlocks.BAOBAB_HANGING_SIGN.get());
        tag(BlockTags.WALL_HANGING_SIGNS).add(OWBlocks.BAOBAB_WALL_HANGING_SIGN.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .addTag(OWTags.Blocks.EBONY_LOGS)
                .add(OWBlocks.EBONY_PLANKS.get())
                .add(OWBlocks.EBONY_STAIRS.get())
                .add(OWBlocks.EBONY_SLAB.get())
                .add(OWBlocks.EBONY_FENCE.get())
                .add(OWBlocks.EBONY_FENCE_GATE.get())
                .add(OWBlocks.EBONY_DOOR.get())
                .add(OWBlocks.EBONY_TRAPDOOR.get())
                .add(OWBlocks.EBONY_BUTTON.get())
                .add(OWBlocks.EBONY_PRESSURE_PLATE.get())
                .add(OWBlocks.EBONY_SIGN.get())
                .add(OWBlocks.EBONY_WALL_SIGN.get())
                .add(OWBlocks.EBONY_HANGING_SIGN.get())
                .add(OWBlocks.EBONY_WALL_HANGING_SIGN.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(OWBlocks.EBONY_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .addTag(OWTags.Blocks.CYPRESS_LOGS)
                .add(OWBlocks.CYPRESS_PLANKS.get())
                .add(OWBlocks.CYPRESS_STAIRS.get())
                .add(OWBlocks.CYPRESS_SLAB.get())
                .add(OWBlocks.CYPRESS_FENCE.get())
                .add(OWBlocks.CYPRESS_FENCE_GATE.get())
                .add(OWBlocks.CYPRESS_DOOR.get())
                .add(OWBlocks.CYPRESS_TRAPDOOR.get())
                .add(OWBlocks.CYPRESS_BUTTON.get())
                .add(OWBlocks.CYPRESS_PRESSURE_PLATE.get())
                .add(OWBlocks.CYPRESS_SIGN.get())
                .add(OWBlocks.CYPRESS_WALL_SIGN.get())
                .add(OWBlocks.CYPRESS_HANGING_SIGN.get())
                .add(OWBlocks.CYPRESS_WALL_HANGING_SIGN.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(OWBlocks.CYPRESS_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .addTag(OWTags.Blocks.BAOBAB_LOGS)
                .add(OWBlocks.BAOBAB_PLANKS.get())
                .add(OWBlocks.BAOBAB_STAIRS.get())
                .add(OWBlocks.BAOBAB_SLAB.get())
                .add(OWBlocks.BAOBAB_FENCE.get())
                .add(OWBlocks.BAOBAB_FENCE_GATE.get())
                .add(OWBlocks.BAOBAB_DOOR.get())
                .add(OWBlocks.BAOBAB_TRAPDOOR.get())
                .add(OWBlocks.BAOBAB_BUTTON.get())
                .add(OWBlocks.BAOBAB_PRESSURE_PLATE.get())
                .add(OWBlocks.BAOBAB_SIGN.get())
                .add(OWBlocks.BAOBAB_WALL_SIGN.get())
                .add(OWBlocks.BAOBAB_HANGING_SIGN.get())
                .add(OWBlocks.BAOBAB_WALL_HANGING_SIGN.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(OWBlocks.BAOBAB_LEAVES.get());


        tag(BlockTags.FLOWERS)
                .add(OWBlocks.LAVENDER.get())
                .add(OWBlocks.CAMELLIA.get());
        tag(BlockTags.FLOWER_POTS)
                .add(OWBlocks.POTTED_LAVENDER.get())
                .add(OWBlocks.POTTED_CAMELLIA.get());


        tag(BlockTags.ANIMALS_SPAWNABLE_ON)
                .add(Blocks.WATER);



        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(OWBlocks.RUBY_ORE.get())
                .add(OWBlocks.DEEPSLATE_RUBY_ORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(OWBlocks.DEEPSLATE_JADE_ORE.get());
        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(OWBlocks.JADE_ORE.get())
                .add(OWBlocks.BEAR_TRAP.get());



        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(OWBlocks.REDWOOD_LOG.get())
                .add(OWBlocks.SCARIFIED_ACACIA_LOG.get())
                .add(OWBlocks.SCARIFIED_BIRCH_LOG.get())
                .add(OWBlocks.SCARIFIED_CHERRY_LOG.get())
                .add(OWBlocks.SCARIFIED_JUNGLE_LOG.get())
                .add(OWBlocks.SCARIFIED_OAK_LOG.get())
                .add(OWBlocks.SCARIFIED_DARK_OAK_LOG.get())
                .add(OWBlocks.SCARIFIED_MANGROVE_LOG.get())
                .add(OWBlocks.SCARIFIED_SPRUCE_LOG.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(OWBlocks.JADE_ORE.get())
                .add(OWBlocks.DEEPSLATE_JADE_ORE.get())
                .add(OWBlocks.RUBY_ORE.get())
                .add(OWBlocks.DEEPSLATE_RUBY_ORE.get())
                .add(OWBlocks.ANIMAL_CARCASS.get())
                .add(OWBlocks.BEAR_TRAP.get());


        tag(OWTags.Blocks.BEAST_PROOF)
                .add(Blocks.REINFORCED_DEEPSLATE);
        tag(OWTags.Blocks.BEAST_TOUGHNESS_SOFT)
                .addTag(BlockTags.LEAVES)
                .addTag(BlockTags.WOOL)
                .addTag(BlockTags.ICE)
                .addTag(Tags.Blocks.GLASS_BLOCKS)
                .addTag(Tags.Blocks.GLASS_PANES)
                .add(Blocks.HAY_BLOCK)
                .add(Blocks.SNOW_BLOCK)
                .add(Blocks.SPONGE)
                .add(Blocks.WET_SPONGE)
                .add(Blocks.MOSS_BLOCK);
        tag(OWTags.Blocks.BEAST_TOUGHNESS_WOOD)
                .addTag(BlockTags.PLANKS)
                .addTag(BlockTags.LOGS)
                .addTag(BlockTags.BAMBOO_BLOCKS)
                .addTag(BlockTags.WOODEN_DOORS)
                .addTag(BlockTags.WOODEN_TRAPDOORS)
                .addTag(BlockTags.WOODEN_FENCES)
                .addTag(BlockTags.FENCE_GATES)
                .addTag(BlockTags.WOODEN_SLABS)
                .addTag(BlockTags.WOODEN_STAIRS)
                .add(Blocks.CHEST)
                .add(Blocks.TRAPPED_CHEST)
                .add(Blocks.BARREL)
                .add(Blocks.CRAFTING_TABLE)
                .add(Blocks.BOOKSHELF);
        tag(OWTags.Blocks.BEAST_TOUGHNESS_STONE)
                .addTag(BlockTags.BASE_STONE_OVERWORLD)
                .addTag(BlockTags.BASE_STONE_NETHER)
                .addTag(BlockTags.STONE_BRICKS)
                .addTag(BlockTags.TERRACOTTA)
                .addTag(BlockTags.WALLS)
                .addTag(Tags.Blocks.COBBLESTONES)
                .addTag(Tags.Blocks.SANDSTONE_BLOCKS)
                .add(Blocks.BRICKS)
                .add(Blocks.MUD_BRICKS)
                .add(Blocks.SMOOTH_STONE);
        tag(OWTags.Blocks.BEAST_TOUGHNESS_METAL)
                .addTag(Tags.Blocks.ORES)
                .addTag(Tags.Blocks.STORAGE_BLOCKS_IRON)
                .addTag(Tags.Blocks.STORAGE_BLOCKS_RAW_IRON)
                .addTag(Tags.Blocks.STORAGE_BLOCKS_GOLD)
                .addTag(Tags.Blocks.STORAGE_BLOCKS_COPPER)
                .addTag(BlockTags.ANVIL)
                .add(Blocks.IRON_BARS)
                .add(Blocks.IRON_DOOR)
                .add(Blocks.IRON_TRAPDOOR)
                .add(Blocks.CHAIN)
                .add(Blocks.HOPPER)
                .add(Blocks.CAULDRON)
                .add(Blocks.BELL);
        tag(OWTags.Blocks.BEAST_TOUGHNESS_OBSIDIAN)
                .addTag(Tags.Blocks.STORAGE_BLOCKS_NETHERITE)
                .add(Blocks.OBSIDIAN)
                .add(Blocks.CRYING_OBSIDIAN)
                .add(Blocks.ANCIENT_DEBRIS)
                .add(Blocks.RESPAWN_ANCHOR)
                .add(Blocks.ENDER_CHEST);
    }
}