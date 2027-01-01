package net.tiew.operationWild.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleAltarBlock;
import net.tiew.operationWild.block.custom.TempleFlight;
import net.tiew.operationWild.block.custom.TempleGates;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class TempleAltarBlockEntity extends BlockEntity {

    private static final int CHECK_TICKS = 10;
    private static final double SIGHT = 44.0;
    private static final double SAME_FLOOR = 22.0;

    private final Set<UUID> met = new HashSet<>();

    public TempleAltarBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_ALTAR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TempleAltarBlockEntity altar) {
        if (!(level instanceof ServerLevel server) || level.getGameTime() % CHECK_TICKS != 0 || !state.getValue(TempleAltarBlock.TEAR)) return;
        List<ServerPlayer> newcomers = server.players().stream().filter(player -> TempleGates.plays(player) && !altar.met.contains(player.getUUID())
                && Math.abs(player.getY() - pos.getY()) < SAME_FLOOR && player.position().closerThan(Vec3.atCenterOf(pos), SIGHT)).toList();
        if (newcomers.isEmpty()) return;
        newcomers.forEach(player -> altar.met.add(player.getUUID()));
        altar.setChanged();
        TempleFlight.discover(pos, state, newcomers);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag seen = new CompoundTag();
        int index = 0;
        for (UUID id : met) seen.putUUID(String.valueOf(index++), id);
        tag.put("met", seen);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        met.clear();
        CompoundTag seen = tag.getCompound("met");
        for (String key : seen.getAllKeys()) met.add(seen.getUUID(key));
    }
}
