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
    public static final float OIL_EROSION = 0.0F;
    public static final int SURFACE_QUART_Y = QuartPos.fromBlock(63);
    public static final int FALLBACK_QUART_Y = QuartPos.fromBlock(128);
    public static final int TOP_QUART_Y = QuartPos.fromBlock(-65);
    public static final int DEEP_QUART_Y = QuartPos.fromBlock(-161);
    private static final Climate.Parameter UNREACHED_DEPTH = Climate.Parameter.span(1.9F, 2.0F);
    private static final long OCEAN_EDGE = Climate.quantizeCoord(-0.19F);
    private static final long OIL_EDGE = Climate.quantizeCoord(OIL_EROSION);

    public enum Kind {
        BIOLOGICAL(OWBiomes.BIOLOGICAL_ABYSS_BIOME),
        OIL(OWBiomes.OIL_ABYSS_BIOME),
        MIDNIGHT(OWBiomes.MIDNIGHT_ABYSS_BIOME),
        INCANDESCENT(OWBiomes.INCANDESCENT_ABYSS_BIOME);

        private final ResourceKey<Biome> key;

        Kind(ResourceKey<Biome> key) {
            this.key = key;
        }

        public ResourceKey<Biome> key() {
            return key;
        }

        public boolean isDeep() {
            return this == MIDNIGHT || this == INCANDESCENT;
        }

        public boolean isGenerated() {
            return !isDeep() || this == DEEPEST;
        }
    }

    public static final Kind DEEPEST = Kind.INCANDESCENT;

    private OWAbyssClimate() {
    }

    public static Kind kind(Climate.TargetPoint target, int quartY) {
        if (quartY <= DEEP_QUART_Y) return DEEPEST;
        return target.erosion() < OIL_EDGE ? Kind.OIL : Kind.BIOLOGICAL;
    }

    public static Kind kindOf(Holder<Biome> biome) {
        for (Kind kind : Kind.values()) {
            if (biome.is(kind.key())) return kind;
        }
        return Kind.BIOLOGICAL;
    }

    public static Climate.ParameterPoint point(Kind kind) {
        Climate.Parameter full = Climate.Parameter.span(-1.0F, 1.0F);
        if (kind.isDeep()) return Climate.parameters(TEMPERATURE, HUMIDITY, CONTINENTALNESS, full, UNREACHED_DEPTH, full, 0.0F);
        Climate.Parameter erosion = kind == Kind.OIL ? Climate.Parameter.span(-1.0F, OIL_EROSION) : Climate.Parameter.span(OIL_EROSION, 1.0F);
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
