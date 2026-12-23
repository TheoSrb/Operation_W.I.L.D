package net.tiew.operationWild.cinematic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public record OWCinematic(String name, List<OWKeyframe> keyframes, List<OWCinematicEffect> effects, Settings settings, Optional<UUID> attachedTo,
                          List<Trigger> triggers) {

    public record Trigger(int keyframe, float delay, Consumer<ServerPlayer> action) {
        double time(OWCinematicPath path) {
            return Math.max(0.0, (keyframe < 0 ? 0.0 : path.keyframeTime(keyframe)) + delay);
        }
    }

    public record Settings(boolean relative, boolean loop, float speed, float fadeIn, float fadeOut, float flyIn, float flyOut, boolean letterbox,
                           boolean hideHud, boolean hidePlayer, boolean lockPlayer, boolean protectPlayer, boolean skippable, float handheld, boolean avoidWalls) {

        public static final Settings DEFAULT = new Settings(false, false, 1f, 0.6f, 0.6f, 0f, 0f, true, true, false, true, true, true, 0f, false);

        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("relative", DEFAULT.relative).forGetter(Settings::relative),
                Codec.BOOL.optionalFieldOf("loop", DEFAULT.loop).forGetter(Settings::loop),
                Codec.FLOAT.optionalFieldOf("speed", DEFAULT.speed).forGetter(Settings::speed),
                Codec.FLOAT.optionalFieldOf("fade_in", DEFAULT.fadeIn).forGetter(Settings::fadeIn),
                Codec.FLOAT.optionalFieldOf("fade_out", DEFAULT.fadeOut).forGetter(Settings::fadeOut),
                Codec.FLOAT.optionalFieldOf("fly_in", DEFAULT.flyIn).forGetter(Settings::flyIn),
                Codec.FLOAT.optionalFieldOf("fly_out", DEFAULT.flyOut).forGetter(Settings::flyOut),
                Codec.BOOL.optionalFieldOf("letterbox", DEFAULT.letterbox).forGetter(Settings::letterbox),
                Codec.BOOL.optionalFieldOf("hide_hud", DEFAULT.hideHud).forGetter(Settings::hideHud),
                Codec.BOOL.optionalFieldOf("hide_player", DEFAULT.hidePlayer).forGetter(Settings::hidePlayer),
                Codec.BOOL.optionalFieldOf("lock_player", DEFAULT.lockPlayer).forGetter(Settings::lockPlayer),
                Codec.BOOL.optionalFieldOf("protect_player", DEFAULT.protectPlayer).forGetter(Settings::protectPlayer),
                Codec.BOOL.optionalFieldOf("skippable", DEFAULT.skippable).forGetter(Settings::skippable),
                Codec.FLOAT.optionalFieldOf("handheld", DEFAULT.handheld).forGetter(Settings::handheld),
                Codec.BOOL.optionalFieldOf("avoid_walls", DEFAULT.avoidWalls).forGetter(Settings::avoidWalls)
        ).apply(instance, Settings::new));

        public Settings withRelative(boolean value) {
            return new Settings(value, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withLoop(boolean value) {
            return new Settings(relative, value, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withSpeed(float value) {
            return new Settings(relative, loop, Math.max(0.01f, value), fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withStart(float fade, float fly) {
            return new Settings(relative, loop, speed, fade, fadeOut, fly, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withEnd(float fade, float fly) {
            return new Settings(relative, loop, speed, fadeIn, fade, flyIn, fly, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withLetterbox(boolean value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, value, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withHideHud(boolean value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, value, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withHidePlayer(boolean value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, value, lockPlayer, protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withLockPlayer(boolean value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, value, value && protectPlayer, skippable, handheld, avoidWalls);
        }

        public Settings withProtectPlayer(boolean value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, value, skippable, handheld, avoidWalls);
        }

        public Settings withSkippable(boolean value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, value, handheld, avoidWalls);
        }

        public Settings withAvoidWalls(boolean value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, handheld, value);
        }

        public Settings withHandheld(float value) {
            return new Settings(relative, loop, speed, fadeIn, fadeOut, flyIn, flyOut, letterbox, hideHud, hidePlayer, lockPlayer, protectPlayer, skippable, value, avoidWalls);
        }
    }

    public static final Codec<OWCinematic> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("name").forGetter(OWCinematic::name),
            OWKeyframe.CODEC.listOf().fieldOf("keyframes").forGetter(OWCinematic::keyframes),
            OWCinematicEffect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(OWCinematic::effects),
            Settings.CODEC.optionalFieldOf("settings", Settings.DEFAULT).forGetter(OWCinematic::settings),
            UUIDUtil.STRING_CODEC.optionalFieldOf("attached_to").forGetter(OWCinematic::attachedTo)
    ).apply(instance, (name, keyframes, effects, settings, attached) -> new OWCinematic(name, keyframes, effects, settings, attached, List.of())));

    public OWCinematic {
        keyframes = List.copyOf(keyframes);
        effects = List.copyOf(effects);
        triggers = List.copyOf(triggers);
    }

    public static Builder create(String name) {
        return new Builder(name);
    }

    public OWCinematicPath path(OWCinematicPath.Defaults defaults) {
        return new OWCinematicPath(keyframes, settings.loop(), defaults);
    }

    public OWCinematic at(Vec3 origin, float yaw) {
        return new OWCinematic(name, keyframes.stream().map(keyframe -> keyframe.transformed(origin, yaw)).toList(),
                effects.stream().map(effect -> effect.transformed(origin, yaw)).toList(), settings.withRelative(false), attachedTo, triggers);
    }

    public OWCinematic attachedTo(Entity entity) {
        OWCinematic placed = at(Vec3.ZERO, entity.getYRot());
        return new OWCinematic(name, placed.keyframes, placed.effects, placed.settings, Optional.of(entity.getUUID()), triggers);
    }

    static Vec3 toWorld(Vec3 local, Vec3 origin, float yaw) {
        return turned(local, yaw).add(origin);
    }

    public static Vec3 toLocal(Vec3 world, Vec3 origin, float yaw) {
        return turned(world.subtract(origin), -yaw);
    }

    private static Vec3 turned(Vec3 vector, float yaw) {
        double cos = Math.cos(Math.toRadians(yaw));
        double sin = Math.sin(Math.toRadians(yaw));
        return new Vec3(vector.x * cos - vector.z * sin, vector.y, vector.z * cos + vector.x * sin);
    }

    public static final class Builder {
        private final String name;
        private final List<OWKeyframe> keyframes = new ArrayList<>();
        private final List<OWCinematicEffect> effects = new ArrayList<>();
        private final List<Trigger> triggers = new ArrayList<>();
        private Settings settings = Settings.DEFAULT;
        private float delay;

        private Builder(String name) {
            this.name = name;
        }

        public Builder from(double x, double y, double z) {
            return add(OWKeyframe.of(new Vec3(x, y, z), 0f, 0f));
        }

        public Builder from(double x, double y, double z, float yaw, float pitch) {
            return add(OWKeyframe.of(new Vec3(x, y, z), yaw, pitch));
        }

        public Builder to(double seconds, double x, double y, double z) {
            OWKeyframe last = last();
            return add(last.withPose(new Vec3(x, y, z), last.yaw(), last.pitch()).withTiming(OWKeyframe.Timing.START)
                    .withLens(OWKeyframe.Lens.INHERIT).withSeconds((float) seconds));
        }

        public Builder to(double seconds, double x, double y, double z, float yaw, float pitch) {
            return to(seconds, x, y, z).edit(keyframe -> keyframe.withPose(keyframe.position(), yaw, pitch).withLookAt(null));
        }

        public Builder hold(double seconds) {
            Vec3 position = last().position();
            return to(seconds, position.x, position.y, position.z);
        }

        public Builder cut(double x, double y, double z) {
            return to(0, x, y, z).edit(keyframe -> keyframe.withCut(true, 0f));
        }

        public Builder cut(double x, double y, double z, float yaw, float pitch) {
            return to(0, x, y, z, yaw, pitch).edit(keyframe -> keyframe.withCut(true, 0f));
        }

        public Builder throughBlack(double seconds) {
            return edit(keyframe -> keyframe.withCut(true, (float) seconds));
        }

        public Builder look(float yaw, float pitch) {
            return edit(keyframe -> keyframe.withPose(keyframe.position(), yaw, pitch).withLookAt(null));
        }

        public Builder lookAt(double x, double y, double z) {
            return edit(keyframe -> keyframe.withLookAt(OWLookTarget.point(new Vec3(x, y, z))));
        }

        public Builder lookAt(Entity entity) {
            return edit(keyframe -> keyframe.withLookAt(OWLookTarget.entity(entity.getUUID())));
        }

        public Builder lookAtPlayer() {
            return edit(keyframe -> keyframe.withLookAt(OWLookTarget.viewer()));
        }

        public Builder atSpeed(double blocksPerSecond) {
            return edit(keyframe -> keyframe.withSpeed((float) blocksPerSecond));
        }

        public Builder ease(OWEasing easing) {
            return edit(keyframe -> keyframe.withEasing(easing));
        }

        public Builder fov(double fov) {
            return edit(keyframe -> keyframe.withFov((float) fov));
        }

        public Builder roll(double degrees) {
            return edit(keyframe -> keyframe.withRoll((float) degrees));
        }

        public Builder filter(OWCinematicFilter filter) {
            return edit(keyframe -> keyframe.withFilter(filter));
        }

        public Builder blur(double strength) {
            return edit(keyframe -> keyframe.withBlur((float) strength));
        }

        public Builder focus(double distance) {
            return edit(keyframe -> keyframe.withFocus((float) distance));
        }

        public Builder tremble(double strength) {
            return edit(keyframe -> keyframe.withShake((float) strength));
        }

        public Builder dayTime(double ticks) {
            return edit(keyframe -> keyframe.withDayTime((float) ticks));
        }

        public Builder rain(double level) {
            return edit(keyframe -> keyframe.withRain((float) level));
        }

        public Builder after(double seconds) {
            this.delay = (float) seconds;
            return this;
        }

        public Builder flash(double seconds) {
            return flash(seconds, 0xFFFFFF);
        }

        public Builder flash(double seconds, int color) {
            return effect(OWCinematicEffect.simple(OWCinematicEffect.Type.FLASH, (float) seconds, 1f, color));
        }

        public Builder blackout(double seconds) {
            return effect(OWCinematicEffect.simple(OWCinematicEffect.Type.BLACKOUT, (float) seconds, 1f, 0x000000));
        }

        public Builder shake(double strength, double seconds) {
            return effect(OWCinematicEffect.simple(OWCinematicEffect.Type.SHAKE, (float) seconds, (float) strength, 0xFFFFFF));
        }

        public Builder slowMotion(double factor, double seconds) {
            return effect(OWCinematicEffect.simple(OWCinematicEffect.Type.SLOW_MOTION, (float) seconds, (float) factor, 0xFFFFFF));
        }

        public Builder freezeWorld(double seconds) {
            return slowMotion(0, seconds);
        }

        public Builder title(String title, String subtitle, double seconds) {
            return title(Component.translatable(title), subtitle == null || subtitle.isEmpty() ? null : Component.translatable(subtitle), seconds);
        }

        public Builder title(Component title, Component subtitle, double seconds) {
            return effect(OWCinematicEffect.title(title, subtitle, (float) seconds, OWCinematicEffect.TITLE_CENTER));
        }

        public Builder lowTitle(String title, String subtitle, double seconds) {
            return lowTitle(Component.translatable(title), subtitle == null || subtitle.isEmpty() ? null : Component.translatable(subtitle), seconds);
        }

        public Builder lowTitle(Component title, Component subtitle, double seconds) {
            return effect(OWCinematicEffect.title(title, subtitle, (float) seconds, OWCinematicEffect.TITLE_LOW));
        }

        public Builder caption(String text, double seconds) {
            return caption(Component.translatable(text), seconds);
        }

        public Builder caption(Component text, double seconds) {
            return effect(OWCinematicEffect.caption(text, (float) seconds));
        }

        public Builder sound(Holder<SoundEvent> sound, double volume, double pitch) {
            return sound(sound.value(), volume, pitch);
        }

        public Builder sound(SoundEvent sound, double volume, double pitch) {
            return sound(sound.getLocation(), volume, pitch);
        }

        public Builder sound(ResourceLocation sound, double volume, double pitch) {
            return effect(OWCinematicEffect.sound(sound, (float) volume, (float) pitch));
        }

        public Builder particles(ParticleType<?> particle, double x, double y, double z, int count, double spread) {
            return effect(OWCinematicEffect.particles(BuiltInRegistries.PARTICLE_TYPE.getKey(particle), new Vec3(x, y, z), count, (float) spread));
        }

        public Builder lightning(double x, double y, double z) {
            return effect(OWCinematicEffect.lightning(new Vec3(x, y, z)));
        }

        public Builder run(Consumer<ServerPlayer> action) {
            triggers.add(new Trigger(keyframes.size() - 1, takeDelay(), action));
            return this;
        }

        public Builder relative() {
            return settings(current -> current.withRelative(true));
        }

        public Builder loop() {
            return settings(current -> current.withLoop(true));
        }

        public Builder speed(double factor) {
            return settings(current -> current.withSpeed((float) factor));
        }

        public Builder fadeIn(double seconds) {
            return settings(current -> current.withStart((float) seconds, 0f));
        }

        public Builder fadeOut(double seconds) {
            return settings(current -> current.withEnd((float) seconds, 0f));
        }

        public Builder flyFromPlayer(double seconds) {
            return settings(current -> current.withStart(0f, (float) seconds));
        }

        public Builder flyBackToPlayer(double seconds) {
            return settings(current -> current.withEnd(0f, (float) seconds));
        }

        public Builder handheld(double strength) {
            return settings(current -> current.withHandheld((float) strength));
        }

        public Builder avoidWalls() {
            return settings(current -> current.withAvoidWalls(true));
        }

        public Builder bars(boolean visible) {
            return settings(current -> current.withLetterbox(visible));
        }

        public Builder showHud() {
            return settings(current -> current.withHideHud(false));
        }

        public Builder hidePlayer() {
            return settings(current -> current.withHidePlayer(true));
        }

        public Builder freePlayer() {
            return settings(current -> current.withLockPlayer(false));
        }

        public Builder vulnerablePlayer() {
            return settings(current -> current.withProtectPlayer(false));
        }

        public Builder unskippable() {
            return settings(current -> current.withSkippable(false));
        }

        public Builder settings(UnaryOperator<Settings> change) {
            this.settings = change.apply(settings);
            return this;
        }

        public Builder add(OWKeyframe keyframe) {
            keyframes.add(keyframe);
            return this;
        }

        public Builder effect(OWCinematicEffect effect) {
            effects.add(effect.at(keyframes.size() - 1, takeDelay()));
            return this;
        }

        private Builder edit(UnaryOperator<OWKeyframe> change) {
            OWKeyframe last = last();
            keyframes.set(keyframes.size() - 1, change.apply(last));
            return this;
        }

        private OWKeyframe last() {
            if (keyframes.isEmpty()) throw new IllegalStateException("Cinematic '" + name + "' must start with from(...)");
            return keyframes.get(keyframes.size() - 1);
        }

        private float takeDelay() {
            float value = delay;
            this.delay = 0f;
            return value;
        }

        public OWCinematic build() {
            last();
            return new OWCinematic(name, keyframes, effects, settings, Optional.empty(), triggers);
        }
    }
}
