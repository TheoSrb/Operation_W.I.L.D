package net.tiew.operationWild.cinematic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record OWKeyframe(Vec3 position, float yaw, float pitch, float roll, Optional<OWLookTarget> lookAt, Timing timing, Lens lens, Sky sky) {

    public record Timing(float seconds, float speed, OWEasing easing, boolean cut, float cutFade) {

        public static final Timing START = new Timing(0f, 0f, OWEasing.SMOOTH, false, 0f);

        public static final MapCodec<Timing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.FLOAT.optionalFieldOf("seconds", 0f).forGetter(Timing::seconds),
                Codec.FLOAT.optionalFieldOf("speed", 0f).forGetter(Timing::speed),
                OWEasing.CODEC.optionalFieldOf("easing", OWEasing.SMOOTH).forGetter(Timing::easing),
                Codec.BOOL.optionalFieldOf("cut", false).forGetter(Timing::cut),
                Codec.FLOAT.optionalFieldOf("cut_fade", 0f).forGetter(Timing::cutFade)
        ).apply(instance, Timing::new));
    }

    public record Lens(Optional<Float> fov, Optional<OWCinematicFilter> filter, Optional<Float> blur, Optional<Float> focus, Optional<Float> shake) {

        public static final Lens INHERIT = new Lens(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        public static final MapCodec<Lens> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.FLOAT.optionalFieldOf("fov").forGetter(Lens::fov),
                OWCinematicFilter.CODEC.optionalFieldOf("filter").forGetter(Lens::filter),
                Codec.FLOAT.optionalFieldOf("blur").forGetter(Lens::blur),
                Codec.FLOAT.optionalFieldOf("focus").forGetter(Lens::focus),
                Codec.FLOAT.optionalFieldOf("shake").forGetter(Lens::shake)
        ).apply(instance, Lens::new));
    }

    public record Sky(Optional<Float> dayTime, Optional<Float> rain) {

        public static final Sky INHERIT = new Sky(Optional.empty(), Optional.empty());

        public static final MapCodec<Sky> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.FLOAT.optionalFieldOf("day_time").forGetter(Sky::dayTime),
                Codec.FLOAT.optionalFieldOf("rain").forGetter(Sky::rain)
        ).apply(instance, Sky::new));
    }

    public static final Codec<OWKeyframe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Vec3.CODEC.fieldOf("position").forGetter(OWKeyframe::position),
            Codec.FLOAT.optionalFieldOf("yaw", 0f).forGetter(OWKeyframe::yaw),
            Codec.FLOAT.optionalFieldOf("pitch", 0f).forGetter(OWKeyframe::pitch),
            Codec.FLOAT.optionalFieldOf("roll", 0f).forGetter(OWKeyframe::roll),
            OWLookTarget.CODEC.optionalFieldOf("look_at").forGetter(OWKeyframe::lookAt),
            Timing.CODEC.forGetter(OWKeyframe::timing),
            Lens.CODEC.forGetter(OWKeyframe::lens),
            Sky.CODEC.forGetter(OWKeyframe::sky)
    ).apply(instance, OWKeyframe::new));

    public static OWKeyframe of(Vec3 position, float yaw, float pitch) {
        return new OWKeyframe(position, yaw, pitch, 0f, Optional.empty(), Timing.START, Lens.INHERIT, Sky.INHERIT);
    }

    public OWKeyframe withPose(Vec3 position, float yaw, float pitch) {
        return new OWKeyframe(position, yaw, pitch, roll, lookAt, timing, lens, sky);
    }

    public OWKeyframe withRoll(float roll) {
        return new OWKeyframe(position, yaw, pitch, roll, lookAt, timing, lens, sky);
    }

    public OWKeyframe withLookAt(OWLookTarget target) {
        return new OWKeyframe(position, yaw, pitch, roll, Optional.ofNullable(target), timing, lens, sky);
    }

    public OWKeyframe withTiming(Timing timing) {
        return new OWKeyframe(position, yaw, pitch, roll, lookAt, timing, lens, sky);
    }

    public OWKeyframe withSeconds(float seconds) {
        return withTiming(new Timing(seconds, 0f, timing.easing, timing.cut, timing.cutFade));
    }

    public OWKeyframe withSpeed(float speed) {
        return withTiming(new Timing(timing.seconds, speed, timing.easing, timing.cut, timing.cutFade));
    }

    public OWKeyframe withEasing(OWEasing easing) {
        return withTiming(new Timing(timing.seconds, timing.speed, easing, timing.cut, timing.cutFade));
    }

    public OWKeyframe withCut(boolean cut, float fade) {
        return withTiming(new Timing(cut ? 0f : timing.seconds, cut ? 0f : timing.speed, timing.easing, cut, fade));
    }

    public OWKeyframe withFov(float fov) {
        return withLens(new Lens(Optional.of(fov), lens.filter, lens.blur, lens.focus, lens.shake));
    }

    public OWKeyframe withFilter(OWCinematicFilter filter) {
        return withLens(new Lens(lens.fov, Optional.of(filter), lens.blur, lens.focus, lens.shake));
    }

    public OWKeyframe withBlur(float blur) {
        return withLens(new Lens(lens.fov, lens.filter, Optional.of(blur), lens.focus, lens.shake));
    }

    public OWKeyframe withFocus(float focus) {
        return withLens(new Lens(lens.fov, lens.filter, lens.blur, Optional.of(focus), lens.shake));
    }

    public OWKeyframe withShake(float shake) {
        return withLens(new Lens(lens.fov, lens.filter, lens.blur, lens.focus, Optional.of(shake)));
    }

    public OWKeyframe withLens(Lens lens) {
        return new OWKeyframe(position, yaw, pitch, roll, lookAt, timing, lens, sky);
    }

    public OWKeyframe withDayTime(float dayTime) {
        return new OWKeyframe(position, yaw, pitch, roll, lookAt, timing, lens, new Sky(Optional.of(dayTime), sky.rain));
    }

    public OWKeyframe withRain(float rain) {
        return new OWKeyframe(position, yaw, pitch, roll, lookAt, timing, lens, new Sky(sky.dayTime, Optional.of(rain)));
    }

    OWKeyframe transformed(Vec3 origin, float yawOffset) {
        return new OWKeyframe(OWCinematic.toWorld(position, origin, yawOffset), yaw + yawOffset, pitch, roll,
                lookAt.map(target -> target.transformed(origin, yawOffset)), timing, lens, sky);
    }
}
