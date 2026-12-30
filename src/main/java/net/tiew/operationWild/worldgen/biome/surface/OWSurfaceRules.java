package net.tiew.operationWild.worldgen.biome.surface;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.biome.OWBiomeUtils;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public class OWSurfaceRules {
    private static final SurfaceRules.RuleSource DIRT = makeStateRule(Blocks.DIRT);
    private static final SurfaceRules.RuleSource PACKED_MUD = makeStateRule(Blocks.PACKED_MUD);
    private static final SurfaceRules.RuleSource GRASS_BLOCK = makeStateRule(Blocks.GRASS_BLOCK);
    private static final SurfaceRules.RuleSource STONE = makeStateRule(Blocks.STONE);
    private static final SurfaceRules.RuleSource PODZOL = makeStateRule(Blocks.PODZOL);
    private static final SurfaceRules.RuleSource SAND = makeStateRule(Blocks.SAND);
    private static final SurfaceRules.RuleSource GRAVEL = makeStateRule(Blocks.GRAVEL);
    private static final SurfaceRules.RuleSource MUD = makeStateRule(Blocks.MUD);
    private static final SurfaceRules.RuleSource MOSS_BLOCK = makeStateRule(Blocks.MOSS_BLOCK);
    private static final SurfaceRules.RuleSource WATER = makeStateRule(Blocks.WATER);
    private static final SurfaceRules.RuleSource COARSE_DIRT = makeStateRule(Blocks.COARSE_DIRT);
    private static final SurfaceRules.RuleSource CLAY = makeStateRule(Blocks.CLAY);
    private static final SurfaceRules.RuleSource SANDSTONE = makeStateRule(Blocks.SANDSTONE);
    private static final SurfaceRules.RuleSource RED_SAND = makeStateRule(Blocks.RED_SAND);
    private static final SurfaceRules.RuleSource RED_SANDSTONE = makeStateRule(Blocks.RED_SANDSTONE);
    private static final SurfaceRules.RuleSource TERRACOTTA = makeStateRule(Blocks.TERRACOTTA);

    public static SurfaceRules.RuleSource makeRules() {
        SurfaceRules.ConditionSource isRedwoodBiome = SurfaceRules.isBiome(OWBiomes.REDWOOD_FOREST_BIOME);
        SurfaceRules.ConditionSource isRainforestBiome = SurfaceRules.isBiome(OWBiomes.CANOPY_RAINFOREST_BIOME);
        SurfaceRules.ConditionSource isCypressMarshBiome = SurfaceRules.isBiome(OWBiomes.CYPRESS_MARSH_BIOME);
        SurfaceRules.ConditionSource isBaobabSavannaBiome = SurfaceRules.isBiome(OWBiomes.BAOBAB_SAVANNA_BIOME);
        SurfaceRules.ConditionSource isLavenderFieldsBiome = SurfaceRules.isBiome(OWBiomes.LAVENDER_FIELDS_BIOME);
        SurfaceRules.ConditionSource isTemperatePrairieBiome = SurfaceRules.isBiome(OWBiomes.TEMPERATE_PRAIRIE_BIOME);
        SurfaceRules.ConditionSource isFloodplainBiome = SurfaceRules.isBiome(OWBiomes.FLOODPLAIN_BIOME);
        SurfaceRules.ConditionSource isVolcanicArchipelagoBiome = SurfaceRules.isBiome(OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME);
        SurfaceRules.ConditionSource isOasisBiome = SurfaceRules.isBiome(OWBiomes.OASIS_BIOME);
        SurfaceRules.ConditionSource isKarstSpiresBiome = SurfaceRules.isBiome(OWBiomes.KARST_SPIRES_BIOME);
        SurfaceRules.ConditionSource isAlpineForestBiome = SurfaceRules.isBiome(OWBiomes.ALPINE_FOREST_BIOME);
        SurfaceRules.ConditionSource isAboveWater = SurfaceRules.waterBlockCheck(-1, 0);
        SurfaceRules.ConditionSource isOnFloor = SurfaceRules.ON_FLOOR;
        SurfaceRules.ConditionSource isUnderFloor = SurfaceRules.UNDER_FLOOR;

        SurfaceRules.RuleSource redwoodSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.015D), PODZOL),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.001D), PACKED_MUD),
                                GRASS_BLOCK
                        )

                ),
                SurfaceRules.ifTrue(isUnderFloor,
                        SurfaceRules.sequence(
                                DIRT,
                                STONE
                        )
                )
        );

        SurfaceRules.RuleSource rainforestSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater), MUD),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.35D), PODZOL),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.3D), MOSS_BLOCK),
                                GRASS_BLOCK
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor, DIRT)
        );

        SurfaceRules.ConditionSource marshPuddle = SurfaceRules.noiseCondition(Noises.SWAMP, -0.3D);
        SurfaceRules.ConditionSource atOrAbove61 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(61), 0);
        SurfaceRules.ConditionSource atOrAbove62 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0);
        SurfaceRules.ConditionSource atOrAbove63 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(63), 0);

        SurfaceRules.RuleSource cypressMarshSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(atOrAbove62, SurfaceRules.ifTrue(SurfaceRules.not(atOrAbove63), SurfaceRules.ifTrue(marshPuddle, WATER))),
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater), MUD),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.3D), MOSS_BLOCK),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.45D), MUD),
                                GRASS_BLOCK
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(atOrAbove61, SurfaceRules.ifTrue(SurfaceRules.not(atOrAbove62), SurfaceRules.ifTrue(marshPuddle, MUD))),
                                DIRT
                        )
                )
        );

        SurfaceRules.RuleSource baobabSavannaSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater), DIRT),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.3D), COARSE_DIRT),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.5D), PACKED_MUD),
                                GRASS_BLOCK
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor, DIRT)
        );

        SurfaceRules.RuleSource lavenderFieldsSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater), GRAVEL),
                                GRASS_BLOCK
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor, DIRT)
        );

        SurfaceRules.RuleSource temperatePrairieSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater), MUD),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.55D), COARSE_DIRT),
                                GRASS_BLOCK
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor, DIRT)
        );

        SurfaceRules.RuleSource karstSpiresSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(atOrAbove63,
                                        SurfaceRules.sequence(
                                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.4D), MOSS_BLOCK),
                                                GRASS_BLOCK)),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.45D), CLAY),
                                SAND)),
                SurfaceRules.ifTrue(isUnderFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(atOrAbove62, DIRT),
                                SAND))
        );

        SurfaceRules.RuleSource volcanicArchipelagoSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.55D), GRAVEL)),
                                SAND)),
                SurfaceRules.ifTrue(isUnderFloor, SANDSTONE)
        );

        SurfaceRules.RuleSource scarletOceanSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor, SAND),
                SurfaceRules.ifTrue(isUnderFloor, SANDSTONE)
        );

        SurfaceRules.RuleSource icebergSeaSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.42D), CLAY),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.3D), SAND),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, -10.0D, -0.62D), STONE),
                                GRAVEL)),
                SurfaceRules.ifTrue(isUnderFloor, STONE)
        );

        SurfaceRules.RuleSource alpineForestSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater), GRAVEL),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.35D), PODZOL),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.5D), MOSS_BLOCK),
                                GRASS_BLOCK
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor, DIRT)
        );

        SurfaceRules.RuleSource oasisSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor, SAND),
                SurfaceRules.ifTrue(isUnderFloor, SAND),
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, true, 6, net.minecraft.world.level.levelgen.placement.CaveSurface.FLOOR), SANDSTONE)
        );

        SurfaceRules.RuleSource defaultSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(isAboveWater, GRASS_BLOCK),
                                DIRT
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor, STONE)
        );

        SurfaceRules.RuleSource floodplainSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isOnFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater),
                                        SurfaceRules.sequence(
                                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.35D), CLAY),
                                                MUD)),
                                SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(64), 0)),
                                        SurfaceRules.sequence(
                                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.ROOTED_PATCH, 0.25D), MUD),
                                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(OWBiomeUtils.OWNoises.PODZOL_PATCH, 0.5D), COARSE_DIRT))),
                                GRASS_BLOCK
                        )
                ),
                SurfaceRules.ifTrue(isUnderFloor,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.not(isAboveWater), MUD),
                                DIRT
                        )
                )
        );

        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(isRedwoodBiome, redwoodSurface),
                SurfaceRules.ifTrue(isRainforestBiome, rainforestSurface),
                SurfaceRules.ifTrue(isCypressMarshBiome, cypressMarshSurface),
                SurfaceRules.ifTrue(isBaobabSavannaBiome, baobabSavannaSurface),
                SurfaceRules.ifTrue(isLavenderFieldsBiome, lavenderFieldsSurface),
                SurfaceRules.ifTrue(isTemperatePrairieBiome, temperatePrairieSurface),
                SurfaceRules.ifTrue(isFloodplainBiome, floodplainSurface),
                SurfaceRules.ifTrue(isKarstSpiresBiome, karstSpiresSurface),
                SurfaceRules.ifTrue(isVolcanicArchipelagoBiome, volcanicArchipelagoSurface),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(OWBiomes.SCARLET_OCEAN_BIOME), scarletOceanSurface),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(OWBiomes.ICEBERG_SEA_BIOME), icebergSeaSurface),
                SurfaceRules.ifTrue(isAlpineForestBiome, alpineForestSurface),
                SurfaceRules.ifTrue(isOasisBiome, oasisSurface),
                defaultSurface
        );
    }

    private static SurfaceRules.RuleSource makeStateRule(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }
}
