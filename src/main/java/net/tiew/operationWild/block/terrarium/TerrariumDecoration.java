package net.tiew.operationWild.block.terrarium;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public record TerrariumDecoration(ItemStack stack, float x, float z, float yaw) {

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("item", stack.save(registries));
        tag.putFloat("x", x);
        tag.putFloat("z", z);
        tag.putFloat("yaw", yaw);
        return tag;
    }

    public static TerrariumDecoration load(CompoundTag tag, HolderLookup.Provider registries) {
        return new TerrariumDecoration(ItemStack.parseOptional(registries, tag.getCompound("item")),
                tag.getFloat("x"), tag.getFloat("z"), tag.getFloat("yaw"));
    }
}
