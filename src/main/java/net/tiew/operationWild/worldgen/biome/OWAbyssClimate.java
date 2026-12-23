package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

public final class OWAbyssClimate {
    public static final Climate.Parameter TEMPERATURE = Climate.Parameter.span(-0.45F, 1.0F);
    public static final Climate.Parameter HUMIDITY = Climate.Parameter.span(-1.0F, 1.0F);
    public static final Climate.Parameter CONTINENTALNESS = Climate.Parameter.span(-1.05F, 0.03F);
    public static final Climate.Parameter DEPTH = Climate.Parameter.span(0.65F, 1.2F);
    public static final float ROCKY_EROSION = -0.22F;
    public static final int SURFACE_QUART_Y = QuartPos.fromBlock(63);
    public static final int FALLBACK_QUART_Y = QuartPos.fromBlock(128);
    public static final int TOP_QUART_Y = QuartPos.fromBlock(-65);
    private static final long OCEAN_EDGE = Climate.quantizeCoord(-0.19F);
    private static final long ROCKY_EDGE = Climate.quantizeCoord(ROCKY_EROSION);

    public enum Kind {
        BIOLOGICAL(OWBiomes.BIOLOGICAL_ABYSS_BIOME),
        ROCKY(OWBiomes.ROCKY_ABYSS_BIOME);

        private final ResourceKey<Biome> key;

        Kind(ResourceKey<Biome> key) {
            this.key = key;
        }

        public ResourceKey<Biome> key() {
            return key;
        }
    }

    private OWAbyssClimate() {
    }

    public static Kind kind(Climate.TargetPoint target) {
        return target.erosion() < ROCKY_EDGE ? Kind.ROCKY : Kind.BIOLOGICAL;
    }

    public static Kind kindOf(Holder<Biome> biome) {
        return biome.is(OWBiomes.ROCKY_ABYSS_BIOME) ? Kind.ROCKY : Kind.BIOLOGICAL;
    }

    public static Climate.ParameterPoint point(Kind kind) {
        Climate.Parameter full = Climate.Parameter.span(-1.0F, 1.0F);
        Climate.Parameter erosion = kind == Kind.ROCKY ? Climate.Parameter.span(-1.0F, ROCKY_EROSION) : Climate.Parameter.span(ROCKY_EROSION, 1.0F);
        return Climate.parameters(TEMPERATURE, HUMIDITY, CONTINENTALNESS, erosion, DEPTH, full, 0.0F);
    }

    public static boolean contains(Climate.TargetPoint target) {
        return inside(TEMPERATURE, target.temperature()) && inside(HUMIDITY, target.humidity())
                && inside(CONTINENTALNESS, target.continentalness()) && target.depth() <= DEPTH.max();
    }

    public static boolean oceanic(Climate.TargetPoint target) {
        return target.continentalness() < OCEAN_EDGE;
    }

    private static boolean inside(Climate.Parameter parameter, long value) {
        return value >= parameter.min() && value <= parameter.max();
    }
}
