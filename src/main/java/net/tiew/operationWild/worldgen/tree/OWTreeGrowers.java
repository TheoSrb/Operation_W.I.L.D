package net.tiew.operationWild.worldgen.tree;

import net.minecraft.world.level.block.grower.TreeGrower;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.worldgen.OWConfiguredFeatures;

import java.util.Optional;

public class OWTreeGrowers {
    public static final TreeGrower REDWOOD = new TreeGrower(OperationWild.MOD_ID + ":redwood",
            Optional.empty(), Optional.of(OWConfiguredFeatures.REDWOOD), Optional.empty());

    public static final TreeGrower EBONY = new TreeGrower(OperationWild.MOD_ID + ":ebony",
            Optional.of(OWConfiguredFeatures.GIANT_EBONY), Optional.of(OWConfiguredFeatures.EBONY), Optional.empty());

    public static final TreeGrower CYPRESS = new TreeGrower(OperationWild.MOD_ID + ":cypress",
            Optional.of(OWConfiguredFeatures.GIANT_CYPRESS), Optional.of(OWConfiguredFeatures.CYPRESS), Optional.empty());

    public static final TreeGrower BAOBAB = new TreeGrower(OperationWild.MOD_ID + ":baobab",
            Optional.of(OWConfiguredFeatures.BAOBAB), Optional.of(OWConfiguredFeatures.YOUNG_BAOBAB), Optional.empty());

    public static final TreeGrower PINE = new TreeGrower(OperationWild.MOD_ID + ":pine",
            Optional.of(OWConfiguredFeatures.GIANT_PINE), Optional.of(OWConfiguredFeatures.PINE), Optional.empty());

    public static final TreeGrower LARCH = new TreeGrower(OperationWild.MOD_ID + ":larch",
            Optional.of(OWConfiguredFeatures.GIANT_LARCH), Optional.of(OWConfiguredFeatures.LARCH), Optional.empty());

    public static final TreeGrower PALM = new TreeGrower(OperationWild.MOD_ID + ":palm",
            Optional.of(OWConfiguredFeatures.PALM_CLUSTER), Optional.of(OWConfiguredFeatures.PALM), Optional.empty());

    public static final TreeGrower WILLOW = new TreeGrower(OperationWild.MOD_ID + ":willow",
            Optional.of(OWConfiguredFeatures.GREAT_WILLOW), Optional.of(OWConfiguredFeatures.WILLOW), Optional.empty());

}
