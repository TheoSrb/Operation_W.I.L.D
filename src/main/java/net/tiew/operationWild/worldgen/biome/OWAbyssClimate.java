package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Climate;

public final class OWAbyssClimate {
    public static final Climate.Parameter TEMPERATURE = Climate.Parameter.span(-0.15F, 1.0F);
    public static final Climate.Parameter HUMIDITY = Climate.Parameter.span(-1.0F, 0.7F);
    public static final Climate.Parameter CONTINENTALNESS = Climate.Parameter.span(-1.05F, -0.22F);
    public static final Climate.Parameter DEPTH = Climate.Parameter.span(0.1F, 0.95F);
    public static final int SURFACE_QUART_Y = QuartPos.fromBlock(63);

    private OWAbyssClimate() {
    }

    public static Climate.ParameterPoint point() {
        Climate.Parameter full = Climate.Parameter.span(-1.0F, 1.0F);
        return Climate.parameters(TEMPERATURE, HUMIDITY, CONTINENTALNESS, full, DEPTH, full, 0.0F);
    }

    public static boolean contains(Climate.TargetPoint target) {
        return inside(TEMPERATURE, target.temperature()) && inside(HUMIDITY, target.humidity())
                && inside(CONTINENTALNESS, target.continentalness()) && inside(DEPTH, target.depth());
    }

    private static boolean inside(Climate.Parameter parameter, long value) {
        return value >= parameter.min() && value <= parameter.max();
    }
}
