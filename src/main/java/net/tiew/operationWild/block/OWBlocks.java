package net.tiew.operationWild.block;

import net.minecraft.resources.ResourceLocation;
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
        BLOCKS.addAlias(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "submarine_light"), ResourceLocation.withDefaultNamespace("water"));
        BLOCKS.register(eventBus);
    }

    private static DeferredBlock<Block> pottedSeaPlant(DeferredBlock<Block> plant) {
        DeferredBlock<Block> pot = BLOCKS.register("potted_" + plant.getId().getPath(), () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, plant,
                BlockBehaviour.Properties.of().instabreak().noOcclusion().lightLevel(state -> plant.get().defaultBlockState().getLightEmission()).pushReaction(PushReaction.DESTROY)));
        POTTED_SEA_PLANTS.put(plant, pot);
        return pot;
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

    public static final DeferredBlock<Block> CORRODED_STEEL_PLATING = registerBlock("corroded_steel_plating", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CORRODED_STEEL_FLOOR = registerBlock("corroded_steel_floor", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CORRODED_STEEL_FLOOR_STAIRS = registerBlock("corroded_steel_floor_stairs", () -> new net.minecraft.world.level.block.StairBlock(OWBlocks.CORRODED_STEEL_FLOOR.get().defaultBlockState(), BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CORRODED_STEEL_BEAM = registerBlock("corroded_steel_beam", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CORRODED_STEEL_GRATE = registerBlock("corroded_steel_grate", () -> new net.minecraft.world.level.block.TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> CORRODED_STEEL_LAMP = registerBlock("corroded_steel_lamp", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(s -> 14)));
    public static final DeferredBlock<Block> PATINATED_STEEL_PLATING = registerBlock("patinated_steel_plating", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> PATINATED_STEEL_FLOOR = registerBlock("patinated_steel_floor", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> PATINATED_STEEL_FLOOR_STAIRS = registerBlock("patinated_steel_floor_stairs", () -> new net.minecraft.world.level.block.StairBlock(OWBlocks.PATINATED_STEEL_FLOOR.get().defaultBlockState(), BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> PATINATED_STEEL_BEAM = registerBlock("patinated_steel_beam", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> PATINATED_STEEL_GRATE = registerBlock("patinated_steel_grate", () -> new net.minecraft.world.level.block.TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> PATINATED_STEEL_LAMP = registerBlock("patinated_steel_lamp", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(s -> 14)));
    public static final DeferredBlock<net.tiew.operationWild.note.AdventurerNoteBlock> ADVENTURER_NOTE = BLOCKS.register("adventurer_note", () -> new net.tiew.operationWild.note.AdventurerNoteBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(-1.0F, 3600000.0F).noLootTable().noCollission().noOcclusion().sound(SoundType.WOOL).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> SUBMARINE_UPGRADE_TABLE = registerBlock("submarine_upgrade_table", () -> new net.tiew.operationWild.block.custom.SubmarineUpgradeTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SEATITAN_WRECK_TORSO = registerBlock("seatitan_wreck_torso", () -> new net.tiew.operationWild.block.custom.SeaTitanWreckBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(30.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), 8, 22, 8));
    public static final DeferredBlock<Block> SEATITAN_WRECK_ARM = registerBlock("seatitan_wreck_arm", () -> new net.tiew.operationWild.block.custom.SeaTitanWreckBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(30.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), 5, 11, 8));
    public static final DeferredBlock<Block> SEATITAN_WRECK_LEG = registerBlock("seatitan_wreck_leg", () -> new net.tiew.operationWild.block.custom.SeaTitanWreckBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(30.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), 5, 16, 8));
    public static final DeferredBlock<Block> SEATITAN_WRECK_HUSK = registerBlock("seatitan_wreck_husk", () -> new net.tiew.operationWild.block.custom.SeaTitanWreckBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(30.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), 8, 16, 8));
    public static final DeferredBlock<Block> SEABUG_WRECK_COCKPIT = registerBlock("seabug_wreck_cockpit", () -> new net.tiew.operationWild.block.custom.SeaBugWreckBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion(), () -> net.tiew.operationWild.item.OWItems.SEABUG_COCKPIT.get(), 11, 16, 16));
    public static final DeferredBlock<Block> SEABUG_WRECK_HULL = registerBlock("seabug_wreck_hull", () -> new net.tiew.operationWild.block.custom.SeaBugWreckBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion(), () -> net.tiew.operationWild.item.OWItems.SEABUG_HULL.get(), 16, 23.5, 16));
    public static final DeferredBlock<Block> SEABUG_WRECK_PORTHOLE = registerBlock("seabug_wreck_porthole", () -> new net.tiew.operationWild.block.custom.SeaBugWreckBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion(), () -> net.tiew.operationWild.item.OWItems.SEABUG_PORTHOLE.get(), 9, 16, 12));
    public static final DeferredBlock<Block> LAVENDER = registerBlock("lavender", () -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> CAMELLIA = registerBlock("camellia", () -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<Block> ABYSSAL_KELP = registerBlock("abyssal_kelp", () -> new AbyssalKelpBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).instabreak().noCollission().noOcclusion().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> GLOWING_KELP = registerBlock("glowing_kelp", () -> new GlowingKelpBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).instabreak().noCollission().noOcclusion().lightLevel(s -> s.getValue(GlowingKelpBlock.BULBS) ? 4 : 0).sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<Block> ABYSSAL_ALGAE = registerBlock("abyssal_algae", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> ABYSSAL_FERN = registerBlock("abyssal_fern", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> TALL_ABYSSAL_ALGAE = registerBlock("tall_abyssal_algae", () -> new OWTallAlgaeBlock(() -> OWBlocks.TALL_ABYSSAL_ALGAE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> TALL_ABYSSAL_FERN = registerBlock("tall_abyssal_fern", () -> new OWTallAlgaeBlock(() -> OWBlocks.TALL_ABYSSAL_FERN.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> ABYSSAL_FLOWER = registerBlock("abyssal_flower", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> ABYSSAL_MUSHROOM = registerBlock("abyssal_mushroom", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> RED_ALGAE = registerBlock("red_algae", () -> new OWAlgaeBlock(() -> OWBlocks.TALL_RED_ALGAE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> TALL_RED_ALGAE = BLOCKS.register("tall_red_algae", () -> new OWTallAlgaeBlock(RED_ALGAE, BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> PURPLE_ALGAE = registerBlock("purple_algae", () -> new OWAlgaeBlock(() -> OWBlocks.TALL_PURPLE_ALGAE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> TALL_PURPLE_ALGAE = BLOCKS.register("tall_purple_algae", () -> new OWTallAlgaeBlock(PURPLE_ALGAE, BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_SEAGRASS).offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final DeferredBlock<Block> REED = registerBlock("reed", () -> new ReedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> POTTED_LAVENDER = registerBlock("potted_lavender", () -> flowerPot(LAVENDER.get()));
    public static final DeferredBlock<Block> POTTED_CAMELLIA = registerBlock("potted_camellia", () -> flowerPot(CAMELLIA.get()));

    public static final DeferredBlock<Block> PEACOCK_EGG = registerBlock("peacock_egg", () -> new OWEgg(BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BANJO).strength(2.5F).noOcclusion()));


    public static final DeferredBlock<Block> TEDDY_BEAR = registerBlock("teddy_bear", () -> new TeddyBearBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(2f).noCollission()));

    public static final DeferredBlock<Block> ANIMAL_CARCASS = registerBlock("animal_carcass", () -> new AnimalCarcassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK).strength(0.75f).noOcclusion()));

    public static final DeferredBlock<Block> MEAT_BLOCK = registerBlock("meat_block", () -> new MeatBlock(3, 0.3F, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.6F).sound(SoundType.MUD).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> COOKED_MEAT_BLOCK = registerBlock("cooked_meat_block", () -> new MeatBlock(6, 0.8F, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.6F).sound(SoundType.MUD).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> IVORY_BLOCK = registerBlock("ivory_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<Block> SMOOTH_IVORY = registerBlock("smooth_ivory", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<StairBlock> SMOOTH_IVORY_STAIRS = registerBlock("smooth_ivory_stairs", () -> new StairBlock(SMOOTH_IVORY.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<SlabBlock> SMOOTH_IVORY_SLAB = registerBlock("smooth_ivory_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<Block> IVORY_BRICKS = registerBlock("ivory_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<StairBlock> IVORY_BRICK_STAIRS = registerBlock("ivory_brick_stairs", () -> new StairBlock(IVORY_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<SlabBlock> IVORY_BRICK_SLAB = registerBlock("ivory_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<RotatedPillarBlock> IVORY_PILLAR = registerBlock("ivory_pillar", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<Block> CHISELED_IVORY_BLOCK = registerBlock("chiseled_ivory_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));
    public static final DeferredBlock<Block> IVORY_FRIEZE = registerBlock("ivory_frieze", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK)));

    public static final DeferredBlock<Block> MARKED_MUD = registerBlock("marked_mud", () -> new MarkedMudBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD)));


    public static final DeferredBlock<Block> BEAR_TRAP = registerBlock("bear_trap", () -> new BearTrapBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(0.75f).noOcclusion()));
    public static final DeferredBlock<Block> TIGER_RUG = registerBlock("tiger_rug", () -> new HideRugBlock(HideRugBlock.TIGER_HEAD, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.2F).sound(SoundType.WOOL).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> LION_RUG = registerBlock("lion_rug", () -> new HideRugBlock(HideRugBlock.LION_HEAD, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.2F).sound(SoundType.WOOL).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final java.util.List<DeferredBlock<Block>> TERRARIUMS = java.util.stream.Stream.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped", "redwood", "ebony", "cypress", "baobab", "pine", "larch", "palm", "willow")
            .map(wood -> registerBlock(wood + "_terrarium", () -> (Block) new net.tiew.operationWild.block.terrarium.TerrariumBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.6f).sound(SoundType.GLASS).noOcclusion().isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).pushReaction(PushReaction.BLOCK))))
            .toList();


    public static final DeferredBlock<Block> JADE_ORE = registerBlock("jade_ore", () -> new DropExperienceBlock(ConstantInt.of(0), BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4.0F, 4.0F)));
    public static final DeferredBlock<Block> DEEPSLATE_JADE_ORE = registerBlock("deepslate_jade_ore", () -> new DropExperienceBlock(ConstantInt.of(0), BlockBehaviour.Properties.ofLegacyCopy(OWBlocks.JADE_ORE.get()).mapColor(MapColor.DEEPSLATE).strength(6F, 3.0F).sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> RUBY_ORE = registerBlock("ruby_ore", () -> new DropExperienceBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 5.0F)));
    public static final DeferredBlock<Block> DEEPSLATE_RUBY_ORE = registerBlock("deepslate_ruby_ore", () -> new DropExperienceBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.ofLegacyCopy(OWBlocks.RUBY_ORE.get()).mapColor(MapColor.DEEPSLATE).strength(7.5F, 3.0F).sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> TOPAZ_ORE = registerBlock("topaz_ore", () -> new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4.5F, 4.5F)));
    public static final DeferredBlock<Block> DEEPSLATE_TOPAZ_ORE = registerBlock("deepslate_topaz_ore", () -> new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.ofLegacyCopy(OWBlocks.TOPAZ_ORE.get()).mapColor(MapColor.DEEPSLATE).strength(6.5F, 3.0F).sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> FIRN = registerBlock("firn", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.5F).sound(SoundType.SNOW)));
    public static final DeferredBlock<Block> ICICLE = registerBlock("icicle", () -> new IcicleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.2F).noCollission().noOcclusion().sound(SoundType.GLASS).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> GLOWING_FROST = registerBlock("glowing_frost", () -> new GlowingFrostBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.2F).replaceable().noCollission().sound(SoundType.GLASS).lightLevel(GlowLichenBlock.emission(9)).pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<Block> STEEL_BLOCK = registerBlock("steel_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_DOOR = registerBlock("temple_door", () -> new TempleDoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.WOOD).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_EMBLEM = registerBlock("temple_emblem", () -> new TempleEmblemBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_RUNE_SOCKET = registerBlock("temple_rune_socket", () -> new TempleRuneSocketBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_FIRE_MOUTH = registerBlock("temple_fire_mouth", () -> new TempleFireMouthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).lightLevel(state -> state.getValue(TempleFireMouthBlock.LIT) ? TempleFireMouthBlock.LIGHT : 0)));
    public static final DeferredBlock<Block> TEMPLE_WATER_MOUTH = registerBlock("temple_water_mouth", () -> new TempleWaterMouthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_WIND_MOUTH = registerBlock("temple_wind_mouth", () -> new TempleWindMouthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_NIGHT_SLAB = registerBlock("temple_night_slab", () -> new TempleNightSlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).lightLevel(state -> state.getValue(TempleNightSlabBlock.SEEN) ? 4 : 0)));
    public static final DeferredBlock<Block> TEMPLE_NIGHT_EYE = registerBlock("temple_night_eye", () -> new TempleNightEyeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).lightLevel(state -> state.getValue(TempleNightEyeBlock.LID) == TempleNightEyeBlock.Lid.OPEN ? 9 : 0)));
    public static final DeferredBlock<Block> TEMPLE_VOTIVE = registerBlock("temple_votive", () -> new TempleVotiveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().lightLevel(state -> state.getValue(TempleVotiveBlock.LIT) ? TempleVotiveBlock.LIGHT : 0)));
    public static final DeferredBlock<Block> TEMPLE_TOTEM = registerBlock("temple_totem", () -> new TempleTotemBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_SNARE = registerBlock("temple_snare", () -> new TempleSnareBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_DEN = registerBlock("temple_den", () -> new TempleDenBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_LEVER = registerBlock("temple_lever", () -> new TempleLeverBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion()));
    public static final DeferredBlock<Block> TEMPLE_DORMANT_STONE = registerBlock("temple_dormant_stone", () -> new TempleDormantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().noCollission().forceSolidOn()));
    public static final DeferredBlock<Block> TEMPLE_SLUICE = registerBlock("temple_sluice", () -> new TempleSluiceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_LOOSE_SLAB = registerBlock("temple_loose_slab", () -> new TempleLooseSlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().dynamicShape().forceSolidOn()));
    public static final DeferredBlock<Block> TEMPLE_CHANNEL = registerBlock("temple_channel", () -> new TempleChannelBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().lightLevel(state -> state.getValue(TempleChannelBlock.LIT) ? TempleChannelBlock.LIGHT : 0)));
    public static final DeferredBlock<Block> TEMPLE_BRAZIER = registerBlock("temple_brazier", () -> new TempleBrazierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().lightLevel(state -> state.getValue(TempleBrazierBlock.LIT) ? TempleBrazierBlock.LIGHT : 0)));
    public static final DeferredBlock<Block> TEMPLE_CHANNEL_GAP = registerBlock("temple_channel_gap", () -> new TempleChannelGapBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion()));
    public static final DeferredBlock<Block> TEMPLE_CHANNEL_PIECE = registerBlock("temple_channel_piece", () -> new TempleChannelPieceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().noCollission()));
    public static final DeferredBlock<Block> TEMPLE_PLAN = registerBlock("temple_plan", () -> new TemplePlanBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_CLAW_MARKS = registerBlock("temple_claw_marks", () -> new TempleTraceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY).noOcclusion().noCollission()));
    public static final DeferredBlock<Block> TEMPLE_SHED_SKIN = registerBlock("temple_shed_skin", () -> new TempleTraceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY).noOcclusion().noCollission()));

    public static final DeferredBlock<Block> TEMPLE_CHECKPOINT = registerBlock("temple_checkpoint", () -> new TempleCheckpointBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_SCONCE = registerBlock("temple_sconce", () -> new TempleSconceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().noCollission().lightLevel(state -> TempleSconceBlock.LIGHT)));
    public static final DeferredBlock<Block> TEMPLE_HEARTH = registerBlock("temple_hearth", () -> new TempleHearthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.NETHERRACK).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_ALTAR = registerBlock("temple_altar", () -> new TempleAltarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noOcclusion().lightLevel(state -> state.getValue(TempleAltarBlock.TEAR) ? TempleAltarBlock.LIGHT : 0)));
    public static final DeferredBlock<Block> TEMPLE_FAULT = registerBlock("temple_fault", () -> new TempleFaultBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_JAW = registerBlock("temple_jaw", () -> new TempleJawBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_GLOOM = registerBlock("temple_gloom", () -> new TempleGloomBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1.0F, 3600000.0F).noLootTable().noCollission().noOcclusion().isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_IDOL = registerBlock("temple_idol", () -> new TempleIdolBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.DEEPSLATE_TILES).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> TEMPLE_BRICKS = registerBlock("temple_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)));
    public static final DeferredBlock<StairBlock> TEMPLE_BRICK_STAIRS = registerBlock("temple_brick_stairs", () -> new StairBlock(TEMPLE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_STAIRS)));
    public static final DeferredBlock<SlabBlock> TEMPLE_BRICK_SLAB = registerBlock("temple_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_SLAB)));
    public static final DeferredBlock<WallBlock> TEMPLE_BRICK_WALL = registerBlock("temple_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_WALL)));
    public static final DeferredBlock<Block> MOSSY_TEMPLE_BRICKS = registerBlock("mossy_temple_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSSY_STONE_BRICKS)));
    public static final DeferredBlock<StairBlock> MOSSY_TEMPLE_BRICK_STAIRS = registerBlock("mossy_temple_brick_stairs", () -> new StairBlock(MOSSY_TEMPLE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.MOSSY_STONE_BRICK_STAIRS)));
    public static final DeferredBlock<SlabBlock> MOSSY_TEMPLE_BRICK_SLAB = registerBlock("mossy_temple_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSSY_STONE_BRICK_SLAB)));
    public static final DeferredBlock<WallBlock> MOSSY_TEMPLE_BRICK_WALL = registerBlock("mossy_temple_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSSY_STONE_BRICK_WALL)));
    public static final DeferredBlock<Block> CRACKED_TEMPLE_BRICKS = registerBlock("cracked_temple_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CRACKED_STONE_BRICKS)));
    public static final DeferredBlock<Block> CHISELED_TEMPLE_BRICKS = registerBlock("chiseled_temple_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CHISELED_STONE_BRICKS)));
    public static final DeferredBlock<Block> TEMPLE_BLOCK = registerBlock("temple_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)));

    public static final DeferredBlock<Block> OIL_DEPOSIT = registerBlock("oil_deposit", () -> new OilDepositBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(3.0F, 6.0F).lightLevel(state -> state.getValue(OilDepositBlock.BURNING) ? OilDepositBlock.BURNING_LIGHT : 0).sound(SoundType.MUDDY_MANGROVE_ROOTS)));
    public static final DeferredBlock<Block> DEPLETED_OIL_DEPOSIT = registerBlock("depleted_oil_deposit", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> TOXIC_MIST = BLOCKS.register("toxic_mist", () -> new ToxicMistBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).noCollission().noOcclusion().replaceable().instabreak().noLootTable().lightLevel(state -> state.getValue(ToxicMistBlock.SURFACE) ? 7 : 0).isSuffocating((state, getter, pos) -> false).isViewBlocking((state, getter, pos) -> false).isValidSpawn((state, getter, pos, type) -> false).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> ABYSSAL_LAVA = BLOCKS.register("abyssal_lava", () -> new AbyssalLavaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).noCollission().replaceable().strength(100.0F).noLootTable().lightLevel(state -> state.getValue(AbyssalLavaBlock.FALLING) ? 11 : state.getValue(AbyssalLavaBlock.SURFACE) ? 9 : 0).isSuffocating((state, getter, pos) -> false).isViewBlocking((state, getter, pos) -> false).isValidSpawn((state, getter, pos, type) -> false).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> SCORCHED_ROCK = registerBlock("scorched_rock", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> INCANDESCENT_ROCK = registerBlock("incandescent_rock", () -> new net.tiew.operationWild.block.custom.IncandescentRockBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(3.0F, 6.0F).lightLevel(state -> 3).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> ABYSSAL_MOSS = registerBlock("abyssal_moss", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_NYLIUM).strength(0.3F).sound(SoundType.MOSS)));
    public static final DeferredBlock<Block> ABYSSAL_MOSS_VEIL = registerBlock("abyssal_moss_veil", () -> new GlowLichenBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_NYLIUM).replaceable().noCollission().strength(0.1F).sound(SoundType.MOSS_CARPET).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> ABYSSAL_TENDON = registerBlock("abyssal_tendon", () -> new net.tiew.operationWild.block.custom.AbyssalTendonBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.2F).lightLevel(state -> 3).sound(SoundType.SLIME_BLOCK)));
    public static final DeferredBlock<Block> BLACK_SMOKER = registerBlock("black_smoker", () -> new BlackSmokerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).requiresCorrectToolForDrops().strength(3.0F, 6.0F).lightLevel(state -> 8).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> GIANT_TUBE_WORMS = registerBlock("giant_tube_worms", () -> new OWTallAlgaeBlock(() -> OWBlocks.GIANT_TUBE_WORMS.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_SEAGRASS).mapColor(MapColor.COLOR_RED).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> BLAZING_CORAL = registerBlock("blazing_coral", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).mapColor(MapColor.COLOR_ORANGE).lightLevel(state -> 2).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> SULFUR_SPONGE = registerBlock("sulfur_sponge", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).mapColor(MapColor.COLOR_YELLOW).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> MIDNIGHT_VAPOR = BLOCKS.register("midnight_vapor", () -> new MidnightVaporBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollission().noOcclusion().replaceable().instabreak().noLootTable().lightLevel(state -> state.getValue(MidnightVaporBlock.SURFACE) ? 6 : 0).isSuffocating((state, getter, pos) -> false).isViewBlocking((state, getter, pos) -> false).isValidSpawn((state, getter, pos, type) -> false).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> MIDNIGHT_ROCK = registerBlock("midnight_rock", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> VIOLET_MIDNIGHT_MUSHROOM_BLOCK = registerBlock("violet_midnight_mushroom_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.4F).sound(SoundType.FUNGUS)));
    public static final DeferredBlock<Block> PINK_MIDNIGHT_MUSHROOM_BLOCK = registerBlock("pink_midnight_mushroom_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(0.4F).sound(SoundType.FUNGUS)));
    public static final DeferredBlock<Block> MIDNIGHT_MUSHROOM_GILLS = registerBlock("midnight_mushroom_gills", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.4F).lightLevel(state -> 2).sound(SoundType.FUNGUS)));
    public static final DeferredBlock<Block> MIDNIGHT_MUSHROOM_STEM = registerBlock("midnight_mushroom_stem", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).strength(0.6F).sound(SoundType.STEM)));
    public static final DeferredBlock<Block> MIDNIGHT_ALGAE = registerBlock("midnight_algae", () -> new MidnightAlgaeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).instabreak().noCollission().noOcclusion().sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> TALL_MIDNIGHT_ALGAE = registerBlock("tall_midnight_algae", () -> new OWTallAlgaeBlock(() -> OWBlocks.TALL_MIDNIGHT_ALGAE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_SEAGRASS).mapColor(MapColor.COLOR_PURPLE).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> MIDNIGHT_ANEMONE = registerBlock("midnight_anemone", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).mapColor(MapColor.COLOR_MAGENTA).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredBlock<Block> MIDNIGHT_FLOWER = registerBlock("midnight_flower", () -> new AbyssalPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).mapColor(MapColor.COLOR_LIGHT_BLUE).lightLevel(state -> 3).offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final java.util.Map<DeferredBlock<Block>, DeferredBlock<Block>> POTTED_SEA_PLANTS = new java.util.LinkedHashMap<>();
    public static final DeferredBlock<Block> POTTED_ABYSSAL_KELP = pottedSeaPlant(ABYSSAL_KELP);
    public static final DeferredBlock<Block> POTTED_GLOWING_KELP = pottedSeaPlant(GLOWING_KELP);
    public static final DeferredBlock<Block> POTTED_ABYSSAL_ALGAE = pottedSeaPlant(ABYSSAL_ALGAE);
    public static final DeferredBlock<Block> POTTED_ABYSSAL_FERN = pottedSeaPlant(ABYSSAL_FERN);
    public static final DeferredBlock<Block> POTTED_ABYSSAL_FLOWER = pottedSeaPlant(ABYSSAL_FLOWER);
    public static final DeferredBlock<Block> POTTED_ABYSSAL_MUSHROOM = pottedSeaPlant(ABYSSAL_MUSHROOM);
    public static final DeferredBlock<Block> POTTED_RED_ALGAE = pottedSeaPlant(RED_ALGAE);
    public static final DeferredBlock<Block> POTTED_PURPLE_ALGAE = pottedSeaPlant(PURPLE_ALGAE);
    public static final DeferredBlock<Block> POTTED_BLAZING_CORAL = pottedSeaPlant(BLAZING_CORAL);
    public static final DeferredBlock<Block> POTTED_SULFUR_SPONGE = pottedSeaPlant(SULFUR_SPONGE);
    public static final DeferredBlock<Block> POTTED_MIDNIGHT_ANEMONE = pottedSeaPlant(MIDNIGHT_ANEMONE);
    public static final DeferredBlock<Block> POTTED_MIDNIGHT_FLOWER = pottedSeaPlant(MIDNIGHT_FLOWER);

    public static final DeferredBlock<Block> SADDLER = registerBlock("saddler", () -> new SaddlerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));

    public static final DeferredBlock<Block> DNA_ANALYSER = registerBlock("dna_analyser", () -> new DNAAnalyserBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()));


    public static final DeferredBlock<Block> SUBMARINE_SHIPYARD = registerBlock("submarine_shipyard", () -> new net.tiew.operationWild.block.custom.SubmarineShipyardBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredBlock<Block> SAVAGE_BERRY_BUSH = registerBlock("savage_berry_bush", () -> new SavageBerryBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH), () -> OWItems.SAVAGE_BERRIES.get()));
    public static final DeferredBlock<Block> ALPINE_BERRY_BUSH = BLOCKS.register("alpine_berry_bush", () -> new SavageBerryBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH), () -> OWItems.ALPINE_BERRIES.get()));


    public static final DeferredBlock<Block> SCARIFIED_OAK_LOG = registerBlock("scarified_oak_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_DARK_OAK_LOG = registerBlock("scarified_dark_oak_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_SPRUCE_LOG = registerBlock("scarified_spruce_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_MANGROVE_LOG = registerBlock("scarified_mangrove_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_CHERRY_LOG = registerBlock("scarified_cherry_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_BIRCH_LOG = registerBlock("scarified_birch_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_ACACIA_LOG = registerBlock("scarified_acacia_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SCARIFIED_JUNGLE_LOG = registerBlock("scarified_jungle_log", () -> new ScarifiedWoodLogBlock(BlockBehaviour.Properties.of().mapColor((state) -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava()));


    public static final DeferredBlock<Block> REDWOOD_LOG = registerBlock("redwood_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_LOG).strength(3f).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.COLOR_RED : MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> REDWOOD_WOOD = registerBlock("redwood_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_WOOD).strength(3f).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> STRIPPED_REDWOOD_LOG = registerBlock("stripped_redwood_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_MANGROVE_LOG).strength(3f).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<Block> STRIPPED_REDWOOD_WOOD = registerBlock("stripped_redwood_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_MANGROVE_WOOD).strength(3f).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<Block> REDWOOD_PLANKS = registerBlock("redwood_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_PLANKS).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<Block> REDWOOD_LEAVES = registerBlock("redwood_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> REDWOOD_SAPLING = registerBlock("redwood_sapling", () -> new SaplingBlock(OWTreeGrowers.REDWOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_REDWOOD_SAPLING = BLOCKS.register("potted_redwood_sapling", () -> flowerPot(REDWOOD_SAPLING.get()));
    public static final DeferredBlock<StairBlock> REDWOOD_STAIRS = registerBlock("redwood_stairs", () -> new StairBlock(REDWOOD_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_STAIRS).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<SlabBlock> REDWOOD_SLAB = registerBlock("redwood_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_SLAB).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<FenceBlock> REDWOOD_FENCE = registerBlock("redwood_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_FENCE).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<FenceGateBlock> REDWOOD_FENCE_GATE = registerBlock("redwood_fence_gate", () -> new FenceGateBlock(OWWoodTypes.REDWOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_FENCE_GATE).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<DoorBlock> REDWOOD_DOOR = registerBlock("redwood_door", () -> new DoorBlock(OWWoodTypes.REDWOOD_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_DOOR).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<TrapDoorBlock> REDWOOD_TRAPDOOR = registerBlock("redwood_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.REDWOOD_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_TRAPDOOR).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<ButtonBlock> REDWOOD_BUTTON = registerBlock("redwood_button", () -> new ButtonBlock(OWWoodTypes.REDWOOD_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> REDWOOD_PRESSURE_PLATE = registerBlock("redwood_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.REDWOOD_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_PRESSURE_PLATE).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<StandingSignBlock> REDWOOD_SIGN = BLOCKS.register("redwood_sign", () -> new StandingSignBlock(OWWoodTypes.REDWOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_SIGN).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<WallSignBlock> REDWOOD_WALL_SIGN = BLOCKS.register("redwood_wall_sign", () -> new WallSignBlock(OWWoodTypes.REDWOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_WALL_SIGN).mapColor(MapColor.COLOR_RED).dropsLike(REDWOOD_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> REDWOOD_HANGING_SIGN = BLOCKS.register("redwood_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.REDWOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_HANGING_SIGN).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<WallHangingSignBlock> REDWOOD_WALL_HANGING_SIGN = BLOCKS.register("redwood_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.REDWOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_WALL_HANGING_SIGN).mapColor(MapColor.COLOR_RED).dropsLike(REDWOOD_HANGING_SIGN.get())));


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
    public static final DeferredBlock<Block> CYPRESS_LOG = registerBlock("cypress_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.COLOR_LIGHT_GRAY : MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> CYPRESS_WOOD = registerBlock("cypress_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> STRIPPED_CYPRESS_LOG = registerBlock("stripped_cypress_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<Block> STRIPPED_CYPRESS_WOOD = registerBlock("stripped_cypress_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<Block> CYPRESS_PLANKS = registerBlock("cypress_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<Block> CYPRESS_LEAVES = registerBlock("cypress_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> CYPRESS_SAPLING = registerBlock("cypress_sapling", () -> new SaplingBlock(OWTreeGrowers.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_CYPRESS_SAPLING = BLOCKS.register("potted_cypress_sapling", () -> flowerPot(CYPRESS_SAPLING.get()));
    public static final DeferredBlock<StairBlock> CYPRESS_STAIRS = registerBlock("cypress_stairs", () -> new StairBlock(CYPRESS_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<SlabBlock> CYPRESS_SLAB = registerBlock("cypress_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<FenceBlock> CYPRESS_FENCE = registerBlock("cypress_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<FenceGateBlock> CYPRESS_FENCE_GATE = registerBlock("cypress_fence_gate", () -> new FenceGateBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<DoorBlock> CYPRESS_DOOR = registerBlock("cypress_door", () -> new DoorBlock(OWWoodTypes.CYPRESS_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<TrapDoorBlock> CYPRESS_TRAPDOOR = registerBlock("cypress_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.CYPRESS_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<ButtonBlock> CYPRESS_BUTTON = registerBlock("cypress_button", () -> new ButtonBlock(OWWoodTypes.CYPRESS_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> CYPRESS_PRESSURE_PLATE = registerBlock("cypress_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.CYPRESS_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<StandingSignBlock> CYPRESS_SIGN = BLOCKS.register("cypress_sign", () -> new StandingSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<WallSignBlock> CYPRESS_WALL_SIGN = BLOCKS.register("cypress_wall_sign", () -> new WallSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.COLOR_LIGHT_GRAY).dropsLike(CYPRESS_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> CYPRESS_HANGING_SIGN = BLOCKS.register("cypress_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<WallHangingSignBlock> CYPRESS_WALL_HANGING_SIGN = BLOCKS.register("cypress_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.CYPRESS, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.COLOR_LIGHT_GRAY).dropsLike(CYPRESS_HANGING_SIGN.get())));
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
    public static final DeferredBlock<Block> PINE_LOG = registerBlock("pine_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.SAND : MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> PINE_WOOD = registerBlock("pine_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> STRIPPED_PINE_LOG = registerBlock("stripped_pine_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> STRIPPED_PINE_WOOD = registerBlock("stripped_pine_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> PINE_PLANKS = registerBlock("pine_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> PINE_LEAVES = registerBlock("pine_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> PINE_SAPLING = registerBlock("pine_sapling", () -> new SaplingBlock(OWTreeGrowers.PINE, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_PINE_SAPLING = BLOCKS.register("potted_pine_sapling", () -> flowerPot(PINE_SAPLING.get()));
    public static final DeferredBlock<StairBlock> PINE_STAIRS = registerBlock("pine_stairs", () -> new StairBlock(PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.SAND)));
    public static final DeferredBlock<SlabBlock> PINE_SLAB = registerBlock("pine_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.SAND)));
    public static final DeferredBlock<FenceBlock> PINE_FENCE = registerBlock("pine_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.SAND)));
    public static final DeferredBlock<FenceGateBlock> PINE_FENCE_GATE = registerBlock("pine_fence_gate", () -> new FenceGateBlock(OWWoodTypes.PINE, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.SAND)));
    public static final DeferredBlock<DoorBlock> PINE_DOOR = registerBlock("pine_door", () -> new DoorBlock(OWWoodTypes.PINE_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.SAND)));
    public static final DeferredBlock<TrapDoorBlock> PINE_TRAPDOOR = registerBlock("pine_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.PINE_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.SAND)));
    public static final DeferredBlock<ButtonBlock> PINE_BUTTON = registerBlock("pine_button", () -> new ButtonBlock(OWWoodTypes.PINE_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> PINE_PRESSURE_PLATE = registerBlock("pine_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.PINE_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.SAND)));
    public static final DeferredBlock<StandingSignBlock> PINE_SIGN = BLOCKS.register("pine_sign", () -> new StandingSignBlock(OWWoodTypes.PINE, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.SAND)));
    public static final DeferredBlock<WallSignBlock> PINE_WALL_SIGN = BLOCKS.register("pine_wall_sign", () -> new WallSignBlock(OWWoodTypes.PINE, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.SAND).dropsLike(PINE_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> PINE_HANGING_SIGN = BLOCKS.register("pine_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.PINE, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.SAND)));
    public static final DeferredBlock<WallHangingSignBlock> PINE_WALL_HANGING_SIGN = BLOCKS.register("pine_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.PINE, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.SAND).dropsLike(PINE_HANGING_SIGN.get())));
    public static final DeferredBlock<Block> LARCH_LOG = registerBlock("larch_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.SAND : MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> LARCH_WOOD = registerBlock("larch_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> STRIPPED_LARCH_LOG = registerBlock("stripped_larch_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> STRIPPED_LARCH_WOOD = registerBlock("stripped_larch_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> LARCH_PLANKS = registerBlock("larch_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> LARCH_LEAVES = registerBlock("larch_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> LARCH_SAPLING = registerBlock("larch_sapling", () -> new SaplingBlock(OWTreeGrowers.LARCH, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_LARCH_SAPLING = BLOCKS.register("potted_larch_sapling", () -> flowerPot(LARCH_SAPLING.get()));
    public static final DeferredBlock<StairBlock> LARCH_STAIRS = registerBlock("larch_stairs", () -> new StairBlock(LARCH_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.SAND)));
    public static final DeferredBlock<SlabBlock> LARCH_SLAB = registerBlock("larch_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.SAND)));
    public static final DeferredBlock<FenceBlock> LARCH_FENCE = registerBlock("larch_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.SAND)));
    public static final DeferredBlock<FenceGateBlock> LARCH_FENCE_GATE = registerBlock("larch_fence_gate", () -> new FenceGateBlock(OWWoodTypes.LARCH, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.SAND)));
    public static final DeferredBlock<DoorBlock> LARCH_DOOR = registerBlock("larch_door", () -> new DoorBlock(OWWoodTypes.LARCH_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.SAND)));
    public static final DeferredBlock<TrapDoorBlock> LARCH_TRAPDOOR = registerBlock("larch_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.LARCH_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.SAND)));
    public static final DeferredBlock<ButtonBlock> LARCH_BUTTON = registerBlock("larch_button", () -> new ButtonBlock(OWWoodTypes.LARCH_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> LARCH_PRESSURE_PLATE = registerBlock("larch_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.LARCH_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.SAND)));
    public static final DeferredBlock<StandingSignBlock> LARCH_SIGN = BLOCKS.register("larch_sign", () -> new StandingSignBlock(OWWoodTypes.LARCH, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.SAND)));
    public static final DeferredBlock<WallSignBlock> LARCH_WALL_SIGN = BLOCKS.register("larch_wall_sign", () -> new WallSignBlock(OWWoodTypes.LARCH, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.SAND).dropsLike(LARCH_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> LARCH_HANGING_SIGN = BLOCKS.register("larch_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.LARCH, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.SAND)));
    public static final DeferredBlock<WallHangingSignBlock> LARCH_WALL_HANGING_SIGN = BLOCKS.register("larch_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.LARCH, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.SAND).dropsLike(LARCH_HANGING_SIGN.get())));
    public static final DeferredBlock<Block> PALM_LOG = registerBlock("palm_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOL : MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> PALM_WOOD = registerBlock("palm_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> STRIPPED_PALM_LOG = registerBlock("stripped_palm_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<Block> STRIPPED_PALM_WOOD = registerBlock("stripped_palm_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<Block> PALM_PLANKS = registerBlock("palm_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<Block> PALM_LEAVES = registerBlock("palm_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> PALM_SAPLING = registerBlock("palm_sapling", () -> new PalmSaplingBlock(OWTreeGrowers.PALM, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_PALM_SAPLING = BLOCKS.register("potted_palm_sapling", () -> flowerPot(PALM_SAPLING.get()));
    public static final DeferredBlock<StairBlock> PALM_STAIRS = registerBlock("palm_stairs", () -> new StairBlock(PALM_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<SlabBlock> PALM_SLAB = registerBlock("palm_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<FenceBlock> PALM_FENCE = registerBlock("palm_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<FenceGateBlock> PALM_FENCE_GATE = registerBlock("palm_fence_gate", () -> new FenceGateBlock(OWWoodTypes.PALM, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<DoorBlock> PALM_DOOR = registerBlock("palm_door", () -> new DoorBlock(OWWoodTypes.PALM_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<TrapDoorBlock> PALM_TRAPDOOR = registerBlock("palm_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.PALM_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<ButtonBlock> PALM_BUTTON = registerBlock("palm_button", () -> new ButtonBlock(OWWoodTypes.PALM_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> PALM_PRESSURE_PLATE = registerBlock("palm_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.PALM_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<StandingSignBlock> PALM_SIGN = BLOCKS.register("palm_sign", () -> new StandingSignBlock(OWWoodTypes.PALM, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<WallSignBlock> PALM_WALL_SIGN = BLOCKS.register("palm_wall_sign", () -> new WallSignBlock(OWWoodTypes.PALM, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.WOOL).dropsLike(PALM_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> PALM_HANGING_SIGN = BLOCKS.register("palm_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.PALM, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.WOOL)));
    public static final DeferredBlock<WallHangingSignBlock> PALM_WALL_HANGING_SIGN = BLOCKS.register("palm_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.PALM, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.WOOL).dropsLike(PALM_HANGING_SIGN.get())));
    public static final DeferredBlock<Block> DATE_CLUSTER = BLOCKS.register("date_cluster", () -> new DateClusterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).randomTicks().noCollission().instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> DRAGON_FRUIT = BLOCKS.register("dragon_fruit", () -> new DragonFruitBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(0.4F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> WILLOW_LOG = registerBlock("willow_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.TERRACOTTA_WHITE : MapColor.TERRACOTTA_CYAN)));
    public static final DeferredBlock<Block> WILLOW_WOOD = registerBlock("willow_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_CYAN)));
    public static final DeferredBlock<Block> STRIPPED_WILLOW_LOG = registerBlock("stripped_willow_log", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> STRIPPED_WILLOW_WOOD = registerBlock("stripped_willow_wood", () -> new OWFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_WOOD).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> WILLOW_PLANKS = registerBlock("willow_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> WILLOW_LEAVES = registerBlock("willow_leaves", () -> leaves(SoundType.GRASS));
    public static final DeferredBlock<Block> WILLOW_SAPLING = registerBlock("willow_sapling", () -> new SaplingBlock(OWTreeGrowers.WILLOW, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_WILLOW_SAPLING = BLOCKS.register("potted_willow_sapling", () -> flowerPot(WILLOW_SAPLING.get()));
    public static final DeferredBlock<StairBlock> WILLOW_STAIRS = registerBlock("willow_stairs", () -> new StairBlock(WILLOW_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_STAIRS).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<SlabBlock> WILLOW_SLAB = registerBlock("willow_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SLAB).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<FenceBlock> WILLOW_FENCE = registerBlock("willow_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<FenceGateBlock> WILLOW_FENCE_GATE = registerBlock("willow_fence_gate", () -> new FenceGateBlock(OWWoodTypes.WILLOW, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_FENCE_GATE).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<DoorBlock> WILLOW_DOOR = registerBlock("willow_door", () -> new DoorBlock(OWWoodTypes.WILLOW_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_DOOR).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<TrapDoorBlock> WILLOW_TRAPDOOR = registerBlock("willow_trapdoor", () -> new TrapDoorBlock(OWWoodTypes.WILLOW_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_TRAPDOOR).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<ButtonBlock> WILLOW_BUTTON = registerBlock("willow_button", () -> new ButtonBlock(OWWoodTypes.WILLOW_SET, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> WILLOW_PRESSURE_PLATE = registerBlock("willow_pressure_plate", () -> new PressurePlateBlock(OWWoodTypes.WILLOW_SET, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PRESSURE_PLATE).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<StandingSignBlock> WILLOW_SIGN = BLOCKS.register("willow_sign", () -> new StandingSignBlock(OWWoodTypes.WILLOW, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SIGN).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<WallSignBlock> WILLOW_WALL_SIGN = BLOCKS.register("willow_wall_sign", () -> new WallSignBlock(OWWoodTypes.WILLOW, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_SIGN).mapColor(MapColor.TERRACOTTA_WHITE).dropsLike(WILLOW_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> WILLOW_HANGING_SIGN = BLOCKS.register("willow_hanging_sign", () -> new CeilingHangingSignBlock(OWWoodTypes.WILLOW, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<WallHangingSignBlock> WILLOW_WALL_HANGING_SIGN = BLOCKS.register("willow_wall_hanging_sign", () -> new WallHangingSignBlock(OWWoodTypes.WILLOW, BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_WALL_HANGING_SIGN).mapColor(MapColor.TERRACOTTA_WHITE).dropsLike(WILLOW_HANGING_SIGN.get())));

}
