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
    private static final long LAVENDER_MIN_EROSION = Climate.quantizeCoord(0.05F);
    private static final long LAVENDER_MAX_WEIRDNESS = Climate.quantizeCoord(0.4F);
    private static final long FLAT_WEIRDNESS = Climate.quantizeCoord(0.26666668F);
    private static final long FLOODPLAIN_MIN_EROSION = Climate.quantizeCoord(0.05F);
    private static final long SAVANNA_WET_HUMIDITY = Climate.quantizeCoord(-0.35F);
    private static final long PRAIRIE_MIN_HUMIDITY = Climate.quantizeCoord(-0.16F);
    private static final float KARST_MIN_CONTINENTALNESS = -0.42F;
    private static final float KARST_MIN_HUMIDITY = 0.3F;
    private static final float ARCHIPELAGO_MIN_CONTINENTALNESS = -0.4F;
    private static final float ARCHIPELAGO_MAX_HUMIDITY = 0.3F;
    public OWOverworldRegion(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        //addBiome(mapper, 0.5f, 0.8f, 1.5f, 0.0f, 0.0f, 1.0f, 0.0f, 0.3f, OWBiomes.REDWOOD_FOREST_BIOME);

        Climate.Parameter unreachable = Climate.Parameter.point(UNREACHABLE_CLIMATE);
        this.addBiome(mapper, Climate.parameters(unreachable, unreachable, unreachable, unreachable, unreachable, unreachable, 0f),
                OWBiomes.REDWOOD_FOREST_BIOME);
        this.addBiome(mapper, Climate.parameters(unreachable, unreachable, unreachable, unreachable, unreachable, unreachable, 0f),
                OWBiomes.OASIS_BIOME);
        this.addBiome(mapper, Climate.parameters(unreachable, unreachable, unreachable, unreachable, unreachable, unreachable, 0f),
                OWBiomes.ALPINE_FOREST_BIOME);
        this.addBiome(mapper, Climate.parameters(unreachable, unreachable, unreachable, unreachable, unreachable, unreachable, 0f),
                OWBiomes.SCARLET_OCEAN_BIOME);
        this.addBiome(mapper, Climate.parameters(unreachable, unreachable, unreachable, unreachable, unreachable, unreachable, 0f),
                OWBiomes.ICEBERG_SEA_BIOME);

        ModifiedVanillaOverworldBuilder modifiedVanillaOverworldBuilder = new ModifiedVanillaOverworldBuilder();
        modifiedVanillaOverworldBuilder.replaceBiome(Biomes.JUNGLE, OWBiomes.CANOPY_RAINFOREST_BIOME);
        for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair : new ModifiedVanillaOverworldBuilder().build()) {
            Climate.ParameterPoint point = pair.getFirst();
            if (pair.getSecond() == Biomes.SUNFLOWER_PLAINS && point.erosion().min() >= LAVENDER_MIN_EROSION
                    && point.weirdness().min() >= -LAVENDER_MAX_WEIRDNESS && point.weirdness().max() <= LAVENDER_MAX_WEIRDNESS) {
                modifiedVanillaOverworldBuilder.replaceBiome(point, OWBiomes.LAVENDER_FIELDS_BIOME);
            }
            if (pair.getSecond() == Biomes.PLAINS && isFlat(point) && point.erosion().min() >= FLOODPLAIN_MIN_EROSION) {
                modifiedVanillaOverworldBuilder.replaceBiome(point, OWBiomes.FLOODPLAIN_BIOME);
            }
            if (pair.getSecond() == Biomes.SAVANNA) {
                modifiedVanillaOverworldBuilder.replaceBiome(point, point.humidity().min() >= SAVANNA_WET_HUMIDITY
                        ? OWBiomes.TEMPERATE_PRAIRIE_BIOME : OWBiomes.BAOBAB_SAVANNA_BIOME);
            }
            if (pair.getSecond() == Biomes.SWAMP && isFlat(point)) {
                modifiedVanillaOverworldBuilder.replaceBiome(point, OWBiomes.CYPRESS_MARSH_BIOME);
            }
        }
        for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair : modifiedVanillaOverworldBuilder.build()) {
            if (pair.getSecond() == Biomes.LUKEWARM_OCEAN) {
                this.splitCoastalLagoon(mapper, pair.getFirst(), pair.getSecond());
            } else if (pair.getSecond() == OWBiomes.TEMPERATE_PRAIRIE_BIOME) {
                this.splitPrairie(mapper, pair.getFirst());
            } else if (pair.getSecond() == Biomes.WARM_OCEAN) {
                this.splitArchipelago(mapper, pair.getFirst(), pair.getSecond());
            } else {
                mapper.accept(pair);
            }
        }
        for (OWAbyssClimate.Kind kind : OWAbyssClimate.Kind.values()) {
            if (kind.isGenerated()) this.addBiome(mapper, OWAbyssClimate.point(kind), kind.key());
        }
    }

    private void splitCoastalLagoon(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper, Climate.ParameterPoint point, ResourceKey<Biome> biome) {
        Climate.Parameter continentalness = point.continentalness();
        Climate.Parameter humidity = point.humidity();
        long cMin = Math.max(continentalness.min(), Climate.quantizeCoord(KARST_MIN_CONTINENTALNESS));
        long cMax = continentalness.max();
        long hMin = Math.max(humidity.min(), Climate.quantizeCoord(KARST_MIN_HUMIDITY));
        long hMax = humidity.max();
        if (cMin >= cMax || hMin >= hMax) {
            mapper.accept(Pair.of(point, biome));
            return;
        }
        mapper.accept(Pair.of(with(point, new Climate.Parameter(cMin, cMax), new Climate.Parameter(hMin, hMax)), OWBiomes.KARST_SPIRES_BIOME));
        if (continentalness.min() < cMin) {
            mapper.accept(Pair.of(with(point, new Climate.Parameter(continentalness.min(), cMin), humidity), biome));
        }
        if (humidity.min() < hMin) {
            mapper.accept(Pair.of(with(point, new Climate.Parameter(cMin, cMax), new Climate.Parameter(humidity.min(), hMin)), biome));
        }
    }

    private void splitPrairie(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper, Climate.ParameterPoint point) {
        Climate.Parameter humidity = point.humidity();
        long split = Math.max(humidity.min(), Math.min(humidity.max(), PRAIRIE_MIN_HUMIDITY));
        if (split > humidity.min()) {
            mapper.accept(Pair.of(with(point, point.continentalness(), new Climate.Parameter(humidity.min(), split)), OWBiomes.BAOBAB_SAVANNA_BIOME));
        }
        if (split < humidity.max()) {
            mapper.accept(Pair.of(with(point, point.continentalness(), new Climate.Parameter(split, humidity.max())), OWBiomes.TEMPERATE_PRAIRIE_BIOME));
        }
    }

    private void splitArchipelago(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper, Climate.ParameterPoint point, ResourceKey<Biome> biome) {
        Climate.Parameter continentalness = point.continentalness();
        Climate.Parameter humidity = point.humidity();
        long cMin = Math.max(continentalness.min(), Climate.quantizeCoord(ARCHIPELAGO_MIN_CONTINENTALNESS));
        long cMax = continentalness.max();
        long hMin = humidity.min();
        long hMax = Math.min(humidity.max(), Climate.quantizeCoord(ARCHIPELAGO_MAX_HUMIDITY));
        if (cMin >= cMax || hMin >= hMax) {
            mapper.accept(Pair.of(point, biome));
            return;
        }
        mapper.accept(Pair.of(with(point, new Climate.Parameter(cMin, cMax), new Climate.Parameter(hMin, hMax)), OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME));
        if (continentalness.min() < cMin) {
            mapper.accept(Pair.of(with(point, new Climate.Parameter(continentalness.min(), cMin), humidity), biome));
        }
        if (humidity.max() > hMax) {
            mapper.accept(Pair.of(with(point, new Climate.Parameter(cMin, cMax), new Climate.Parameter(hMax, humidity.max())), biome));
        }
    }

    private static Climate.ParameterPoint with(Climate.ParameterPoint point, Climate.Parameter continentalness, Climate.Parameter humidity) {
        return new Climate.ParameterPoint(point.temperature(), humidity, continentalness, point.erosion(), point.depth(), point.weirdness(), point.offset());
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
