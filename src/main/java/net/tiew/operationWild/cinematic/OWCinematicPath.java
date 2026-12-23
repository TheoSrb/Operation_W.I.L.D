package net.tiew.operationWild.cinematic;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public final class OWCinematicPath {

    private static final double MIN_SEGMENT = 0.001;
    private static final double SAME_POINT = 1.0E-4;
    private static final double MAX_TURN_RATE = 5.0;

    public record Defaults(float fov, float dayTime, float rain) {
        public static final Defaults SERVER = new Defaults(70f, 6000f, 0f);
    }

    public record Pose(Vec3 position, float yaw, float pitch, float roll, float fov, float shake, float blur, float focus,
                       OWCinematicFilter.Look look, float dayTime, float rain, @Nullable Vec3 target) {
    }

    private final List<OWKeyframe> keyframes;
    private final double[] times;
    private final List<Shot> shots = new ArrayList<>();
    private final OWCinematicFilter.Look[] looks;
    private final Track fov;
    private final Track blur;
    private final Track focus;
    private final Track shake;
    private final @Nullable Track dayTime;
    private final @Nullable Track rain;
    private final double duration;
    private final boolean looping;

    public OWCinematicPath(List<OWKeyframe> keyframes, boolean looping, Defaults defaults) {
        if (keyframes.isEmpty()) throw new IllegalArgumentException("A cinematic needs at least one keyframe");
        this.keyframes = List.copyOf(keyframes);
        this.looping = looping;
        int count = keyframes.size();
        this.times = new double[count];

        int start = 0;
        while (start < count) {
            int end = start;
            while (end + 1 < count && !keyframes.get(end + 1).timing().cut()) end++;
            if (start > 0) times[start] = times[start - 1] + Math.max(0.0, keyframes.get(start).timing().seconds());
            boolean closed = looping && start == 0 && end == count - 1 && end > 1
                    && keyframes.get(0).position().distanceTo(keyframes.get(end).position()) < SAME_POINT;
            Curve curve = new Curve(this.keyframes, start, end, closed);
            for (int i = start + 1; i <= end; i++) {
                OWKeyframe.Timing timing = keyframes.get(i).timing();
                double length = curve.distance[i - start] - curve.distance[i - start - 1];
                double seconds = timing.speed() > 0f && length > SAME_POINT ? length / timing.speed() : timing.seconds();
                times[i] = times[i - 1] + Math.max(MIN_SEGMENT, seconds);
            }
            shots.add(new Shot(start, end, curve, closed));
            start = end + 1;
        }
        this.duration = times[count - 1];

        this.fov = inherited(keyframe -> keyframe.lens().fov(), defaults.fov());
        this.blur = inherited(keyframe -> keyframe.lens().blur(), 0f);
        this.focus = inherited(keyframe -> keyframe.lens().focus(), 0f);
        this.shake = inherited(keyframe -> keyframe.lens().shake(), 0f);
        this.dayTime = keyframes.stream().anyMatch(keyframe -> keyframe.sky().dayTime().isPresent())
                ? inherited(keyframe -> keyframe.sky().dayTime(), defaults.dayTime()) : null;
        this.rain = keyframes.stream().anyMatch(keyframe -> keyframe.sky().rain().isPresent())
                ? inherited(keyframe -> keyframe.sky().rain(), defaults.rain()) : null;

        this.looks = new OWCinematicFilter.Look[count];
        OWCinematicFilter.Look look = OWCinematicFilter.NONE.look();
        for (int i = 0; i < count; i++) {
            look = keyframes.get(i).lens().filter().map(OWCinematicFilter::look).orElse(look);
            looks[i] = look;
        }
    }

    public double duration() {
        return duration;
    }

    public boolean isLooping() {
        return looping;
    }

    public int size() {
        return keyframes.size();
    }

    public double keyframeTime(int index) {
        return times[Mth.clamp(index, 0, times.length - 1)];
    }

    public Vec3 position(double time) {
        double t = wrap(time);
        return shotAt(t).position(t);
    }

    public int shotIndex(double time) {
        return shots.indexOf(shotAt(wrap(time)));
    }

    public double speed(double time) {
        double step = 0.02;
        double from = Mth.clamp(time - step, 0.0, duration);
        double to = Mth.clamp(time + step, 0.0, duration);
        if (to - from < 1.0E-6 || shotAt(from) != shotAt(to)) return 0.0;
        return Math.abs(shotAt(from).distance.at(to) - shotAt(from).distance.at(from)) / (to - from);
    }

    public float cutBlackness(double time) {
        float darkest = 0f;
        for (Shot shot : shots) {
            if (shot.start == 0) continue;
            float fade = keyframes.get(shot.start).timing().cutFade();
            if (fade <= 0f) continue;
            double half = fade / 2.0;
            double gap = Math.abs(time - times[shot.start]);
            if (gap < half) darkest = Math.max(darkest, (float) OWEasing.smoother(1.0 - gap / half));
        }
        return darkest;
    }

    public Pose sample(double time, Function<OWLookTarget, @Nullable Vec3> targets) {
        double t = wrap(time);
        Shot shot = shotAt(t);
        Vec3 position = shot.position(t);
        int i = shot.segment(t);
        int next = Math.min(i + 1, shot.end);
        double span = times[next] - times[i];
        double local = span <= 0.0 ? 0.0 : Mth.clamp((t - times[i]) / span, 0.0, 1.0);

        Vec3 from = resolve(keyframes.get(i), targets);
        Vec3 to = next == i ? from : resolve(keyframes.get(next), targets);
        float yaw = (float) shot.yaw.at(t);
        float pitch = (float) shot.pitch.at(t);
        Vec3 target = null;

        if (from != null || to != null) {
            double blend = OWEasing.smoother(local);
            if (from != null && to != null) {
                target = from.equals(to) ? from : from.lerp(to, blend);
                float[] angles = angles(position, target, yaw, pitch);
                yaw = angles[0];
                pitch = angles[1];
            } else {
                target = from != null ? from : to;
                OWKeyframe free = keyframes.get(from != null ? next : i);
                if (free.lookAt().isEmpty()) {
                    yaw = free.yaw();
                    pitch = free.pitch();
                }
                float[] angles = angles(position, target, yaw, pitch);
                float weight = (float) (from != null ? 1.0 - blend : blend);
                yaw = Mth.rotLerp(weight, yaw, angles[0]);
                pitch = Mth.lerp(weight, pitch, angles[1]);
            }
        }

        OWCinematicFilter.Look look = looks[i].lerp(looks[next], (float) OWEasing.smoother(local));
        return new Pose(position, yaw, Mth.clamp(pitch, -90f, 90f), (float) shot.roll.at(t), Mth.clamp((float) fov.at(t), 1f, 170f),
                Math.max(0f, (float) shake.at(t)), Mth.clamp((float) blur.at(t), 0f, 1f), Math.max(0f, (float) focus.at(t)), look,
                dayTime == null ? Float.NaN : (float) dayTime.at(t), rain == null ? Float.NaN : Mth.clamp((float) rain.at(t), 0f, 1f), target);
    }

    private static @Nullable Vec3 resolve(OWKeyframe keyframe, Function<OWLookTarget, @Nullable Vec3> targets) {
        return keyframe.lookAt().map(targets).orElse(null);
    }

    private static float[] angles(Vec3 from, Vec3 to, float fallbackYaw, float fallbackPitch) {
        Vec3 delta = to.subtract(from);
        double flat = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (flat < 1.0E-4 && Math.abs(delta.y) < 1.0E-4) return new float[]{fallbackYaw, fallbackPitch};
        float yaw = flat < 1.0E-4 ? fallbackYaw : (float) (Math.atan2(delta.z, delta.x) * Mth.RAD_TO_DEG) - 90f;
        return new float[]{yaw, (float) -(Math.atan2(delta.y, flat) * Mth.RAD_TO_DEG)};
    }

    private double wrap(double time) {
        if (looping && duration > 0.0) return Mth.positiveModulo(time, duration);
        return Mth.clamp(time, 0.0, duration);
    }

    private Shot shotAt(double time) {
        for (int i = shots.size() - 1; i > 0; i--) {
            if (time >= times[shots.get(i).start]) return shots.get(i);
        }
        return shots.get(0);
    }

    private Track inherited(Function<OWKeyframe, Optional<Float>> getter, float fallback) {
        double[] values = new double[keyframes.size()];
        double current = fallback;
        for (int i = 0; i < values.length; i++) {
            current = getter.apply(keyframes.get(i)).map(Float::doubleValue).orElse(current);
            values[i] = current;
        }
        return new Track(0, values, null, false, true);
    }

    private final class Shot {
        private final int start;
        private final int end;
        private final Curve curve;
        private final Track distance;
        private final Track yaw;
        private final Track pitch;
        private final Track roll;

        private Shot(int start, int end, Curve curve, boolean closed) {
            this.start = start;
            this.end = end;
            this.curve = curve;
            int count = end - start + 1;
            double[] yaws = new double[count];
            double[] pitches = new double[count];
            double[] rolls = new double[count];
            boolean[] still = new boolean[count];
            for (int i = 0; i < count; i++) {
                OWKeyframe keyframe = keyframes.get(start + i);
                yaws[i] = i == 0 ? keyframe.yaw() : yaws[i - 1] + Mth.wrapDegrees(keyframe.yaw() - yaws[i - 1]);
                pitches[i] = keyframe.pitch();
                rolls[i] = keyframe.roll();
                boolean aimed = keyframe.lookAt().isPresent();
                boolean previousDiffers = i > 0 && keyframes.get(start + i - 1).lookAt().isPresent() != aimed;
                boolean nextDiffers = i < count - 1 && keyframes.get(start + i + 1).lookAt().isPresent() != aimed;
                still[i] = previousDiffers || nextDiffers;
            }
            this.distance = new Track(start, curve.distance, null, closed, false);
            for (int i = 0; i < count; i++) distance.limitSlope(i, MAX_TURN_RATE * curve.tightestRadius[i]);
            this.yaw = new Track(start, yaws, still, closed, false);
            this.pitch = new Track(start, pitches, still, closed, false);
            this.roll = new Track(start, rolls, null, closed, false);
        }

        private int segment(double time) {
            return start + yaw.segment(time);
        }

        private Vec3 position(double time) {
            return curve.at(distance.at(time));
        }
    }

    private final class Track {
        private final int offset;
        private final double[] values;
        private final double[] slopes;

        private Track(int offset, double[] values, boolean @Nullable [] still, boolean closed, boolean stepOnCut) {
            this.offset = offset;
            this.values = values;
            this.slopes = new double[values.length];
            int last = values.length - 1;
            for (int i = 0; i <= last; i++) {
                if (still != null && still[i]) continue;
                boolean edge = i == 0 || i == last;
                if (edge && !closed) {
                    if (last > 0 && !stepOnCut && isBesideCut(i)) slopes[i] = secant(i == 0 ? 0 : last - 1);
                    continue;
                }
                int before = i == 0 ? last - 1 : i - 1;
                int after = i == last ? 0 : i;
                if (!edge && stepOnCut && (isCut(i) || isCut(i + 1))) continue;
                slopes[i] = slope(before, after);
            }
        }

        private void limitSlope(int index, double limit) {
            slopes[index] = Mth.clamp(slopes[index], -limit, limit);
        }

        private boolean isCut(int index) {
            return keyframes.get(offset + index).timing().cut();
        }

        private boolean isBesideCut(int index) {
            int absolute = offset + index;
            return index == 0 ? absolute > 0 : absolute < keyframes.size() - 1;
        }

        private OWEasing easing(int segment) {
            return keyframes.get(offset + segment + 1).timing().easing();
        }

        private double span(int segment) {
            return times[offset + segment + 1] - times[offset + segment];
        }

        private double secant(int segment) {
            double span = span(segment);
            return span <= 0.0 ? 0.0 : (values[segment + 1] - values[segment]) / span;
        }

        private double slope(int before, int after) {
            double left = secant(before);
            double right = secant(after);
            OWEasing easingBefore = easing(before);
            OWEasing easingAfter = easing(after);
            double limit = 3.0 * Math.min(Math.abs(left), Math.abs(right));
            if (easingBefore != OWEasing.SMOOTH && easingAfter == OWEasing.SMOOTH) return limited(left * easingBefore.endSlope(), right, limit);
            if (easingAfter != OWEasing.SMOOTH && easingBefore == OWEasing.SMOOTH) return limited(right * easingAfter.startSlope(), left, limit);
            if (left * right <= 0.0) return 0.0;
            double spanLeft = span(before);
            double spanRight = span(after);
            double weightLeft = 2 * spanRight + spanLeft;
            double weightRight = spanRight + 2 * spanLeft;
            return (weightLeft + weightRight) / (weightLeft / left + weightRight / right);
        }

        private static double limited(double slope, double reference, double limit) {
            if (slope * reference <= 0.0) return 0.0;
            return Mth.clamp(slope, -limit, limit);
        }

        private int segment(double time) {
            int low = 0;
            int high = values.length - 1;
            while (high - low > 1) {
                int middle = (low + high) >>> 1;
                if (times[offset + middle] <= time) low = middle;
                else high = middle;
            }
            if (high > low && time >= times[offset + high]) return high;
            return low;
        }

        private double at(double time) {
            int i = segment(time);
            if (i >= values.length - 1) return values[values.length - 1];
            if (isCut(i + 1)) return values[i];
            double span = span(i);
            double u = Mth.clamp((time - times[offset + i]) / span, 0.0, 1.0);
            double a = values[i];
            double b = values[i + 1];
            OWEasing easing = easing(i);
            if (easing != OWEasing.SMOOTH) return a + (b - a) * easing.apply(u);
            double u2 = u * u;
            double u3 = u2 * u;
            return (2 * u3 - 3 * u2 + 1) * a + (u3 - 2 * u2 + u) * span * slopes[i] + (-2 * u3 + 3 * u2) * b + (u3 - u2) * span * slopes[i + 1];
        }
    }

    private static final class Curve {
        private static final int SAMPLES = 96;

        private final double[] distance;
        private final Vec3[] nodes;
        private final double[] knots;
        private final Vec3[] tangents;
        private final double[] arc;
        private final double[] tightestRadius;

        private Curve(List<OWKeyframe> keyframes, int start, int end, boolean closed) {
            int count = end - start + 1;
            List<Vec3> unique = new ArrayList<>();
            int[] nodeOf = new int[count];
            for (int i = 0; i < count; i++) {
                Vec3 position = keyframes.get(start + i).position();
                if (unique.isEmpty() || unique.get(unique.size() - 1).distanceTo(position) > SAME_POINT) unique.add(position);
                nodeOf[i] = unique.size() - 1;
            }
            this.nodes = unique.toArray(Vec3[]::new);
            int last = nodes.length - 1;
            this.knots = new double[nodes.length];
            for (int i = 1; i <= last; i++) knots[i] = knots[i - 1] + Math.sqrt(nodes[i].distanceTo(nodes[i - 1]));

            this.tangents = new Vec3[nodes.length];
            for (int i = 1; i < last; i++) {
                tangents[i] = tangent(nodes[i - 1], nodes[i], nodes[i + 1], knots[i] - knots[i - 1], knots[i + 1] - knots[i]);
            }
            if (last >= 1) {
                if (closed && last >= 2) {
                    tangents[0] = tangent(nodes[last - 1], nodes[0], nodes[1], knots[last] - knots[last - 1], knots[1]);
                    tangents[last] = tangents[0];
                } else {
                    Vec3 first = nodes[1].subtract(nodes[0]).scale(1.0 / knots[1]);
                    double lastSpan = knots[last] - knots[last - 1];
                    Vec3 final_ = nodes[last].subtract(nodes[last - 1]).scale(1.0 / lastSpan);
                    tangents[0] = last == 1 ? first : first.scale(1.5).subtract(tangents[1].scale(0.5));
                    tangents[last] = last == 1 ? final_ : final_.scale(1.5).subtract(tangents[last - 1].scale(0.5));
                }
            }

            this.arc = new double[last * SAMPLES + 1];
            Vec3 previous = nodes[0];
            for (int i = 1; i < arc.length; i++) {
                Vec3 point = evaluate((i - 1) / SAMPLES, ((i - 1) % SAMPLES + 1) / (double) SAMPLES);
                arc[i] = arc[i - 1] + point.distanceTo(previous);
                previous = point;
            }

            this.distance = new double[count];
            this.tightestRadius = new double[count];
            for (int i = 0; i < count; i++) {
                distance[i] = arc[nodeOf[i] * SAMPLES];
                tightestRadius[i] = tightestRadius(nodeOf[i], last, closed);
            }
        }

        private double tightestRadius(int node, int last, boolean closed) {
            double tightest = Double.MAX_VALUE;
            if (last < 1) return tightest;
            int center = node * SAMPLES;
            int total = last * SAMPLES;
            for (int offset = -SAMPLES / 2; offset <= SAMPLES / 2; offset++) {
                int sample = center + offset;
                if (closed) sample = Math.floorMod(sample, total);
                if (sample < 0 || sample >= total) continue;
                tightest = Math.min(tightest, radius(sample / SAMPLES, (sample % SAMPLES) / (double) SAMPLES));
            }
            return tightest;
        }

        private double radius(int segment, double u) {
            double span = knots[segment + 1] - knots[segment];
            double u2 = u * u;
            Vec3 velocity = nodes[segment].scale(6 * u2 - 6 * u).add(tangents[segment].scale((3 * u2 - 4 * u + 1) * span))
                    .add(nodes[segment + 1].scale(6 * u - 6 * u2)).add(tangents[segment + 1].scale((3 * u2 - 2 * u) * span));
            Vec3 bend = nodes[segment].scale(12 * u - 6).add(tangents[segment].scale((6 * u - 4) * span))
                    .add(nodes[segment + 1].scale(6 - 12 * u)).add(tangents[segment + 1].scale((6 * u - 2) * span));
            double turning = velocity.cross(bend).length();
            double pace = velocity.length();
            if (turning < 1.0E-9) return pace < 1.0E-6 ? 0.0 : Double.MAX_VALUE;
            return pace * pace * pace / turning;
        }

        private static Vec3 tangent(Vec3 before, Vec3 here, Vec3 after, double spanBefore, double spanAfter) {
            return here.subtract(before).scale(1.0 / spanBefore)
                    .subtract(after.subtract(before).scale(1.0 / (spanBefore + spanAfter)))
                    .add(after.subtract(here).scale(1.0 / spanAfter));
        }

        private Vec3 evaluate(int segment, double u) {
            double span = knots[segment + 1] - knots[segment];
            double u2 = u * u;
            double u3 = u2 * u;
            return nodes[segment].scale(2 * u3 - 3 * u2 + 1)
                    .add(tangents[segment].scale((u3 - 2 * u2 + u) * span))
                    .add(nodes[segment + 1].scale(-2 * u3 + 3 * u2))
                    .add(tangents[segment + 1].scale((u3 - u2) * span));
        }

        private Vec3 at(double travelled) {
            if (nodes.length == 1) return nodes[0];
            double wanted = Mth.clamp(travelled, 0.0, arc[arc.length - 1]);
            int found = Arrays.binarySearch(arc, wanted);
            int sample = found >= 0 ? found : -found - 2;
            sample = Mth.clamp(sample, 0, arc.length - 2);
            double width = arc[sample + 1] - arc[sample];
            double inside = width <= 0.0 ? 0.0 : (wanted - arc[sample]) / width;
            return evaluate(sample / SAMPLES, (sample % SAMPLES + inside) / SAMPLES);
        }
    }
}
