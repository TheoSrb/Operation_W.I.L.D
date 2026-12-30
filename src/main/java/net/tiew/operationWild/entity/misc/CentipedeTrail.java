package net.tiew.operationWild.entity.misc;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CentipedeTrail {

    public static final int JOINTS = 8;
    public static final double SEGMENT = 6.0 / 16.0;
    public static final float NO_SLOPE = Float.NaN;

    private static final double SAMPLE_STEP = 0.08;
    private static final double TELEPORT = 3.5;
    private static final double TAIL_MARGIN = 1.5;
    private static final double BACKTRACK = -0.35;
    private static final double GRAIN = 0.1;
    private static final double HAIRPIN_LENGTH = 3.6;
    private static final double HAIRPIN_RISE = 0.3;
    private static final double HAIRPIN_RATIO = 0.55;
    private static final int SOFTENING = 5;
    private static final int SOFTENING_PASSES = 2;
    private static final float MAX_BEND = 50f * Mth.DEG_TO_RAD;
    private static final float MAX_TWIST = 22f * Mth.DEG_TO_RAD;
    private static final float MAX_FOLD = 58f * Mth.DEG_TO_RAD;
    private static final float MAX_TURN = 30f * Mth.DEG_TO_RAD;
    private static final float ROLL_GUIDE_MIN = 0.2f;
    private static final float ROLL_GUIDE_FULL = 0.6f;
    private static final float MAX_LEAN = 40f * Mth.DEG_TO_RAD;
    private static final float LEAN_RESPONSE = 0.3f;
    private static final float EDGE_DIP = 0.35f;
    private static final float STEP_RISE = 0.6f;

    private record Print(Vec3 at, Vec3 up) {
    }

    private final List<Print> prints = new ArrayList<>();
    private final Quaternionf[] bends = new Quaternionf[JOINTS];
    private final Quaternionf[] bendsO = new Quaternionf[JOINTS];
    private final Quaternionf[] frames = new Quaternionf[JOINTS + 1];
    private final Vec3[] spine = new Vec3[JOINTS + 2];
    private Vec3[] path = new Vec3[0];
    private Vec3[] crests = new Vec3[0];
    private double reached = 0;
    private float lean = 0f;
    private float leanO = 0f;
    private boolean laid = false;

    public CentipedeTrail() {
        for (int i = 0; i < JOINTS; i++) {
            bends[i] = new Quaternionf();
            bendsO[i] = new Quaternionf();
        }
        for (int i = 0; i <= JOINTS; i++) {
            frames[i] = new Quaternionf();
        }
        Arrays.fill(spine, Vec3.ZERO);
    }

    public void tick(Vec3 origin, Quaternionf frame, double scale, float slopeAhead) {
        for (int i = 0; i < JOINTS; i++) bendsO[i].set(bends[i]);
        leanO = lean;
        double link = SEGMENT * scale;
        double length = link * (JOINTS + 1) + TAIL_MARGIN;

        Quaternionf leaned = new Quaternionf(frame).rotateX(lean);
        record(origin, axis(leaned, 0f, 1f, 0f), axis(frame, 0f, 0f, 1f), length);
        cutHairpin(origin);
        layPath(origin, axis(leaned, 0f, 1f, 0f), length);
        lean += (wantedLean(origin, frame, link, slopeAhead) - lean) * LEAN_RESPONSE;
        solve(origin, new Quaternionf(frame).rotateX(lean), link);

        if (!laid) {
            for (int i = 0; i < JOINTS; i++) bendsO[i].set(bends[i]);
            leanO = lean;
            laid = true;
        }
    }

    private void record(Vec3 origin, Vec3 up, Vec3 forward, double length) {
        if (prints.isEmpty() || prints.get(0).at().distanceToSqr(origin) > TELEPORT * TELEPORT) {
            prints.clear();
            prints.add(new Print(origin, up));
            prints.add(new Print(origin.subtract(forward.scale(length)), up));
            laid = false;
            return;
        }
        Vec3 move = origin.subtract(prints.get(0).at());
        double distance = move.length();
        if (distance <= SAMPLE_STEP) return;
        Vec3 run = prints.get(0).at().subtract(prints.get(1).at()).normalize();
        if (move.dot(run) < BACKTRACK * distance && move.dot(forward) < 0) rewind(distance);
        prints.add(0, new Print(origin, up));
        trim(length);
    }

    private void rewind(double distance) {
        double walked = 0;
        while (prints.size() > 2 && walked < distance) {
            walked += prints.get(0).at().distanceTo(prints.get(1).at());
            prints.remove(0);
        }
    }

    private void cutHairpin(Vec3 origin) {
        double walked = 0;
        double low = origin.y;
        double high = origin.y;
        int cut = 0;
        Vec3 from = origin;
        for (int i = 0; i < prints.size() - 1; i++) {
            Vec3 at = prints.get(i).at();
            walked += from.distanceTo(at);
            if (walked > HAIRPIN_LENGTH) break;
            from = at;
            low = Math.min(low, at.y);
            high = Math.max(high, at.y);
            if (high - low > HAIRPIN_RISE && origin.distanceTo(at) < walked * HAIRPIN_RATIO) cut = i;
        }
        prints.subList(0, cut).clear();
    }

    private void trim(double length) {
        double walked = 0;
        for (int i = 1; i < prints.size(); i++) {
            walked += prints.get(i).at().distanceTo(prints.get(i - 1).at());
            if (walked <= length * 1.5) continue;
            prints.subList(i + 1, prints.size()).clear();
            return;
        }
    }

    private void layPath(Vec3 origin, Vec3 up, double length) {
        int count = Mth.ceil(length / GRAIN) + 1;
        if (path.length != count) {
            path = new Vec3[count];
            crests = new Vec3[count];
        }
        path[0] = origin;
        crests[0] = up;
        Print from = new Print(origin, up);
        int next = 0;
        double covered = 0;
        Vec3 drift = null;
        for (int i = 1; i < count; i++) {
            double wanted = i * GRAIN;
            while (next < prints.size() && covered + from.at().distanceTo(prints.get(next).at()) < wanted) {
                Print passed = prints.get(next++);
                double stretch = from.at().distanceTo(passed.at());
                if (stretch > 1.0E-4) drift = passed.at().subtract(from.at()).scale(1 / stretch);
                covered += stretch;
                from = passed;
            }
            if (next < prints.size()) {
                Print to = prints.get(next);
                double share = (wanted - covered) / Math.max(1.0E-6, from.at().distanceTo(to.at()));
                path[i] = from.at().lerp(to.at(), share);
                crests[i] = from.up().lerp(to.up(), share);
            } else {
                path[i] = drift == null ? path[i - 1] : from.at().add(drift.scale(wanted - covered));
                crests[i] = from.up();
            }
        }
        for (int pass = 0; pass < SOFTENING_PASSES; pass++) {
            path = soften(path);
            crests = soften(crests);
        }
    }

    private static Vec3[] soften(Vec3[] line) {
        Vec3[] sums = new Vec3[line.length + 1];
        sums[0] = Vec3.ZERO;
        for (int i = 0; i < line.length; i++) sums[i + 1] = sums[i].add(line[i]);
        Vec3[] soft = new Vec3[line.length];
        for (int i = 0; i < line.length; i++) {
            int reach = Math.min(SOFTENING, Math.min(i, line.length - 1 - i));
            soft[i] = sums[i + reach + 1].subtract(sums[i - reach]).scale(1.0 / (2 * reach + 1));
        }
        return soft;
    }

    private float wantedLean(Vec3 origin, Quaternionf frame, double link, float slopeAhead) {
        if (Float.isNaN(slopeAhead)) return 0f;
        Vec3 behind = origin.subtract(path[Math.min(path.length - 1, Mth.ceil(link * 2 / GRAIN))]);
        double along = Math.max(behind.dot(axis(frame, 0f, 0f, 1f)), 0.25 * behind.length());
        float slopeBehind = along < 1.0E-4 ? 0f : (float) -Math.atan2(behind.dot(axis(frame, 0f, 1f, 0f)), along);
        float wanted = slopeAhead > 0
                ? Math.max(slopeAhead * EDGE_DIP, Math.min(slopeAhead, slopeBehind))
                : Math.min(slopeAhead * STEP_RISE, Math.max(slopeAhead, slopeBehind));
        return Mth.clamp(wanted, -MAX_LEAN, MAX_LEAN);
    }

    private void solve(Vec3 origin, Quaternionf root, double link) {
        Quaternionf rotation = new Quaternionf(root);
        reached = 0;
        spine[0] = origin;
        frames[0].set(rotation);
        spine[1] = origin.subtract(axis(rotation, 0f, 0f, 1f).scale(link));

        for (int i = 0; i < JOINTS; i++) {
            Vec3 joint = spine[i + 1];
            advance(joint, link, (i + 2) * link / GRAIN);
            Quaternionf turned = follow(rotation, joint.subtract(pointAt(path, reached)), pointAt(crests, reached));
            if (laid) turned = limit(frames[i + 1], turned, MAX_TURN);
            Quaternionf wanted = new Quaternionf(rotation).conjugate().mul(turned).normalize();
            bends[i].set(limit(new Quaternionf(), wanted, MAX_FOLD));
            rotation = new Quaternionf(rotation).mul(bends[i]).normalize();
            frames[i + 1].set(rotation);
            spine[i + 2] = joint.subtract(axis(rotation, 0f, 0f, 1f).scale(link));
        }
    }

    private void advance(Vec3 joint, double link, double nominal) {
        double last = path.length - 1;
        reached = Math.min(last, Math.max(reached, nominal));
        while (reached < last && pointAt(path, reached).distanceToSqr(joint) < link * link) {
            double ahead = Math.min(last, Math.floor(reached) + 1);
            if (pointAt(path, ahead).distanceToSqr(joint) < link * link) {
                reached = ahead;
                continue;
            }
            double low = reached;
            double high = ahead;
            for (int step = 0; step < 8; step++) {
                double middle = (low + high) * 0.5;
                if (pointAt(path, middle).distanceToSqr(joint) < link * link) low = middle;
                else high = middle;
            }
            reached = high;
            return;
        }
    }

    private static Vec3 pointAt(Vec3[] line, double index) {
        int low = Mth.clamp(Mth.floor(index), 0, line.length - 1);
        int high = Math.min(line.length - 1, low + 1);
        return line[low].lerp(line[high], index - low);
    }

    private static Quaternionf limit(Quaternionf from, Quaternionf to, float reach) {
        float angle = 2f * (float) Math.acos(Mth.clamp(Math.abs(from.dot(to)), 0f, 1f));
        return angle <= reach ? to : new Quaternionf(from).slerp(to, reach / angle).normalize();
    }

    private static Quaternionf follow(Quaternionf from, Vec3 toward, Vec3 crest) {
        if (toward.lengthSqr() < 1.0E-6) return new Quaternionf(from);
        Vec3 forward = axis(from, 0f, 0f, 1f);
        Vec3 wanted = toward.normalize();
        double angle = Math.acos(Mth.clamp(forward.dot(wanted), -1.0, 1.0));
        Vec3 hinge = forward.cross(wanted);
        if (hinge.lengthSqr() < 1.0E-6) hinge = axis(from, 0f, 1f, 0f);
        hinge = hinge.normalize();
        float bend = (float) Math.min(angle, MAX_BEND);
        Quaternionf turned = new Quaternionf().rotationAxis(bend, (float) hinge.x, (float) hinge.y, (float) hinge.z).mul(from);

        Vec3 ahead = axis(turned, 0f, 0f, 1f);
        Vec3 guide = crest.subtract(ahead.scale(crest.dot(ahead)));
        float trust = Mth.clamp(((float) guide.length() - ROLL_GUIDE_MIN) / (ROLL_GUIDE_FULL - ROLL_GUIDE_MIN), 0f, 1f);
        if (trust <= 0f) return turned.normalize();
        Vec3 back = axis(turned, 0f, 1f, 0f);
        double roll = Math.atan2(back.cross(guide).dot(ahead), back.dot(guide));
        float twist = Mth.clamp((float) roll, -MAX_TWIST, MAX_TWIST) * trust;
        return new Quaternionf().rotationAxis(twist, (float) ahead.x, (float) ahead.y, (float) ahead.z).mul(turned).normalize();
    }

    private static Vec3 axis(Quaternionf rotation, float x, float y, float z) {
        return new Vec3(rotation.transform(new Vector3f(x, y, z)));
    }

    public Quaternionf bend(int joint, float partialTick) {
        return new Quaternionf(bendsO[joint]).slerp(bends[joint], partialTick);
    }

    public float lean(float partialTick) {
        return Mth.lerp(partialTick, leanO, lean);
    }

    public Vec3 up(int segment) {
        return axis(frames[segment], 0f, 1f, 0f);
    }

    public Vec3 middle(int segment) {
        return spine[segment].add(spine[segment + 1]).scale(0.5);
    }
}
