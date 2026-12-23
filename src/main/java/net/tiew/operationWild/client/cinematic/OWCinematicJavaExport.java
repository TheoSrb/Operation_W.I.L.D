package net.tiew.operationWild.client.cinematic;

import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematicEffect;
import net.tiew.operationWild.cinematic.OWEasing;
import net.tiew.operationWild.cinematic.OWKeyframe;
import net.tiew.operationWild.cinematic.OWLookTarget;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

final class OWCinematicJavaExport {

    private static final String INDENT = "\n                    ";

    private OWCinematicJavaExport() {
    }

    static String export(OWCinematic cinematic) {
        StringBuilder code = new StringBuilder();
        String constant = cinematic.name().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
        code.append("    public static final OWCinematic ").append(constant).append(" = OWCinematics.register(\n            OWCinematic.create(")
                .append(quote(cinematic.name())).append(")");
        effects(code, cinematic, OWCinematicEffect.AT_START);
        for (int i = 0; i < cinematic.keyframes().size(); i++) {
            keyframe(code, i == 0 ? null : cinematic.keyframes().get(i - 1), cinematic.keyframes().get(i));
            effects(code, cinematic, i);
        }
        settings(code, cinematic.settings());
        return code.append(INDENT).append(".build());\n").toString();
    }

    private static void keyframe(StringBuilder code, OWKeyframe previous, OWKeyframe key) {
        OWKeyframe.Timing timing = key.timing();
        boolean sameLook = previous != null && previous.lookAt().equals(key.lookAt())
                && (key.lookAt().isPresent() || previous.yaw() == key.yaw() && previous.pitch() == key.pitch());
        String angles = sameLook || key.lookAt().isPresent() ? "" : ", " + number(key.yaw()) + "f, " + number(key.pitch()) + "f";
        boolean held = previous != null && sameLook && !timing.cut() && previous.position().equals(key.position());

        code.append(INDENT);
        if (previous == null) code.append(".from(").append(vector(key.position())).append(angles).append(")");
        else if (timing.cut()) code.append(".cut(").append(vector(key.position())).append(angles).append(")");
        else if (held) code.append(".hold(").append(number(timing.seconds())).append(")");
        else code.append(".to(").append(number(timing.seconds())).append(", ").append(vector(key.position())).append(angles).append(")");

        if (timing.cut() && timing.cutFade() > 0f) call(code, "throughBlack", timing.cutFade());
        if (timing.speed() > 0f) call(code, "atSpeed", timing.speed());
        if (timing.easing() != OWEasing.SMOOTH) code.append(".ease(OWEasing.").append(timing.easing().name()).append(")");
        if (!sameLook) key.lookAt().ifPresent(target -> look(code, target));
        if (previous == null ? key.roll() != 0f : previous.roll() != key.roll()) call(code, "roll", key.roll());
        changed(code, "fov", previous == null ? Optional.empty() : previous.lens().fov(), key.lens().fov());
        if (key.lens().filter().isPresent() && (previous == null || !previous.lens().filter().equals(key.lens().filter()))) {
            code.append(".filter(OWCinematicFilter.").append(key.lens().filter().get().name()).append(")");
        }
        changed(code, "blur", previous == null ? Optional.empty() : previous.lens().blur(), key.lens().blur());
        changed(code, "focus", previous == null ? Optional.empty() : previous.lens().focus(), key.lens().focus());
        changed(code, "tremble", previous == null ? Optional.empty() : previous.lens().shake(), key.lens().shake());
        changed(code, "dayTime", previous == null ? Optional.empty() : previous.sky().dayTime(), key.sky().dayTime());
        changed(code, "rain", previous == null ? Optional.empty() : previous.sky().rain(), key.sky().rain());
    }

    private static void look(StringBuilder code, OWLookTarget target) {
        switch (target.kind()) {
            case POINT -> code.append(".lookAt(").append(vector(target.point())).append(")");
            case VIEWER -> code.append(".lookAtPlayer()");
            case ENTITY -> code.append(".lookAt(entity)");
        }
    }

    private static void effects(StringBuilder code, OWCinematic cinematic, int keyframe) {
        for (OWCinematicEffect effect : cinematic.effects()) {
            if (effect.keyframe() != keyframe) continue;
            code.append(INDENT).append("    ");
            if (effect.delay() != 0f) call(code, "after", effect.delay());
            String duration = number(effect.duration());
            switch (effect.type()) {
                case FLASH -> code.append(".flash(").append(duration).append(effect.color() == 0xFFFFFF ? "" : String.format(", 0x%06X", effect.color())).append(")");
                case BLACKOUT -> code.append(".blackout(").append(duration).append(")");
                case SHAKE -> code.append(".shake(").append(number(effect.strength())).append(", ").append(duration).append(")");
                case SLOW_MOTION -> code.append(".slowMotion(").append(number(effect.strength())).append(", ").append(duration).append(")");
                case TITLE -> code.append(effect.extra() == OWCinematicEffect.TITLE_LOW ? ".lowTitle(" : ".title(").append(text(effect.text())).append(", ").append(text(effect.subtitle())).append(", ").append(duration).append(")");
                case CAPTION -> code.append(".caption(").append(text(effect.text())).append(", ").append(duration).append(")");
                case SOUND -> code.append(".sound(ResourceLocation.parse(").append(quote(effect.id().map(Object::toString).orElse(""))).append("), ")
                        .append(number(effect.strength())).append(", ").append(number(effect.extra())).append(")");
                case PARTICLES -> code.append(".particles(ParticleTypes.").append(effect.id().map(id -> id.getPath().toUpperCase(Locale.ROOT)).orElse(""))
                        .append(", ").append(vector(effect.position())).append(", ").append(Math.round(effect.strength())).append(", ")
                        .append(number(effect.extra())).append(")");
                case LIGHTNING -> code.append(".lightning(").append(vector(effect.position())).append(")");
            }
        }
    }

    private static void settings(StringBuilder code, OWCinematic.Settings settings) {
        OWCinematic.Settings usual = OWCinematic.Settings.DEFAULT;
        StringBuilder line = new StringBuilder();
        if (settings.relative()) line.append(".relative()");
        if (settings.loop()) line.append(".loop()");
        if (settings.speed() != usual.speed()) call(line, "speed", settings.speed());
        if (settings.flyIn() > 0f) call(line, "flyFromPlayer", settings.flyIn());
        else if (settings.fadeIn() != usual.fadeIn()) call(line, "fadeIn", settings.fadeIn());
        if (settings.flyOut() > 0f) call(line, "flyBackToPlayer", settings.flyOut());
        else if (settings.fadeOut() != usual.fadeOut()) call(line, "fadeOut", settings.fadeOut());
        if (settings.handheld() > 0f) call(line, "handheld", settings.handheld());
        if (settings.avoidWalls()) line.append(".avoidWalls()");
        if (!settings.letterbox()) line.append(".bars(false)");
        if (!settings.hideHud()) line.append(".showHud()");
        if (settings.hidePlayer()) line.append(".hidePlayer()");
        if (!settings.lockPlayer()) line.append(".freePlayer()");
        else if (!settings.protectPlayer()) line.append(".vulnerablePlayer()");
        if (!settings.skippable()) line.append(".unskippable()");
        if (!line.isEmpty()) code.append(INDENT).append(line);
    }

    private static void changed(StringBuilder code, String name, Optional<Float> before, Optional<Float> now) {
        if (now.isPresent() && !Objects.equals(before, now)) call(code, name, now.get());
    }

    private static void call(StringBuilder code, String name, float value) {
        code.append(".").append(name).append("(").append(number(value)).append(")");
    }

    private static String text(Optional<Component> text) {
        return quote(text.map(Component::getString).orElse(""));
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static String vector(Vec3 vector) {
        return number(vector.x) + ", " + number(vector.y) + ", " + number(vector.z);
    }

    private static String number(double value) {
        double rounded = Math.round(value * 1000.0) / 1000.0;
        return rounded == Math.rint(rounded) && Math.abs(rounded) < 1.0E9 ? Long.toString((long) rounded) : Double.toString(rounded);
    }
}
