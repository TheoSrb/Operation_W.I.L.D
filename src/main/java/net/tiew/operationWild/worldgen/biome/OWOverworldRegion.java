package net.tiew.operationWild.worldgen.biome;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.ModifiedVanillaOverworldBuilder;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class OWOverworldRegion extends Region {

    private static final float UNREACHABLE_CLIMATE = 10f;
    private static final long FLAT_WEIRDNESS = Climate.quantizeCoord(0.26666668F);
    public OWOverworldRegion(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        //addBiome(mapper, 0.5f, 0.8f, 1.5f, 0.0f, 0.0f, 1.0f, 0.0f, 0.3f, OWBiomes.REDWOOD_FOREST_BIOME);

        Climate.Parameter unreachable = Climate.Parameter.point(UNREACHABLE_CLIMATE);
        this.addBiome(mapper, Climate.parameters(unreachable, unreachable, unreachable, unreachable, unreachable, unreachable, 0f),
                OWBiomes.REDWOOD_FOREST_BIOME);

        this.addModifiedVanillaOverworldBiomes(mapper, modifiedVanillaOverworldBuilder -> {
            // Mine Field : remplace uniquement les variantes froides/gelées — elles apparaissent
            // dans les zones les plus extrêmes de l'océan profond, naturellement éloignées de toute terre.
            // DEEP_OCEAN (tempéré) est exclu car il peut border des biomes terrestres mixtes.
            modifiedVanillaOverworldBuilder.replaceBiome(Biomes.DEEP_COLD_OCEAN, OWBiomes.MINE_FIELD_BIOME);
            modifiedVanillaOverworldBuilder.replaceBiome(Biomes.JUNGLE, OWBiomes.CANOPY_RAINFOREST_BIOME);
            modifiedVanillaOverworldBuilder.replaceBiome(Biomes.SAVANNA, OWBiomes.BAOBAB_SAVANNA_BIOME);
            for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair : new ModifiedVanillaOverworldBuilder().build()) {
                Climate.ParameterPoint point = pair.getFirst();
                if (pair.getSecond() == Biomes.SWAMP && isFlat(point)) {
                    modifiedVanillaOverworldBuilder.replaceBiome(point, OWBiomes.CYPRESS_MARSH_BIOME);
                }
            }
        });
    }

    private static boolean isFlat(Climate.ParameterPoint point) {
        return point.weirdness().min() >= -FLAT_WEIRDNESS && point.weirdness().max() <= FLAT_WEIRDNESS;
    }

    private void addBiome(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper,
                                       float temperature, float humidity, float continentality,
                                       float erosion, float depth, float strangeness,
                                       float offset, float scale, ResourceKey<Biome> biome) {

        this.addBiome(mapper,
                Climate.Parameter.span(temperature - scale, temperature + scale),
                Climate.Parameter.span(humidity - scale, humidity + scale),
                Climate.Parameter.span(continentality - scale, continentality + scale),
                Climate.Parameter.span(erosion - scale, erosion + scale),
                Climate.Parameter.span(depth - scale, depth + scale),
                Climate.Parameter.span(strangeness - scale, strangeness + scale),
                offset,
                biome);
    }
}
