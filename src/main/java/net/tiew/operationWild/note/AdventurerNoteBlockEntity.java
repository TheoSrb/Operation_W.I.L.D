package net.tiew.operationWild.note;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.component.OWDataComponentTypes;

public class AdventurerNoteBlockEntity extends BlockEntity {

    private static final String NOTE = "note";

    private String note = "";

    public AdventurerNoteBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.ADVENTURER_NOTE.get(), pos, state);
    }

    public String note() {
        return note;
    }

    void setNote(String id) {
        note = id;
        setChanged();
    }

    public boolean isGoneFor(Player player) {
        return OWPickedNotes.hides(player, note);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        note = input.getOrDefault(OWDataComponentTypes.NOTE.get(), "");
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!note.isEmpty()) components.set(OWDataComponentTypes.NOTE.get(), note);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove(NOTE);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString(NOTE, note);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        note = tag.getString(NOTE);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
