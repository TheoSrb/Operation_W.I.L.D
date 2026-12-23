package net.tiew.operationWild.cinematic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.Optional;

public record OWCinematicEffect(Type type, int keyframe, float delay, float duration, float strength, float extra, int color,
                                Optional<Component> text, Optional<Component> subtitle, Optional<ResourceLocation> id, Vec3 position) {

    public static final int AT_START = -1;

    public enum Type implements StringRepresentable {
        FLASH, BLACKOUT, SHAKE, TITLE, CAPTION, SOUND, PARTICLES, LIGHTNING, SLOW_MOTION;

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final Codec<OWCinematicEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Type.CODEC.fieldOf("type").forGetter(OWCinematicEffect::type),
            Codec.INT.optionalFieldOf("keyframe", AT_START).forGetter(OWCinematicEffect::keyframe),
            Codec.FLOAT.optionalFieldOf("delay", 0f).forGetter(OWCinematicEffect::delay),
            Codec.FLOAT.optionalFieldOf("duration", 0f).forGetter(OWCinematicEffect::duration),
            Codec.FLOAT.optionalFieldOf("strength", 1f).forGetter(OWCinematicEffect::strength),
            Codec.FLOAT.optionalFieldOf("extra", 1f).forGetter(OWCinematicEffect::extra),
            Codec.INT.optionalFieldOf("color", 0xFFFFFF).forGetter(OWCinematicEffect::color),
            ComponentSerialization.CODEC.optionalFieldOf("text").forGetter(OWCinematicEffect::text),
            ComponentSerialization.CODEC.optionalFieldOf("subtitle").forGetter(OWCinematicEffect::subtitle),
            ResourceLocation.CODEC.optionalFieldOf("id").forGetter(OWCinematicEffect::id),
            Vec3.CODEC.optionalFieldOf("position", Vec3.ZERO).forGetter(OWCinematicEffect::position)
    ).apply(instance, OWCinematicEffect::new));

    public static OWCinematicEffect simple(Type type, float duration, float strength, int color) {
        return new OWCinematicEffect(type, AT_START, 0f, duration, strength, 1f, color, Optional.empty(), Optional.empty(), Optional.empty(), Vec3.ZERO);
    }

    public static final float TITLE_CENTER = 0.44f;
    public static final float TITLE_LOW = 0.68f;

    public static OWCinematicEffect title(Component title, Component subtitle, float duration, float height) {
        return new OWCinematicEffect(Type.TITLE, AT_START, 0f, duration, 1f, height, 0xFFFFFF, Optional.of(title), Optional.ofNullable(subtitle), Optional.empty(), Vec3.ZERO);
    }

    public static OWCinematicEffect caption(Component text, float duration) {
        return new OWCinematicEffect(Type.CAPTION, AT_START, 0f, duration, 1f, 1f, 0xFFFFFF, Optional.of(text), Optional.empty(), Optional.empty(), Vec3.ZERO);
    }

    public static OWCinematicEffect sound(ResourceLocation sound, float volume, float pitch) {
        return new OWCinematicEffect(Type.SOUND, AT_START, 0f, 0f, volume, pitch, 0xFFFFFF, Optional.empty(), Optional.empty(), Optional.of(sound), Vec3.ZERO);
    }

    public static OWCinematicEffect particles(ResourceLocation particle, Vec3 position, int count, float spread) {
        return new OWCinematicEffect(Type.PARTICLES, AT_START, 0f, 0f, count, spread, 0xFFFFFF, Optional.empty(), Optional.empty(), Optional.of(particle), position);
    }

    public static OWCinematicEffect lightning(Vec3 position) {
        return new OWCinematicEffect(Type.LIGHTNING, AT_START, 0f, 0f, 1f, 1f, 0xFFFFFF, Optional.empty(), Optional.empty(), Optional.empty(), position);
    }

    public OWCinematicEffect at(int keyframe, float delay) {
        return new OWCinematicEffect(type, keyframe, delay, duration, strength, extra, color, text, subtitle, id, position);
    }

    public double startTime(OWCinematicPath path) {
        return Math.max(0.0, (keyframe < 0 ? 0.0 : path.keyframeTime(keyframe)) + delay);
    }

    boolean usesPosition() {
        return type == Type.PARTICLES || type == Type.LIGHTNING;
    }

    OWCinematicEffect transformed(Vec3 origin, float yaw) {
        if (!usesPosition()) return this;
        return new OWCinematicEffect(type, keyframe, delay, duration, strength, extra, color, text, subtitle, id, OWCinematic.toWorld(position, origin, yaw));
    }
}
