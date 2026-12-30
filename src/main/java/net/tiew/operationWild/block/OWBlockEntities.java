package net.tiew.operationWild.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.entity.OilVentBlockEntity;

public final class OWBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, OperationWild.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilVentBlockEntity>> OIL_VENT = BLOCK_ENTITIES.register("oil_vent",
            () -> BlockEntityType.Builder.of(OilVentBlockEntity::new, OWBlocks.OIL_DEPOSIT.get(), OWBlocks.BLACK_SMOKER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<net.tiew.operationWild.block.terrarium.TerrariumBlockEntity>> TERRARIUM = BLOCK_ENTITIES.register("terrarium",
            () -> BlockEntityType.Builder.of(net.tiew.operationWild.block.terrarium.TerrariumBlockEntity::new, OWBlocks.TERRARIUMS.stream().map(net.neoforged.neoforge.registries.DeferredBlock::get).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<net.tiew.operationWild.note.AdventurerNoteBlockEntity>> ADVENTURER_NOTE = BLOCK_ENTITIES.register("adventurer_note",
            () -> BlockEntityType.Builder.of(net.tiew.operationWild.note.AdventurerNoteBlockEntity::new, OWBlocks.ADVENTURER_NOTE.get()).build(null));

    private OWBlockEntities() {
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
