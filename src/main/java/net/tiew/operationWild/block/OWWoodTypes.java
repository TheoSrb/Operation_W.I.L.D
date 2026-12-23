package net.tiew.operationWild.block;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.tiew.operationWild.OperationWild;

public class OWWoodTypes {
    public static final BlockSetType REDWOOD_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":redwood"));
    public static final WoodType REDWOOD = WoodType.register(new WoodType(OperationWild.MOD_ID + ":redwood", REDWOOD_SET));
    public static final BlockSetType EBONY_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":ebony"));
    public static final WoodType EBONY = WoodType.register(new WoodType(OperationWild.MOD_ID + ":ebony", EBONY_SET));
    public static final BlockSetType CYPRESS_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":cypress"));
    public static final WoodType CYPRESS = WoodType.register(new WoodType(OperationWild.MOD_ID + ":cypress", CYPRESS_SET));
    public static final BlockSetType BAOBAB_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":baobab"));
    public static final WoodType BAOBAB = WoodType.register(new WoodType(OperationWild.MOD_ID + ":baobab", BAOBAB_SET));
    public static final BlockSetType PINE_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":pine"));
    public static final WoodType PINE = WoodType.register(new WoodType(OperationWild.MOD_ID + ":pine", PINE_SET));
    public static final BlockSetType LARCH_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":larch"));
    public static final WoodType LARCH = WoodType.register(new WoodType(OperationWild.MOD_ID + ":larch", LARCH_SET));
    public static final BlockSetType PALM_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":palm"));
    public static final WoodType PALM = WoodType.register(new WoodType(OperationWild.MOD_ID + ":palm", PALM_SET));
    public static final BlockSetType WILLOW_SET = BlockSetType.register(new BlockSetType(OperationWild.MOD_ID + ":willow"));
    public static final WoodType WILLOW = WoodType.register(new WoodType(OperationWild.MOD_ID + ":willow", WILLOW_SET));
}
