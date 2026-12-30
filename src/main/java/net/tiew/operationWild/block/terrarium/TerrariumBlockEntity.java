package net.tiew.operationWild.block.terrarium;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.OWBlockEntities;

import java.util.ArrayList;
import java.util.List;

public class TerrariumBlockEntity extends BlockEntity {

    private BlockPos minOffset = BlockPos.ZERO;
    private BlockPos maxOffset = BlockPos.ZERO;
    private ItemStack substrate = ItemStack.EMPTY;
    private final List<TerrariumDecoration> decorations = new ArrayList<>();

    public TerrariumBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TERRARIUM.get(), pos, state);
    }

    public TerrariumBox box() {
        return new TerrariumBox(this.worldPosition.offset(minOffset), this.worldPosition.offset(maxOffset));
    }

    public void setBox(TerrariumBox box) {
        BlockPos min = box.min().subtract(this.worldPosition);
        BlockPos max = box.max().subtract(this.worldPosition);
        if (min.equals(minOffset) && max.equals(maxOffset)) return;
        this.minOffset = min;
        this.maxOffset = max;
        changed();
    }

    public ItemStack substrate() {
        return substrate;
    }

    public void setSubstrate(ItemStack stack) {
        this.substrate = stack;
        if (this.level != null) {
            BlockState state = this.getBlockState();
            boolean floor = !stack.isEmpty() && !state.getValue(TerrariumBlock.property(net.minecraft.core.Direction.DOWN));
            this.level.setBlock(this.worldPosition, state.setValue(TerrariumBlock.FLOOR, floor), Block.UPDATE_CLIENTS);
        }
        changed();
    }

    public ItemStack takeSubstrate() {
        ItemStack taken = substrate;
        substrate = ItemStack.EMPTY;
        setChanged();
        return taken;
    }

    public List<TerrariumDecoration> decorations() {
        return decorations;
    }

    public void addDecoration(TerrariumDecoration decoration) {
        decorations.add(decoration);
        changed();
    }

    public TerrariumDecoration removeDecoration(int index) {
        TerrariumDecoration removed = decorations.remove(index);
        changed();
        return removed;
    }

    public boolean isEmpty() {
        return substrate.isEmpty() && decorations.isEmpty();
    }

    private boolean accepts(TerrariumDecoration decoration) {
        if (decorations.size() >= TerrariumLayout.MAX_DECORATIONS) return false;
        List<TerrariumLayout.Placed> placed = TerrariumLayout.place(this);
        TerrariumLayout.Placed below = TerrariumLayout.top(placed, decoration.x(), decoration.z());
        return below == null ? TerrariumLayout.columns(placed) < TerrariumLayout.MAX_COLUMNS
                : TerrariumLayout.isSupport(below.decoration().stack());
    }

    public void dropStacksAbove(double limit) {
        List<TerrariumLayout.Placed> placed = TerrariumLayout.place(this);
        for (int i = placed.size() - 1; i >= 0; i--) {
            TerrariumLayout.Placed high = placed.get(i);
            boolean stacked = placed.stream().anyMatch(other -> other.column() == high.column() && other.index() < high.index());
            if (stacked && !TerrariumLayout.fits(this, high.column(), high.index(), ItemStack.EMPTY, limit)) drop(removeDecoration(i).stack());
        }
    }

    public void moveContentsTo(TerrariumBlockEntity target) {
        if (!substrate.isEmpty()) {
            if (target.substrate.isEmpty()) target.setSubstrate(substrate);
            else drop(substrate);
        }
        for (TerrariumDecoration decoration : decorations) {
            if (target.accepts(decoration)) target.addDecoration(decoration);
            else drop(decoration.stack());
        }
        decorations.clear();
        setSubstrate(ItemStack.EMPTY);
    }

    public void dropContents() {
        if (!substrate.isEmpty()) drop(substrate);
        for (TerrariumDecoration decoration : decorations) drop(decoration.stack());
        substrate = ItemStack.EMPTY;
        decorations.clear();
    }

    private void drop(ItemStack stack) {
        if (this.level == null || this.level.isClientSide()) return;
        Containers.dropItemStack(this.level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, stack.copy());
    }

    private void changed() {
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("boxMin", minOffset.asLong());
        tag.putLong("boxMax", maxOffset.asLong());
        if (!substrate.isEmpty()) tag.put("substrate", substrate.save(registries));
        ListTag list = new ListTag();
        for (TerrariumDecoration decoration : decorations) list.add(decoration.save(registries));
        tag.put("decorations", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        minOffset = BlockPos.of(tag.getLong("boxMin"));
        maxOffset = BlockPos.of(tag.getLong("boxMax"));
        substrate = tag.contains("substrate") ? ItemStack.parseOptional(registries, tag.getCompound("substrate")) : ItemStack.EMPTY;
        decorations.clear();
        ListTag list = tag.getList("decorations", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            TerrariumDecoration decoration = TerrariumDecoration.load(list.getCompound(i), registries);
            if (!decoration.stack().isEmpty()) decorations.add(decoration);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
