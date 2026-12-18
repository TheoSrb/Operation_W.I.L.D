package net.tiew.operationWild.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.custom.*;
import net.tiew.operationWild.item.OWItems;

import java.util.function.Supplier;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.tiew.operationWild.worldgen.tree.OWTreeGrowers;

public class OWBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(OperationWild.MOD_ID);

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        OWItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

    private static Block flowerPot(Block p_278261_) {
        return new FlowerPotBlock(p_278261_, BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY));
    }

    private static Block log(MapColor p_285370_, MapColor p_285126_) {
        return new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor((p_152624_) -> p_152624_.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? p_285370_ : p_285126_).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava());
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static Block leaves(SoundType soundType) {
        return new LeavesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2F).randomTicks().sound(soundType).noOcclusion().isValidSpawn(Blocks::ocelotOrParrot).isSuffocating((state, getter, pos) -> false).isViewBlocking((state, getter, pos) -> false).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((state, getter, pos) -> false));
    }

    public static final DeferredBlock<Block> LAVENDER = registerBlock("lavender", () -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> CAMELLIA = registerBlock("camellia", () -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<Block> POTTED_LAVENDER = registerBlock("potted_lavender", () -> flowerPot(LAVENDER.get()));
    public static final DeferredBlock<Block> POTTED_CAMELLIA = registerBlock("potted_camellia", () -> flowerPot(CAMELLIA.get()));

    public static final DeferredBlock<Block> PEACOCK_EGG = registerBlock("peacock_egg", () -> new OWEgg(BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BANJO).strength(2.5F).noOcclusion()));


    public static final DeferredBlock<Block> TEDDY_BEAR = registerBlock("teddy_bear", () -> new TeddyBearBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(2f).noCollission()));

    public static final DeferredBlock<Block> ANIMAL_CARCASS = registerBlock("animal_carcass", () -> new AnimalCarcassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK).strength(0.75f).noOcclusion()));

    public static final DeferredBlock<Block> MARKED_MUD = registerBlock("marked_mud", () -> new MarkedMudBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD)));


    public static final DeferredBlock<Block> BEAR_TRAP = registerBlock("bear_trap", () -> new BearTrapBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(0.75f).noOcclusion()));


    public static final DeferredBlock<Block> JADE_ORE = registerBlock("jade_ore", () -> new DropExperienceBlock(ConstantInt.of(0), BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4.0F, 4.0F)));
    public static final DeferredBlock<Block> DEEPSLATE_JADE_ORE = registerBlock("deepslate_jade_ore", () -> new DropExperienceBlock(ConstantInt.of(0), BlockBehaviour.Properties.ofLegacyCopy(OWBlocks.JADE_ORE.get()).mapColor(MapColor.DEEPSLATE).strength(6F, 3.0F).sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> RUBY_ORE = registerBlock("ruby_ore", () -> new DropExperienceBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 5.0F)));
    public static final DeferredBlock<Block> DEEPSLATE_RUBY_ORE = registerBlock("deepslate_ruby_ore", () -> new DropExperienceBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.ofLegacyCopy(OWBlocks.RUBY_ORE.get()).mapColor(MapColor.DEEPSLATE).strength(7.5F, 3.0F).sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> SADDLER = registerBlock("saddler", () -> new SaddlerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));

    public static final DeferredBlock<Block> DNA_ANALYSER = registerBlock("dna_analyser", () -> new DNAAnalyserBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()));


    public static final DeferredBlock<Block> SAVAGE_BERRY_BUSH = registerBlock("savage_berry_bush", () -> new SavageBerryBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)));


    public static final DeferredBlock<Block> SCARIFIED_OAK_LOG = registerBlock("scarified_oak_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_DARK_OAK_LOG = registerBlock("scarified_dark_oak_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_SPRUCE_LOG = registerBlock("scarified_spruce_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_MANGROVE_LOG = registerBlock("scarified_mangrove_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_CHERRY_LOG = registerBlock("scarified_cherry_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_BIRCH_LOG = registerBlock("scarified_birch_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_ACACIA_LOG = registerBlock("scarified_acacia_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_JUNGLE_LOG = registerBlock("scarified_jungle_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));


    public static final DeferredBlock<Block> REDWOOD_LOG = registerBlock("redwood_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).strength(3f)));
    public static final DeferredBlock<Block> REDWOOD_WOOD = registerBlock("redwood_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).strength(3f)));

    public static final DeferredBlock<Block> STRIPPED_REDWOOD_LOG = registerBlock("stripped_redwood_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG).strength(3f)));
    public static final DeferredBlock<Block> STRIPPED_REDWOOD_WOOD = registerBlock("stripped_redwood_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD).strength(3f)));

    public static final DeferredBlock<Block> REDWOOD_PLANKS = registerBlock("redwood_planks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)) {
                @Override
                public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
                    return true;
                }

                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
                    return 20;
                }

                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
                    return 5;
                }
            });

    public static final DeferredBlock<Block> REDWOOD_LEAVES = registerBlock("redwood_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> REDWOOD_SAPLING = registerBlock("redwood_sapling", () -> new SaplingBlock(OWTreeGrowers.REDWOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    public static final DeferredBlock<StairBlock> REDWOOD_STAIRS = registerBlock("redwood_stairs", () -> new StairBlock(OWBlocks.REDWOOD_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().sound(SoundType.WOOD)));
    public static final DeferredBlock<SlabBlock> REDWOOD_SLAB = registerBlock("redwood_slab", () -> new SlabBlock(BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().sound(SoundType.WOOD)));
    public static final DeferredBlock<PressurePlateBlock> REDWOOD_PRESSURE_PLATE = registerBlock("redwood_pressure_plate", () -> new PressurePlateBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().sound(SoundType.WOOD)));
    public static final DeferredBlock<ButtonBlock> REDWOOD_BUTTON = registerBlock("redwood_button", () -> new ButtonBlock(BlockSetType.OAK, 5, BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().noCollission().sound(SoundType.WOOD)));
    public static final DeferredBlock<FenceBlock> REDWOOD_FENCE = registerBlock("redwood_fence", () -> new FenceBlock(BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().sound(SoundType.WOOD)));
    public static final DeferredBlock<FenceGateBlock> REDWOOD_FENCE_GATE = registerBlock("redwood_fence_gate", () -> new FenceGateBlock(WoodType.MANGROVE, BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().sound(SoundType.WOOD)));
    public static final DeferredBlock<DoorBlock> REDWOOD_DOOR = registerBlock("redwood_door", () -> new DoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().noOcclusion().sound(SoundType.WOOD)));
    public static final DeferredBlock<TrapDoorBlock> REDWOOD_TRAPDOOR = registerBlock("redwood_trapdoor", () -> new TrapDoorBlock(BlockSetType.MANGROVE, BlockBehaviour.Properties.of().strength(2f).requiresCorrectToolForDrops().noOcclusion().sound(SoundType.WOOD)));


    public static final DeferredBlock<Block> EBONY_LOG = registerBlock("ebony_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.TERRACOTTA_BROWN : MapColor.COLOR_GRAY)));
    public static final DeferredBlock<Block> EBONY_WOOD = registerBlock("ebony_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.COLOR_GRAY)));
    public static final DeferredBlock<Block> STRIPPED_EBONY_LOG = registerBlock("stripped_ebony_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> STRIPPED_EBONY_WOOD = registerBlock("stripped_ebony_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> EBONY_PLANKS = registerBlock("ebony_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> EBONY_LEAVES = registerBlock("ebony_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> EBONY_SAPLING = registerBlock("ebony_sapling", () -> new SaplingBlock(OWTreeGrowers.EBONY, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_EBONY_SAPLING = BLOCKS.register("potted_ebony_sapling", () -> flowerPot(EBONY_SAPLING.get()));
    public static final DeferredBlock<StairBlock> EBONY_STAIRS = registerBlock("ebony_stairs", () -> new StairBlock(EBONY_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<SlabBlock> EBONY_SLAB = registerBlock("ebony_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<FenceBlock> EBONY_FENCE = registerBlock("ebony_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<FenceGateBlock> EBONY_FENCE_GATE = registerBlock("ebony_fence_gate", () -> new FenceGateBlock(OWWoodTypes.EBONY, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<DoorBlock> EBONY_DOOR = registerBlock("ebony_door", () -> new DoorBlock(OWWoodTypes.EBONY_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<TrapDoorBlock> EBONY_TRAPDOOR = registerBlock("ebony_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.EBONY_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<ButtonBlock> EBONY_BUTTON = registerBlock("ebony_button", () -> new ButtonBlock(OWWoodTypes.EBONY_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> EBONY_PRESSURE_PLATE = registerBlock("ebony_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.EBONY_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<StandingSignBlock> EBONY_SIGN = BLOCKS.register("ebony_sign", () -> new StandingSignBlock(OWWoodTypes.EBONY, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<WallSignBlock> EBONY_WALL_SIGN = BLOCKS.register("ebony_wall_sign", () -> new WallSignBlock(OWWoodTypes.EBONY, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.TERRACOTTA_BROWN).dropsLike(EBONY_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> EBONY_HANGING_SIGN = BLOCKS.register("ebony_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.EBONY, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<WallHangingSignBlock> EBONY_WALL_HANGING_SIGN = BLOCKS.register("ebony_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.EBONY, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_WHITE).dropsLike(EBONY_HANGING_SIGN.get())));
    public static final DeferredBlock<Block> CYPRESS_LOG = registerBlock("cypress_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.TERRACOTTA_ORANGE : MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> CYPRESS_WOOD = registerBlock("cypress_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> STRIPPED_CYPRESS_LOG = registerBlock("stripped_cypress_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.TERRACOTTA_YELLOW)));
    public static final DeferredBlock<Block> STRIPPED_CYPRESS_WOOD = registerBlock("stripped_cypress_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_YELLOW)));
    public static final DeferredBlock<Block> CYPRESS_PLANKS = registerBlock("cypress_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<Block> CYPRESS_LEAVES = registerBlock("cypress_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> CYPRESS_SAPLING = registerBlock("cypress_sapling", () -> new SaplingBlock(OWTreeGrowers.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_CYPRESS_SAPLING = BLOCKS.register("potted_cypress_sapling", () -> flowerPot(CYPRESS_SAPLING.get()));
    public static final DeferredBlock<StairBlock> CYPRESS_STAIRS = registerBlock("cypress_stairs", () -> new StairBlock(CYPRESS_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<SlabBlock> CYPRESS_SLAB = registerBlock("cypress_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<FenceBlock> CYPRESS_FENCE = registerBlock("cypress_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<FenceGateBlock> CYPRESS_FENCE_GATE = registerBlock("cypress_fence_gate", () -> new FenceGateBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<DoorBlock> CYPRESS_DOOR = registerBlock("cypress_door", () -> new DoorBlock(OWWoodTypes.CYPRESS_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<TrapDoorBlock> CYPRESS_TRAPDOOR = registerBlock("cypress_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.CYPRESS_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<ButtonBlock> CYPRESS_BUTTON = registerBlock("cypress_button", () -> new ButtonBlock(OWWoodTypes.CYPRESS_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> CYPRESS_PRESSURE_PLATE = registerBlock("cypress_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.CYPRESS_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<StandingSignBlock> CYPRESS_SIGN = BLOCKS.register("cypress_sign", () -> new StandingSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<WallSignBlock> CYPRESS_WALL_SIGN = BLOCKS.register("cypress_wall_sign", () -> new WallSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.TERRACOTTA_ORANGE).dropsLike(CYPRESS_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> CYPRESS_HANGING_SIGN = BLOCKS.register("cypress_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_YELLOW)));
    public static final DeferredBlock<WallHangingSignBlock> CYPRESS_WALL_HANGING_SIGN = BLOCKS.register("cypress_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_YELLOW).dropsLike(CYPRESS_HANGING_SIGN.get())));
    public static final DeferredBlock<Block> BAOBAB_LOG = registerBlock("baobab_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.TERRACOTTA_PINK : MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> BAOBAB_WOOD = registerBlock("baobab_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> STRIPPED_BAOBAB_LOG = registerBlock("stripped_baobab_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> STRIPPED_BAOBAB_WOOD = registerBlock("stripped_baobab_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> BAOBAB_PLANKS = registerBlock("baobab_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<Block> BAOBAB_LEAVES = registerBlock("baobab_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> BAOBAB_SAPLING = registerBlock("baobab_sapling", () -> new SaplingBlock(OWTreeGrowers.BAOBAB, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_BAOBAB_SAPLING = BLOCKS.register("potted_baobab_sapling", () -> flowerPot(BAOBAB_SAPLING.get()));
    public static final DeferredBlock<StairBlock> BAOBAB_STAIRS = registerBlock("baobab_stairs", () -> new StairBlock(BAOBAB_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<SlabBlock> BAOBAB_SLAB = registerBlock("baobab_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<FenceBlock> BAOBAB_FENCE = registerBlock("baobab_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<FenceGateBlock> BAOBAB_FENCE_GATE = registerBlock("baobab_fence_gate", () -> new FenceGateBlock(OWWoodTypes.BAOBAB, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<DoorBlock> BAOBAB_DOOR = registerBlock("baobab_door", () -> new DoorBlock(OWWoodTypes.BAOBAB_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<TrapDoorBlock> BAOBAB_TRAPDOOR = registerBlock("baobab_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.BAOBAB_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<ButtonBlock> BAOBAB_BUTTON = registerBlock("baobab_button", () -> new ButtonBlock(OWWoodTypes.BAOBAB_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> BAOBAB_PRESSURE_PLATE = registerBlock("baobab_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.BAOBAB_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<StandingSignBlock> BAOBAB_SIGN = BLOCKS.register("baobab_sign", () -> new StandingSignBlock(OWWoodTypes.BAOBAB, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<WallSignBlock> BAOBAB_WALL_SIGN = BLOCKS.register("baobab_wall_sign", () -> new WallSignBlock(OWWoodTypes.BAOBAB, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.TERRACOTTA_PINK).dropsLike(BAOBAB_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> BAOBAB_HANGING_SIGN = BLOCKS.register("baobab_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.BAOBAB, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<WallHangingSignBlock> BAOBAB_WALL_HANGING_SIGN = BLOCKS.register("baobab_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.BAOBAB, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_WHITE).dropsLike(BAOBAB_HANGING_SIGN.get())));

}
