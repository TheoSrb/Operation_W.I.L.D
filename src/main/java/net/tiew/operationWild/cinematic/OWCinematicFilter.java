package net.tiew.operationWild.cinematic;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum OWCinematicFilter implements StringRepresentable {
    NONE(new Look(1f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 0f)),
    CINEMA(new Look(1.08f, 0f, 1.12f, 0f, 0.15f, 0.45f, 0.02f, 0f, 0.1f)),
    BLACK_WHITE(new Look(0f, 0f, 1.25f, 0f, 0f, 0.55f, 0.05f, 0f, 0f)),
    SEPIA(new Look(0.6f, 0.85f, 1.05f, 0.02f, 0f, 0.55f, 0.05f, 0f, 0f)),
    OLD_FILM(new Look(0.15f, 0.6f, 1.3f, 0.02f, 0f, 0.9f, 0.16f, 0.6f, 0f)),
    DREAM(new Look(1.15f, 0f, 0.9f, 0.05f, 0.25f, 0.35f, 0f, 0.35f, 0.9f)),
    WARM(new Look(1.12f, 0f, 1.06f, 0.01f, 0.8f, 0.4f, 0f, 0f, 0.25f)),
    COLD(new Look(0.8f, 0f, 1.1f, -0.01f, -0.8f, 0.5f, 0.02f, 0f, 0f)),
    NIGHTMARE(new Look(0.35f, 0f, 1.45f, -0.05f, 0.3f, 1f, 0.12f, 1.6f, 0f)),
    MEMORY(new Look(0.45f, 0.25f, 0.92f, 0.06f, 0.2f, 0.75f, 0.06f, 0.5f, 0.7f));

    public static final Codec<OWCinematicFilter> CODEC = StringRepresentable.fromEnum(OWCinematicFilter::values);

    private final Look look;
    private final String id = name().toLowerCase(Locale.ROOT);

    OWCinematicFilter(Look look) {
        this.look = look;
    }

    public Look look() {
        return look;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public record Look(float saturation, float sepia, float contrast, float brightness, float warmth, float vignette, float grain,
                       float aberration, float glow) {

        public Look lerp(Look other, float t) {
            if (t <= 0f || this.equals(other)) return this;
            if (t >= 1f) return other;
            return new Look(Mth.lerp(t, saturation, other.saturation), Mth.lerp(t, sepia, other.sepia), Mth.lerp(t, contrast, other.contrast),
                    Mth.lerp(t, brightness, other.brightness), Mth.lerp(t, warmth, other.warmth), Mth.lerp(t, vignette, other.vignette),
                    Mth.lerp(t, grain, other.grain), Mth.lerp(t, aberration, other.aberration), Mth.lerp(t, glow, other.glow));
        }

        public boolean isNeutral() {
            return this.equals(NONE.look);
        }
    }
}
