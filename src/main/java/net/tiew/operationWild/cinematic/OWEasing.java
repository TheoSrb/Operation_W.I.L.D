package net.tiew.operationWild.cinematic;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.function.DoubleUnaryOperator;

public enum OWEasing implements StringRepresentable {
    SMOOTH(t -> t * t * (3 - 2 * t)),
    LINEAR(t -> t),
    IN(t -> t * t * t),
    OUT(t -> 1 - Math.pow(1 - t, 3)),
    IN_OUT(t -> t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2),
    SOFT_IN(t -> 1 - Math.cos(t * Math.PI / 2)),
    SOFT_OUT(t -> Math.sin(t * Math.PI / 2)),
    EXPO_IN(t -> t <= 0 ? 0 : (Math.pow(2, 10 * t - 10) - 0.0009765625) / 0.9990234375),
    EXPO_OUT(t -> t >= 1 ? 1 : (1 - Math.pow(2, -10 * t)) / 0.9990234375),
    EXPO_IN_OUT(t -> t <= 0 ? 0 : t >= 1 ? 1 : t < 0.5 ? Math.pow(2, 20 * t - 10) / 2 : (2 - Math.pow(2, -20 * t + 10)) / 2),
    OVERSHOOT(t -> 1 + 2.70158 * Math.pow(t - 1, 3) + 1.70158 * Math.pow(t - 1, 2));

    public static final Codec<OWEasing> CODEC = StringRepresentable.fromEnum(OWEasing::values);

    private static final double PROBE = 1.0E-4;

    private final DoubleUnaryOperator function;
    private final String id = name().toLowerCase(Locale.ROOT);

    OWEasing(DoubleUnaryOperator function) {
        this.function = function;
    }

    public double apply(double t) {
        return function.applyAsDouble(Mth.clamp(t, 0.0, 1.0));
    }

    public double startSlope() {
        return (apply(PROBE) - apply(0.0)) / PROBE;
    }

    public double endSlope() {
        return (apply(1.0) - apply(1.0 - PROBE)) / PROBE;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public static double smoother(double t) {
        double c = Mth.clamp(t, 0.0, 1.0);
        return c * c * c * (c * (c * 6 - 15) + 10);
    }
}
