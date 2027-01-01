package net.tiew.operationWild.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.entity.TempleAltarBlockEntity;
import net.tiew.operationWild.block.entity.TempleHearthBlockEntity;
import net.tiew.operationWild.block.entity.OilVentBlockEntity;
import net.tiew.operationWild.block.entity.TempleFireMouthBlockEntity;
import net.tiew.operationWild.block.entity.TempleWaterMouthBlockEntity;
import net.tiew.operationWild.block.entity.TempleWindMouthBlockEntity;
import net.tiew.operationWild.block.entity.TempleNightSlabBlockEntity;
import net.tiew.operationWild.block.entity.TempleNightEyeBlockEntity;
import net.tiew.operationWild.block.entity.TempleDenBlockEntity;

public final class OWBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, OperationWild.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilVentBlockEntity>> OIL_VENT = BLOCK_ENTITIES.register("oil_vent",
            () -> BlockEntityType.Builder.of(OilVentBlockEntity::new, OWBlocks.OIL_DEPOSIT.get(), OWBlocks.BLACK_SMOKER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<net.tiew.operationWild.block.terrarium.TerrariumBlockEntity>> TERRARIUM = BLOCK_ENTITIES.register("terrarium",
            () -> BlockEntityType.Builder.of(net.tiew.operationWild.block.terrarium.TerrariumBlockEntity::new, OWBlocks.TERRARIUMS.stream().map(net.neoforged.neoforge.registries.DeferredBlock::get).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<net.tiew.operationWild.note.AdventurerNoteBlockEntity>> ADVENTURER_NOTE = BLOCK_ENTITIES.register("adventurer_note",
            () -> BlockEntityType.Builder.of(net.tiew.operationWild.note.AdventurerNoteBlockEntity::new, OWBlocks.ADVENTURER_NOTE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleFireMouthBlockEntity>> TEMPLE_FIRE_MOUTH = BLOCK_ENTITIES.register("temple_fire_mouth",
            () -> BlockEntityType.Builder.of(TempleFireMouthBlockEntity::new, OWBlocks.TEMPLE_FIRE_MOUTH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleWindMouthBlockEntity>> TEMPLE_WIND_MOUTH = BLOCK_ENTITIES.register("temple_wind_mouth",
            () -> BlockEntityType.Builder.of(TempleWindMouthBlockEntity::new, OWBlocks.TEMPLE_WIND_MOUTH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleNightSlabBlockEntity>> TEMPLE_NIGHT_SLAB = BLOCK_ENTITIES.register("temple_night_slab",
            () -> BlockEntityType.Builder.of(TempleNightSlabBlockEntity::new, OWBlocks.TEMPLE_NIGHT_SLAB.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleNightEyeBlockEntity>> TEMPLE_NIGHT_EYE = BLOCK_ENTITIES.register("temple_night_eye",
            () -> BlockEntityType.Builder.of(TempleNightEyeBlockEntity::new, OWBlocks.TEMPLE_NIGHT_EYE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleHearthBlockEntity>> TEMPLE_HEARTH = BLOCK_ENTITIES.register("temple_hearth",
            () -> BlockEntityType.Builder.of(TempleHearthBlockEntity::new, OWBlocks.TEMPLE_HEARTH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleAltarBlockEntity>> TEMPLE_ALTAR = BLOCK_ENTITIES.register("temple_altar",
            () -> BlockEntityType.Builder.of(TempleAltarBlockEntity::new, OWBlocks.TEMPLE_ALTAR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleDenBlockEntity>> TEMPLE_DEN = BLOCK_ENTITIES.register("temple_den",
            () -> BlockEntityType.Builder.of(TempleDenBlockEntity::new, OWBlocks.TEMPLE_DEN.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TempleWaterMouthBlockEntity>> TEMPLE_WATER_MOUTH = BLOCK_ENTITIES.register("temple_water_mouth",
            () -> BlockEntityType.Builder.of(TempleWaterMouthBlockEntity::new, OWBlocks.TEMPLE_WATER_MOUTH.get()).build(null));

    private OWBlockEntities() {
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
