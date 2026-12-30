package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class OWBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_JADE_ORE = registerKey("add_jade_ore");
    public static final ResourceKey<BiomeModifier> ADD_RUBY_ORE = registerKey("add_ruby_ore");
    public static final ResourceKey<BiomeModifier> ADD_TOPAZ_ORE = registerKey("add_topaz_ore");
    public static final ResourceKey<BiomeModifier> ADD_DEEP_ORES = registerKey("add_deep_ores");


    public record SpawnRule(ResourceKey<BiomeModifier> modifier,
                            Supplier<? extends EntityType<?>> entity,
                            List<ResourceKey<Biome>> biomes,
                            OWSpawnRarity rarity,
                            int weight,
                            int chunkOneIn,
                            int minCount,
                            int maxCount) {
    }

    @SafeVarargs
    private static SpawnRule rule(String name, Supplier<? extends EntityType<?>> entity, OWSpawnRarity rarity, int weight, int chunkOneIn,
                                  int minCount, int maxCount, ResourceKey<Biome>... biomes) {
        return new SpawnRule(registerKey(name), entity, List.of(biomes), rarity, weight, chunkOneIn, minCount, maxCount);
    }

    @SuppressWarnings("unchecked")
    private static final ResourceKey<Biome>[] SCORPION_BIOMES = new ResourceKey[]{Biomes.DESERT, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS};

    @SafeVarargs
    private static SpawnRule caveRule(String name, Supplier<? extends EntityType<?>> entity, OWSpawnRarity rarity, int weight, int chunkOneIn, ResourceKey<Biome>... excluded) {
        List<ResourceKey<Biome>> caves = Stream.concat(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD.usedBiomes(), Stream.of(
                OWBiomes.REDWOOD_FOREST_BIOME, OWBiomes.CANOPY_RAINFOREST_BIOME, OWBiomes.CYPRESS_MARSH_BIOME, OWBiomes.BAOBAB_SAVANNA_BIOME,
                OWBiomes.FLOODPLAIN_BIOME, OWBiomes.LAVENDER_FIELDS_BIOME, OWBiomes.TEMPERATE_PRAIRIE_BIOME, OWBiomes.KARST_SPIRES_BIOME,
                OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME, OWBiomes.ALPINE_FOREST_BIOME, OWBiomes.OASIS_BIOME))
                .filter(biome -> !List.of(excluded).contains(biome)).distinct().sorted(Comparator.comparing(ResourceKey::location)).toList();
        return new SpawnRule(registerKey(name), entity, caves, rarity, weight, chunkOneIn, 1, 1);
    }

    public static final List<SpawnRule> SPAWN_RULES = List.of(
            rule("spawn_boa_1", OWEntityRegistry.BOA, OWSpawnRarity.RARE, 8, 15, 1, 1, Biomes.MANGROVE_SWAMP),
            rule("spawn_boa_2", OWEntityRegistry.BOA, OWSpawnRarity.MODERATE, 2, 2, 1, 1, OWBiomes.CYPRESS_MARSH_BIOME),
            rule("spawn_chameleon_1", OWEntityRegistry.CHAMELEON, OWSpawnRarity.MODERATE, 8, 1, 1, 1, Biomes.JUNGLE),
            rule("spawn_chameleon_2", OWEntityRegistry.CHAMELEON, OWSpawnRarity.MODERATE, 5, 1, 1, 1, Biomes.SPARSE_JUNGLE),
            rule("spawn_cassowary", OWEntityRegistry.CASSOWARY, OWSpawnRarity.MODERATE, 5, 1, 2, 4, Biomes.SPARSE_JUNGLE),
            rule("spawn_condor", OWEntityRegistry.CONDOR, OWSpawnRarity.COMMON, 8, 1, 1, 3, OWBiomes.KARST_SPIRES_BIOME),
            rule("spawn_condor_2", OWEntityRegistry.CONDOR, OWSpawnRarity.MODERATE, 4, 2, 1, 2, OWBiomes.ALPINE_FOREST_BIOME),
            rule("spawn_crocodile_1", OWEntityRegistry.CROCODILE, OWSpawnRarity.RARE, 14, 7, 1, 3, Biomes.SWAMP),
            rule("spawn_crocodile_2", OWEntityRegistry.CROCODILE, OWSpawnRarity.RARE, 2, 4, 1, 3, OWBiomes.CYPRESS_MARSH_BIOME),
            rule("spawn_crocodile_3", OWEntityRegistry.CROCODILE, OWSpawnRarity.RARE, 5, 4, 1, 3, OWBiomes.FLOODPLAIN_BIOME),
            rule("spawn_komodo_dragon", OWEntityRegistry.KOMODO_DRAGON, OWSpawnRarity.MODERATE, 6, 9, 1, 3, OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME),
            rule("spawn_elephant_1", OWEntityRegistry.ELEPHANT, OWSpawnRarity.RARE, 8, 4, 2, 4, Biomes.SAVANNA),
            rule("spawn_elephant_2", OWEntityRegistry.ELEPHANT, OWSpawnRarity.RARE, 7, 3, 2, 4, Biomes.SAVANNA_PLATEAU),
            rule("spawn_fennec_desert", OWEntityRegistry.FENNEC, OWSpawnRarity.VERY_RARE, 1, 17, 1, 1, Biomes.DESERT),
            rule("spawn_fennec_oasis", OWEntityRegistry.FENNEC, OWSpawnRarity.MODERATE, 6, 7, 1, 2, OWBiomes.OASIS_BIOME),
            rule("spawn_giraffe", OWEntityRegistry.GIRAFFE, OWSpawnRarity.MODERATE, 8, 2, 3, 5, OWBiomes.BAOBAB_SAVANNA_BIOME),
            rule("spawn_gorilla", OWEntityRegistry.GORILLA, OWSpawnRarity.MODERATE, 8, 1, 1, 2, Biomes.JUNGLE),
            rule("spawn_hippopotamus", OWEntityRegistry.HIPPOPOTAMUS, OWSpawnRarity.MODERATE, 2, 1, 2, 3, OWBiomes.FLOODPLAIN_BIOME),
            rule("spawn_kangaroo", OWEntityRegistry.KANGAROO, OWSpawnRarity.COMMON, 10, 2, 2, 3, Biomes.BADLANDS),
            rule("spawn_kodiak", OWEntityRegistry.KODIAK, OWSpawnRarity.RARE, 8, 5, 1, 1, OWBiomes.REDWOOD_FOREST_BIOME),
            rule("spawn_kodiak_2", OWEntityRegistry.KODIAK, OWSpawnRarity.RARE, 2, 2, 1, 1, OWBiomes.ALPINE_FOREST_BIOME),
            rule("spawn_lion", OWEntityRegistry.LION, OWSpawnRarity.RARE, 5, 10, 3, 5, OWBiomes.TEMPERATE_PRAIRIE_BIOME),
            rule("spawn_walrus_1", OWEntityRegistry.WALRUS, OWSpawnRarity.MODERATE, 2, 11, 2, 4, Biomes.FROZEN_OCEAN),
            rule("spawn_walrus_2", OWEntityRegistry.WALRUS, OWSpawnRarity.MODERATE, 3, 10, 2, 4, Biomes.DEEP_FROZEN_OCEAN, OWBiomes.ICEBERG_SEA_BIOME),
            rule("spawn_orangutan", OWEntityRegistry.ORANGUTAN, OWSpawnRarity.RARE, 5, 2, 1, 1, OWBiomes.CANOPY_RAINFOREST_BIOME),
            rule("spawn_orca_1", OWEntityRegistry.ORCA, OWSpawnRarity.VERY_RARE, 1, 85, 1, 2, Biomes.DEEP_COLD_OCEAN),
            rule("spawn_orca_2", OWEntityRegistry.ORCA, OWSpawnRarity.VERY_RARE, 1, 17, 1, 2, Biomes.DEEP_FROZEN_OCEAN, OWBiomes.ICEBERG_SEA_BIOME),
            rule("spawn_red_panda_1", OWEntityRegistry.RED_PANDA, OWSpawnRarity.MODERATE, 5, 1, 1, 1, OWBiomes.CANOPY_RAINFOREST_BIOME),
            rule("spawn_red_panda_2", OWEntityRegistry.RED_PANDA, OWSpawnRarity.MODERATE, 8, 1, 1, 1, Biomes.JUNGLE),
            rule("spawn_red_panda_3", OWEntityRegistry.RED_PANDA, OWSpawnRarity.MODERATE, 13, 1, 1, 1, Biomes.BAMBOO_JUNGLE),
            rule("spawn_peacock_1", OWEntityRegistry.PEACOCK, OWSpawnRarity.MODERATE, 11, 4, 1, 3, OWBiomes.LAVENDER_FIELDS_BIOME),
            rule("spawn_peacock_2", OWEntityRegistry.PEACOCK, OWSpawnRarity.RARE, 2, 5, 1, 3, Biomes.CHERRY_GROVE),
            rule("spawn_sloth_1", OWEntityRegistry.SLOTH, OWSpawnRarity.RARE, 4, 1, 1, 1, Biomes.JUNGLE),
            rule("spawn_sloth_2", OWEntityRegistry.SLOTH, OWSpawnRarity.RARE, 5, 2, 1, 1, OWBiomes.CANOPY_RAINFOREST_BIOME),
            rule("spawn_buffalo_1", OWEntityRegistry.BUFFALO, OWSpawnRarity.MODERATE, 4, 1, 3, 5, Biomes.SAVANNA, Biomes.WINDSWEPT_SAVANNA, OWBiomes.BAOBAB_SAVANNA_BIOME),
            rule("spawn_buffalo_2", OWEntityRegistry.BUFFALO, OWSpawnRarity.MODERATE, 5, 1, 3, 5, Biomes.SAVANNA_PLATEAU),
            rule("spawn_buffalo_3", OWEntityRegistry.BUFFALO, OWSpawnRarity.MODERATE, 1, 1, 3, 5, OWBiomes.TEMPERATE_PRAIRIE_BIOME),
            rule("spawn_moose_1", OWEntityRegistry.MOOSE, OWSpawnRarity.MODERATE, 4, 1, 1, 2, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA),
            rule("spawn_moose_2", OWEntityRegistry.MOOSE, OWSpawnRarity.RARE, 2, 1, 1, 2, Biomes.SNOWY_TAIGA),
            rule("spawn_moose_3", OWEntityRegistry.MOOSE, OWSpawnRarity.MODERATE, 4, 2, 1, 2, OWBiomes.ALPINE_FOREST_BIOME),
            rule("spawn_rhinoceros_1", OWEntityRegistry.RHINOCEROS, OWSpawnRarity.MODERATE, 4, 1, 2, 4, Biomes.SAVANNA),
            rule("spawn_rhinoceros_2", OWEntityRegistry.RHINOCEROS, OWSpawnRarity.RARE, 2, 1, 2, 4, OWBiomes.BAOBAB_SAVANNA_BIOME),
            rule("spawn_tarantula_1", OWEntityRegistry.TARANTULA, OWSpawnRarity.RARE, 4, 1, 1, 1, Biomes.JUNGLE),
            rule("spawn_tarantula_2", OWEntityRegistry.TARANTULA, OWSpawnRarity.RARE, 7, 3, 1, 1, Biomes.SPARSE_JUNGLE),
            rule("spawn_tarantula_3", OWEntityRegistry.TARANTULA, OWSpawnRarity.RARE, 6, 1, 1, 1, Biomes.BAMBOO_JUNGLE),
            rule("spawn_tarantula_4", OWEntityRegistry.TARANTULA, OWSpawnRarity.RARE, 10, 4, 1, 1, OWBiomes.CANOPY_RAINFOREST_BIOME),
            rule("spawn_mole_1", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 3, 1, 1, 1, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, OWBiomes.REDWOOD_FOREST_BIOME),
            rule("spawn_mole_2", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 9, 3, 1, 1, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST),
            rule("spawn_mole_3", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 4, 1, 1, 1, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.SAVANNA, Biomes.SWAMP, OWBiomes.BAOBAB_SAVANNA_BIOME),
            rule("spawn_mole_4", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 6, 9, 1, 1, Biomes.MEADOW),
            rule("spawn_mole_5", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 6, 7, 1, 1, Biomes.CHERRY_GROVE),
            rule("spawn_mole_6", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 5, 1, 1, 1, Biomes.SAVANNA_PLATEAU, Biomes.SPARSE_JUNGLE, OWBiomes.CANOPY_RAINFOREST_BIOME),
            rule("spawn_mole_7", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 7, 2, 1, 1, Biomes.WINDSWEPT_SAVANNA),
            rule("spawn_mole_8", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 8, 1, 1, 1, Biomes.JUNGLE),
            rule("spawn_mole_9", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 13, 1, 1, 1, Biomes.BAMBOO_JUNGLE),
            rule("spawn_mole_10", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 11, 4, 1, 1, OWBiomes.LAVENDER_FIELDS_BIOME),
            rule("spawn_mole_11", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 1, 1, 1, 1, OWBiomes.TEMPERATE_PRAIRIE_BIOME),
            rule("spawn_mole_12", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 4, 2, 1, 1, OWBiomes.FLOODPLAIN_BIOME),
            rule("spawn_mole_13", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 12, 3, 1, 1, OWBiomes.KARST_SPIRES_BIOME),
            rule("spawn_mole_14", OWEntityRegistry.MOLE, OWSpawnRarity.MODERATE, 4, 2, 1, 1, OWBiomes.ALPINE_FOREST_BIOME),
            rule("spawn_tiger_1", OWEntityRegistry.TIGER, OWSpawnRarity.RARE, 4, 1, 1, 1, Biomes.JUNGLE),
            rule("spawn_tiger_2", OWEntityRegistry.TIGER, OWSpawnRarity.VERY_RARE, 10, 4, 1, 1, Biomes.BAMBOO_JUNGLE),
            rule("spawn_toucan", OWEntityRegistry.TOUCAN, OWSpawnRarity.MODERATE, 5, 1, 1, 1, OWBiomes.CANOPY_RAINFOREST_BIOME),
            rule("spawn_owl_1", OWEntityRegistry.OWL, OWSpawnRarity.RARE, 2, 1, 1, 1, Biomes.TAIGA, Biomes.SNOWY_TAIGA),
            rule("spawn_owl_2", OWEntityRegistry.OWL, OWSpawnRarity.RARE, 3, 2, 1, 1, Biomes.FOREST),
            rule("spawn_owl_3", OWEntityRegistry.OWL, OWSpawnRarity.RARE, 2, 2, 1, 1, OWBiomes.ALPINE_FOREST_BIOME),
            rule("spawn_vulture_1", OWEntityRegistry.VULTURE, OWSpawnRarity.RARE, 7, 5, 1, 3, Biomes.BADLANDS, Biomes.ERODED_BADLANDS),
            rule("spawn_vulture_2", OWEntityRegistry.VULTURE, OWSpawnRarity.RARE, 10, 7, 1, 3, Biomes.WOODED_BADLANDS),
            rule("spawn_whale", OWEntityRegistry.WHALE, OWSpawnRarity.RARE, 3, 12, 1, 3, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_FROZEN_OCEAN, OWBiomes.ICEBERG_SEA_BIOME),
            rule("spawn_colossal_squid", OWEntityRegistry.COLOSSAL_SQUID, OWSpawnRarity.RARE, 3, 24, 1, 1, OWBiomes.BIOLOGICAL_ABYSS_BIOME, OWBiomes.OIL_ABYSS_BIOME),
            rule("spawn_jellyfish", OWEntityRegistry.JELLYFISH, OWSpawnRarity.COMMON, 6, 3, 3, 6, Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN, Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN, OWBiomes.ICEBERG_SEA_BIOME),
            rule("spawn_oarfish", OWEntityRegistry.OARFISH, OWSpawnRarity.MODERATE, 4, 6, 1, 1, OWBiomes.SCARLET_OCEAN_BIOME),
            rule("spawn_manta", OWEntityRegistry.MANTA, OWSpawnRarity.COMMON, 6, 3, 1, 2, Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN),
            rule("spawn_hammerhead_shark", OWEntityRegistry.HAMMERHEAD_SHARK, OWSpawnRarity.RARE, 3, 12, 1, 1, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_COLD_OCEAN),
            rule("spawn_goblin_shark_1", OWEntityRegistry.GOBLIN_SHARK, OWSpawnRarity.COMMON, 6, 3, 1, 1, OWBiomes.BIOLOGICAL_ABYSS_BIOME),
            rule("spawn_goblin_shark_2", OWEntityRegistry.GOBLIN_SHARK, OWSpawnRarity.RARE, 3, 12, 1, 1, OWBiomes.OIL_ABYSS_BIOME),
            rule("spawn_goblin_shark_3", OWEntityRegistry.GOBLIN_SHARK, OWSpawnRarity.VERY_RARE, 2, 24, 1, 1, OWBiomes.INCANDESCENT_ABYSS_BIOME),
            rule("spawn_anglerfish", OWEntityRegistry.ANGLERFISH, OWSpawnRarity.MODERATE, 5, 3, 1, 2, OWBiomes.BIOLOGICAL_ABYSS_BIOME, OWBiomes.OIL_ABYSS_BIOME, OWBiomes.INCANDESCENT_ABYSS_BIOME),
            rule("spawn_spider_crab", OWEntityRegistry.SPIDER_CRAB, OWSpawnRarity.COMMON, 10, 1, 1, 2, OWBiomes.SCARLET_OCEAN_BIOME),
            rule("spawn_bathynome", OWEntityRegistry.BATHYNOME, OWSpawnRarity.COMMON, 12, 1, 1, 3, OWBiomes.BIOLOGICAL_ABYSS_BIOME, OWBiomes.OIL_ABYSS_BIOME, OWBiomes.INCANDESCENT_ABYSS_BIOME),
            caveRule("spawn_centipede", OWEntityRegistry.CENTIPEDE, OWSpawnRarity.MODERATE, 8, 3),
            rule("spawn_emperor_scorpion_1", OWEntityRegistry.EMPEROR_SCORPION, OWSpawnRarity.COMMON, 10, 1, 1, 1, SCORPION_BIOMES),
            caveRule("spawn_emperor_scorpion_2", OWEntityRegistry.EMPEROR_SCORPION, OWSpawnRarity.RARE, 4, 6, SCORPION_BIOMES));

    public static boolean passesChunkFilter(EntityType<?> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        Holder<Biome> biome = level.getBiome(pos);
        for (SpawnRule rule : SPAWN_RULES) {
            if (rule.entity().get() != type) continue;
            for (ResourceKey<Biome> key : rule.biomes()) {
                if (!biome.is(key)) continue;
                if (rule.chunkOneIn() <= 1) return true;
                ChunkPos chunk = new ChunkPos(pos);
                long salt = rule.modifier().location().toString().hashCode();
                return WorldgenRandom.seedSlimeChunk(chunk.x, chunk.z, level.getLevel().getSeed(), salt).nextInt(rule.chunkOneIn()) == 0;
            }
        }
        return true;
    }

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        var placedFeature = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        context.register(ADD_JADE_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                //HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS), biomes.getOrThrow(Biomes.JUNGLE)),
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(placedFeature.getOrThrow(OWPlacedFeatures.JADE_ORE_PLACED)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_RUBY_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(placedFeature.getOrThrow(OWPlacedFeatures.RUBY_ORE_PLACED)), GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(ADD_TOPAZ_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(placedFeature.getOrThrow(OWPlacedFeatures.TOPAZ_ORE_PLACED), placedFeature.getOrThrow(OWPlacedFeatures.TOPAZ_ORE_MEDIUM_PLACED), placedFeature.getOrThrow(OWPlacedFeatures.TOPAZ_ORE_LARGE_PLACED), placedFeature.getOrThrow(OWPlacedFeatures.TOPAZ_ORE_BURIED_PLACED)), GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(ADD_DEEP_ORES, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(OWPlacedFeatures.DEEP_ORES.stream().map(placedFeature::getOrThrow).toList()), GenerationStep.Decoration.UNDERGROUND_ORES));



        for (SpawnRule rule : SPAWN_RULES) {
            spawnEntity(context, rule);
        }

    }

    private static void spawnEntity(BootstrapContext<BiomeModifier> context, SpawnRule rule) {
        var biomes = context.lookup(Registries.BIOME);
        List<Holder<Biome>> biomeHolders = new ArrayList<>();
        for (ResourceKey<Biome> biomeKey : rule.biomes()) biomeHolders.add(biomes.getOrThrow(biomeKey));
        context.register(rule.modifier(), new BiomeModifiers.AddSpawnsBiomeModifier(
                HolderSet.direct(biomeHolders),
                List.of(new MobSpawnSettings.SpawnerData(rule.entity().get(), rule.weight(), rule.minCount(), rule.maxCount()))));
    }

    private static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
    }
}