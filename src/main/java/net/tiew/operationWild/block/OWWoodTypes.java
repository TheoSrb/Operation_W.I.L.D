package net.tiew.operationWild.block;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.tiew.operationWild.OperationWild;

public class OWWoodTypes {
    public static final BlockSetType EBONY_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":ebony"));
    public static final WoodType EBONY = WoodType.register(new WoodType(OperationWild.MOD_ID + ":ebony", EBONY_SET));
    public static final BlockSetType CYPRESS_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":cypress"));
    public static final WoodType CYPRESS = WoodType.register(new WoodType(OperationWild.MOD_ID + ":cypress", CYPRESS_SET));
    public static final BlockSetType BAOBAB_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":baobab"));
    public static final WoodType BAOBAB = WoodType.register(new WoodType(OperationWild.MOD_ID + ":baobab", BAOBAB_SET));
}
