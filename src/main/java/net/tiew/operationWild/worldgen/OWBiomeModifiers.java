package net.tiew.operationWild.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class OWBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_DEEP_TRENCH_TO_OCEAN = registerKey("add_deep_trench_to_ocean");
    public static final ResourceKey<BiomeModifier> ADD_JADE_ORE = registerKey("add_jade_ore");
    public static final ResourceKey<BiomeModifier> ADD_RUBY_ORE = registerKey("add_ruby_ore");

    public static final ResourceKey<BiomeModifier> ADD_SAVAGE_BERRY_BUSH = registerKey("add_savage_berry_bush");

    public static final ResourceKey<BiomeModifier> SPAWN_TIGER = registerKey("spawn_tiger");
    public static final ResourceKey<BiomeModifier> SPAWN_BOA = registerKey("spawn_boa");
    public static final ResourceKey<BiomeModifier> SPAWN_PEACOCK = registerKey("spawn_peacock");
    public static final ResourceKey<BiomeModifier> SPAWN_PEACOCK_MEADOW = registerKey("spawn_peacock_meadow");
    public static final ResourceKey<BiomeModifier> SPAWN_JELLYFISH = registerKey("spawn_jellyfish");
    public static final ResourceKey<BiomeModifier> SPAWN_KODIAK = registerKey("spawn_kodiak");
    public static final ResourceKey<BiomeModifier> SPAWN_CROCODILE = registerKey("spawn_crocodile");
    public static final ResourceKey<BiomeModifier> SPAWN_KANGAROO = registerKey("spawn_kangaroo");
    public static final ResourceKey<BiomeModifier> SPAWN_ELEPHANT = registerKey("spawn_elephant");
    public static final ResourceKey<BiomeModifier> SPAWN_GORILLA = registerKey("spawn_gorilla");
    public static final ResourceKey<BiomeModifier> SPAWN_GORILLA_SPARSE = registerKey("spawn_gorilla_sparse");
    public static final ResourceKey<BiomeModifier> SPAWN_RED_PANDA = registerKey("spawn_red_panda");
    public static final ResourceKey<BiomeModifier> SPAWN_CHAMELEON = registerKey("spawn_chameleon");
    public static final ResourceKey<BiomeModifier> SPAWN_TARANTULA = registerKey("spawn_tarantula");
    public static final ResourceKey<BiomeModifier> SPAWN_ORCA = registerKey("spawn_orca");
    public static final ResourceKey<BiomeModifier> SPAWN_HIPPOPOTAMUS = registerKey("spawn_hippopotamus");
    public static final ResourceKey<BiomeModifier> SPAWN_CONDOR = registerKey("spawn_condor");
    public static final ResourceKey<BiomeModifier> SPAWN_GIRAFFE = registerKey("spawn_giraffe");
    public static final ResourceKey<BiomeModifier> SPAWN_WHALE = registerKey("spawn_whale");

    public static final ArrayList<ResourceKey<Biome>> TIGER_BIOMES = new ArrayList<>(
            List.of(Biomes.BAMBOO_JUNGLE, Biomes.JUNGLE)
    );

    public static final ArrayList<ResourceKey<Biome>> BOA_BIOMES = new ArrayList<>(
            List.of(Biomes.JUNGLE, Biomes.MANGROVE_SWAMP, Biomes.SWAMP)
    );

    public static final ArrayList<ResourceKey<Biome>> PEACOCK_BIOMES = new ArrayList<>(
            List.of(Biomes.FLOWER_FOREST)
    );

    public static final ArrayList<ResourceKey<Biome>> PEACOCK_MEADOW_BIOMES = new ArrayList<>(
            List.of(Biomes.MEADOW, Biomes.CHERRY_GROVE)
    );

    public static final ArrayList<ResourceKey<Biome>> GIRAFFE_BIOMES = new ArrayList<>(
            List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU)
    );

    public static final ArrayList<ResourceKey<Biome>> CONDOR_BIOMES = new ArrayList<>(
            List.of(Biomes.JAGGED_PEAKS, Biomes.STONY_PEAKS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.MEADOW)
    );

    public static final ArrayList<ResourceKey<Biome>> JELLYFISH_BIOMES = new ArrayList<>(
            List.of(Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_FROZEN_OCEAN)
    );

    public static final ArrayList<ResourceKey<Biome>> KODIAK_BIOMES = new ArrayList<>(
            List.of(OWBiomes.REDWOOD_FOREST_BIOME)
    );

    public static final ArrayList<ResourceKey<Biome>> CROCODILE_BIOMES = new ArrayList<>(
            List.of(Biomes.SWAMP)
    );

    public static final ArrayList<ResourceKey<Biome>> KANGAROO_BIOMES = new ArrayList<>(
            List.of(Biomes.WOODED_BADLANDS)
    );

    public static final ArrayList<ResourceKey<Biome>> ELEPHANT_BIOMES = new ArrayList<>(
            List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU)
    );

    public static final ArrayList<ResourceKey<Biome>> GORILLA_BIOMES = new ArrayList<>(
            List.of(Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE)
    );

    public static final ArrayList<ResourceKey<Biome>> GORILLA_SPARSE_BIOMES = new ArrayList<>(
            List.of(Biomes.SPARSE_JUNGLE)
    );

    public static final ArrayList<ResourceKey<Biome>> RED_PANDA_BIOMES = new ArrayList<>(
            List.of(Biomes.BAMBOO_JUNGLE)
    );

    public static final ArrayList<ResourceKey<Biome>> CHAMELEON_BIOMES = new ArrayList<>(
            List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE)
    );
    public static final ArrayList<ResourceKey<Biome>> TARANTULA_BIOMES = new ArrayList<>(
            List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE)
    );

    public static final ArrayList<ResourceKey<Biome>> ORCA_BIOMES = new ArrayList<>(
            List.of(Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_FROZEN_OCEAN)
    );

    public static final ArrayList<ResourceKey<Biome>> WHALE_BIOMES = new ArrayList<>(
            List.of(Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN,
                    Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN)
    );

    public static final ArrayList<ResourceKey<Biome>> HIPPOPOTAMUS_BIOMES = new ArrayList<>(
            List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU)
    );

    public record SpawnRule(ResourceKey<BiomeModifier> modifier,
                           Supplier<? extends EntityType<?>> entity,
                           ArrayList<ResourceKey<Biome>> biomes,
                           int weight,
                           int minCount,
                           int maxCount,
                           int chunkOneIn) {

        public SpawnRule(ResourceKey<BiomeModifier> modifier, Supplier<? extends EntityType<?>> entity,
                         ArrayList<ResourceKey<Biome>> biomes, int weight, int minCount, int maxCount) {
            this(modifier, entity, biomes, weight, minCount, maxCount, 1);
        }
    }

    public static final List<SpawnRule> SPAWN_RULES = List.of(
            new SpawnRule(SPAWN_TIGER, OWEntityRegistry.TIGER, TIGER_BIOMES, 30, 1, 1),
            new SpawnRule(SPAWN_KODIAK, OWEntityRegistry.KODIAK, KODIAK_BIOMES, 35, 1, 1),
            new SpawnRule(SPAWN_CROCODILE, OWEntityRegistry.CROCODILE, CROCODILE_BIOMES, 14, 1, 3),
            new SpawnRule(SPAWN_BOA, OWEntityRegistry.BOA, BOA_BIOMES, 25, 1, 2),
            new SpawnRule(SPAWN_KANGAROO, OWEntityRegistry.KANGAROO, KANGAROO_BIOMES, 4, 2, 5),
            new SpawnRule(SPAWN_ELEPHANT, OWEntityRegistry.ELEPHANT, ELEPHANT_BIOMES, 8, 2, 5),
            new SpawnRule(SPAWN_GORILLA, OWEntityRegistry.GORILLA, GORILLA_BIOMES, 18, 1, 1),
            new SpawnRule(SPAWN_GORILLA_SPARSE, OWEntityRegistry.GORILLA, GORILLA_SPARSE_BIOMES, 22, 1, 2),
            new SpawnRule(SPAWN_RED_PANDA, OWEntityRegistry.RED_PANDA, RED_PANDA_BIOMES, 100, 1, 1),
            new SpawnRule(SPAWN_CHAMELEON, OWEntityRegistry.CHAMELEON, CHAMELEON_BIOMES, 25, 1, 1),
            new SpawnRule(SPAWN_TARANTULA, OWEntityRegistry.TARANTULA, TARANTULA_BIOMES, 20, 1, 2),
            new SpawnRule(SPAWN_ORCA, OWEntityRegistry.ORCA, ORCA_BIOMES, 10, 1, 3, OrcaEntity.SPAWN_CHUNK_ONE_IN),
            new SpawnRule(SPAWN_HIPPOPOTAMUS, OWEntityRegistry.HIPPOPOTAMUS, HIPPOPOTAMUS_BIOMES, 30, 2, 4),
            new SpawnRule(SPAWN_PEACOCK, OWEntityRegistry.PEACOCK, PEACOCK_BIOMES, 10, 2, 4),
            new SpawnRule(SPAWN_PEACOCK_MEADOW, OWEntityRegistry.PEACOCK, PEACOCK_MEADOW_BIOMES, 2, 2, 4),
            new SpawnRule(SPAWN_CONDOR, OWEntityRegistry.CONDOR, CONDOR_BIOMES, 12, 1, 2),
            new SpawnRule(SPAWN_GIRAFFE, OWEntityRegistry.GIRAFFE, GIRAFFE_BIOMES, 20, 2, 4),
            new SpawnRule(SPAWN_WHALE, OWEntityRegistry.WHALE, WHALE_BIOMES, 3, 1, 1, net.tiew.operationWild.entity.animals.aquatic.WhaleEntity.SPAWN_CHUNK_ONE_IN));

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        var placedFeature = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        // Le DEEP_COLD_OCEAN adjacent au Mine Field doit aussi creuser pour éviter les coutures de chunk
        context.register(ADD_DEEP_TRENCH_TO_OCEAN, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.DEEP_COLD_OCEAN)),
                HolderSet.direct(placedFeature.getOrThrow(OWPlacedFeatures.DEEP_TRENCH_PLACED)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        context.register(ADD_JADE_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                //HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS), biomes.getOrThrow(Biomes.JUNGLE)),
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(placedFeature.getOrThrow(OWPlacedFeatures.JADE_ORE_PLACED)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_RUBY_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(placedFeature.getOrThrow(OWPlacedFeatures.RUBY_ORE_PLACED)), GenerationStep.Decoration.UNDERGROUND_ORES));



        for (SpawnRule rule : SPAWN_RULES) {
            spawnEntity(context, rule.modifier(), rule.biomes(), rule.entity(), rule.weight(), rule.minCount(), rule.maxCount());
        }



        context.register(ADD_SAVAGE_BERRY_BUSH, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SPARSE_JUNGLE), biomes.getOrThrow(Biomes.FOREST)),
                HolderSet.direct(placedFeature.getOrThrow(OWPlacedFeatures.SAVAGE_BERRY_BUSH_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
    }

    public static void spawnEntity(BootstrapContext<BiomeModifier> context, ResourceKey<BiomeModifier> SPAWN_ENTITY, ArrayList<ResourceKey<Biome>> ENTITY_BIOMES, Supplier<? extends EntityType<?>> entitySupplier, int weight, int minCount, int maxCount) {
        var biomes = context.lookup(Registries.BIOME);
        List<Holder<Biome>> biomeHolders = new ArrayList<>();
        for (ResourceKey<Biome> biomeKey : ENTITY_BIOMES) biomeHolders.add(biomes.getOrThrow(biomeKey));
        context.register(SPAWN_ENTITY, new BiomeModifiers.AddSpawnsBiomeModifier(
                HolderSet.direct(biomeHolders),
                List.of(new MobSpawnSettings.SpawnerData(entitySupplier.get(), weight, minCount, maxCount))));
    }

    private static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
    }
}