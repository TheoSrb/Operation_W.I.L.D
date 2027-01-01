package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.tiew.operationWild.block.custom.TempleEmblemBlock.Symbol;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematics;
import net.tiew.operationWild.cinematic.OWEasing;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

final class TempleScenes {

    private static final double AUDIENCE = 72.0;
    private static final double LONGEST_VIEW = 14.0;
    private static final double SECONDS_PER_CHANNEL = TempleEmbers.FLOW_TICKS / 20.0;
    private static final double ORBIT = 3.2;
    private static final double SWEEP = 40.0;
    private static final double AWAY = 30.0;
    private static final double DRIFT = 14.0;
    private static final double WIDEST_ORBIT = 10.0;
    private static final int SUBJECTS = 5;
    private static final double NEAREST_LENS = 2.5;
    private static final int BEND = 5;
    private static final int LEAD = 5;
    private static final double FOLLOW_HEIGHT = 3.6;

    private TempleScenes() {
    }

    static List<ServerPlayer> audience(ServerLevel level, BlockPos pos) {
        return level.players().stream().filter(player -> !player.isSpectator() && player.isAlive() && !OWCinematics.isWatching(player) && player.position().closerThan(Vec3.atCenterOf(pos), AUDIENCE)).toList();
    }

    private static final class Reel {
        private final OWCinematic.Builder film;
        private boolean rolling;

        private Reel(String name) {
            this.film = OWCinematic.create(name);
        }

        private Reel shot(Vec3 eye, Vec3 target) {
            if (rolling) film.cut(eye.x, eye.y, eye.z);
            else film.from(eye.x, eye.y, eye.z);
            rolling = true;
            return aim(target);
        }

        private Reel move(double seconds, Vec3 eye, Vec3 target) {
            film.to(seconds, eye.x, eye.y, eye.z);
            return aim(target);
        }

        private Reel aim(Vec3 target) {
            film.lookAt(target.x, target.y, target.z);
            return this;
        }

        private void play(List<ServerPlayer> audience) {
            audience.forEach(player -> player.setAirSupply(player.getMaxAirSupply()));
            OWCinematics.play(audience, film.avoidWalls().fadeIn(0.5).fadeOut(0.7).build());
        }
    }

    private record Gate(Vec3 foot, Vec3 out, Vec3 side, double height, double width, double room) {

        private static Gate of(ServerLevel level, Set<BlockPos> door, Vec3 watcher) {
            BlockPos first = door.iterator().next();
            int x0 = first.getX(), x1 = x0, y0 = first.getY(), y1 = y0, z0 = first.getZ(), z1 = z0;
            for (BlockPos pos : door) {
                x0 = Math.min(x0, pos.getX());
                x1 = Math.max(x1, pos.getX());
                y0 = Math.min(y0, pos.getY());
                y1 = Math.max(y1, pos.getY());
                z0 = Math.min(z0, pos.getZ());
                z1 = Math.max(z1, pos.getZ());
            }
            boolean alongZ = z1 - z0 >= x1 - x0;
            Vec3 foot = new Vec3((x0 + x1 + 1) / 2.0, y0, (z0 + z1 + 1) / 2.0);
            Vec3 toWatcher = watcher.subtract(foot);
            Vec3 out = alongZ ? new Vec3(toWatcher.x < 0.0 ? -1.0 : 1.0, 0.0, 0.0) : new Vec3(0.0, 0.0, toWatcher.z < 0.0 ? -1.0 : 1.0);
            Vec3 side = new Vec3(-out.z, 0.0, out.x);
            Vec3 eye = foot.add(0.0, 2.2, 0.0);
            HitResult wall = level.clip(new ClipContext(eye.add(out.scale(1.2)), eye.add(out.scale(LONGEST_VIEW)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            double room = wall.getType() == HitResult.Type.MISS ? LONGEST_VIEW : Math.max(2.5, wall.getLocation().distanceTo(eye) - 0.8);
            return new Gate(foot, out, side, y1 - y0 + 1.0, alongZ ? z1 - z0 + 1.0 : x1 - x0 + 1.0, room);
        }

        private Vec3 at(double distance, double height, double lateral) {
            return foot.add(out.scale(distance)).add(side.scale(lateral)).add(0.0, height, 0.0);
        }

        private double risingSeconds() {
            return (TempleDoorBlock.FIRST_STEP_TICKS + TempleDoorBlock.STEP_TICKS * (height - 1.0)) / 20.0;
        }
    }

    static void runes(ServerLevel level, List<BlockPos> sockets, BlockPos door, List<ServerPlayer> audience) {
        Gate gate = Gate.of(level, TempleDoorBlock.connected(level, door), Vec3.atCenterOf(sockets.get(0)));
        Reel reel = new Reel("temple_runes");
        float pitch = 0.6F;
        for (BlockPos socket : sockets) {
            Vec3 center = Vec3.atCenterOf(socket);
            Vec3 out = Vec3.atLowerCornerOf(level.getBlockState(socket).getValue(TempleRuneSocketBlock.FACING).getNormal());
            Vec3 inward = gate.foot.subtract(center).multiply(1.0, 0.0, 1.0);
            inward = inward.subtract(out.scale(inward.dot(out))).normalize();
            reel.shot(center.add(out.scale(3.4)).add(inward.scale(1.8)).add(0.0, 0.5, 0.0), center);
            Vec3 rune = center.add(out.scale(0.7));
            reel.film.after(0.7).sound(SoundEvents.END_PORTAL_FRAME_FILL, 1.6, pitch).after(0.7).particles(ParticleTypes.WAX_ON, rune.x, rune.y, rune.z, 14, 0.4);
            reel.move(2.4, center.add(out.scale(2.0)).add(inward.scale(0.5)).add(0.0, 0.1, 0.0), center);
            pitch += 0.2F;
        }
        gateOpens(reel, gate, 0.9, viewer -> TempleDoorBlock.raise(level, door));
        reel.play(audience);
    }

    static void tide(ServerLevel level, BlockPos door, List<ServerPlayer> audience) {
        Gate gate = Gate.of(level, TempleDoorBlock.connected(level, door), audience.get(0).position());
        Reel reel = new Reel("temple_tide");
        reel.shot(gate.at(gate.room * 0.7, -0.4, gate.width * 0.8), gate.at(0.0, 0.2, 0.0));
        reel.film.after(0.4).sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.6, 0.6);
        reel.move(2.2, gate.at(gate.room * 0.45, 0.5, gate.width * 0.4), gate.at(0.0, 0.6, 0.0));
        gateOpens(reel, gate, 0.7, viewer -> TempleDoorBlock.raise(level, door));
        reel.play(audience);
    }

    static void gate(ServerLevel level, BlockPos door, List<ServerPlayer> audience) {
        Gate gate = Gate.of(level, TempleDoorBlock.connected(level, door), audience.get(0).position());
        Reel reel = new Reel("temple_gate");
        gateOpens(reel, gate, 0.9, viewer -> TempleDoorBlock.raise(level, door));
        reel.play(audience);
    }

    static void awakening(ServerLevel level, BlockPos lever, Symbol symbol, List<TempleAwakening.Work> works, List<ServerPlayer> audience) {
        Vec3 handle = Vec3.atCenterOf(lever).add(0.0, 0.3, 0.0);
        Vec3 out = Vec3.atLowerCornerOf(level.getBlockState(lever).getValue(TempleLeverBlock.FACING).getNormal());
        Vec3 side = new Vec3(-out.z, 0.0, out.x);
        Reel reel = new Reel("temple_lever");
        reel.shot(handle.add(out.scale(3.0)).add(side.scale(1.4)).add(0.0, 0.8, 0.0), handle);
        reel.film.after(0.5).sound(SoundEvents.PISTON_EXTEND, 1.4, 0.4).after(0.5).shake(0.5, 1.4);
        reel.move(1.8, handle.add(out.scale(2.1)).add(side.scale(0.7)).add(0.0, 0.4, 0.0), handle);
        boolean away = false;
        for (TempleAwakening.Work work : works) {
            boolean far = !work.center.closerThan(handle, AWAY);
            Component place = far && !away ? Component.translatable("owquests.temple.wing_" + wing(level, work, symbol).getSerializedName()) : null;
            away |= far;
            if (work.isDoor()) gateLifts(level, reel, work, place);
            else stonesRise(level, reel, work, place);
        }
        reel.play(audience);
    }

    private static Symbol wing(ServerLevel level, TempleAwakening.Work work, Symbol lever) {
        return TempleAwakening.partner(level, BlockPos.containing(work.center), lever);
    }

    private static void gateLifts(ServerLevel level, Reel reel, TempleAwakening.Work work, @Nullable Component place) {
        Vec3 front = Vec3.atLowerCornerOf(work.front.getNormal());
        Gate gate = Gate.of(level, TempleDoorBlock.connected(level, work.door), work.center.add(front.scale(6.0)));
        double rising = gate.risingSeconds();
        reel.shot(lens(level, gate, gate.room * 0.6, 1.2, gate.width * 0.3), gate.at(0.0, gate.height * 0.6, 0.0));
        if (place != null) reel.film.after(0.3).caption(place, 3.2);
        reel.film.after(1.0).shake(0.7, rising).after(1.0).sound(SoundEvents.WARDEN_DIG, 1.2, 0.5).after(1.0).run(viewer -> work.begin());
        reel.move(1.4 + rising, lens(level, gate, gate.room * 0.95, 2.4, gate.width * 0.1), gate.at(0.0, gate.height * 0.45, 0.0));
        reel.move(1.2, lens(level, gate, gate.room * 0.95, 2.5, 0.0), gate.at(-3.0, 1.6, 0.0));
    }

    private static Vec3 lens(ServerLevel level, Gate gate, double reach, double up, double side) {
        Vec3 door = gate.at(1.0, gate.height * 0.5, 0.0);
        Vec3 tight = gate.at(NEAREST_LENS, up * 0.7, 0.0);
        boolean found = false;
        for (double back = reach; back > NEAREST_LENS; back -= 0.5) {
            for (double shift : new double[]{side, 0.0, -side}) {
                Vec3 eye = gate.at(back, up, shift);
                if (!level.getBlockState(BlockPos.containing(eye)).isAir() || !sees(level, eye, door)) continue;
                if (isRoomy(level, eye)) return eye;
                if (found || !level.getBlockState(BlockPos.containing(gate.at(back - 1.0, up, shift))).isAir()) continue;
                tight = eye;
                found = true;
            }
        }
        return tight;
    }

    private static boolean isRoomy(ServerLevel level, Vec3 eye) {
        BlockPos lens = BlockPos.containing(eye);
        for (BlockPos pos : BlockPos.betweenClosed(lens.offset(-1, -1, -1), lens.offset(1, 1, 1))) if (!level.getBlockState(pos).isAir()) return false;
        return true;
    }

    private static void stonesRise(ServerLevel level, Reel reel, TempleAwakening.Work work, @Nullable Component place) {
        double[] view = clearView(level, work);
        double seconds = work.seconds() + 1.2;
        reel.shot(orbit(work.center, view[0], view[1], view[2]), work.center);
        if (place != null) reel.film.after(0.3).caption(place, 3.2);
        reel.film.after(0.9).shake(0.4, work.seconds()).after(0.9).run(viewer -> work.begin());
        reel.move(seconds, orbit(work.center, view[0] + DRIFT, view[1], view[2]), work.center);
        reel.move(1.6, orbit(work.center, view[0] + DRIFT * 1.4, view[1], view[2] - 0.6), work.center);
    }

    private static Vec3 orbit(Vec3 center, double degrees, double distance, double height) {
        return center.add(new Vec3(distance, 0.0, 0.0).yRot((float) Math.toRadians(degrees))).add(0.0, height, 0.0);
    }

    private static double[] clearView(ServerLevel level, TempleAwakening.Work work) {
        List<Vec3> subjects = new ArrayList<>();
        for (int i = 0; i < SUBJECTS; i++) subjects.add(Vec3.atCenterOf(work.stones.get(i * (work.stones.size() - 1) / (SUBJECTS - 1))).add(0.0, 0.8, 0.0));
        double[] best = {0.0, 4.0, 3.0};
        double bestScore = -1.0;
        for (int angle = 0; angle < 360; angle += 15) {
            for (double height = 1.5; height <= 5.5; height += 1.0) {
                for (double distance = 4.0; distance <= WIDEST_ORBIT; distance += 1.0) {
                    double score = distance * 0.12 + Math.min(height, 3.5) * 0.2;
                    for (double turn = 0.0; turn <= 1.0; turn += 0.5) score += shows(level, orbit(work.center, angle + DRIFT * 1.4 * turn, distance, height), work.center, subjects);
                    if (score <= bestScore) continue;
                    bestScore = score;
                    best = new double[]{angle, distance, height};
                }
            }
        }
        return best;
    }

    private static double shows(ServerLevel level, Vec3 eye, Vec3 center, List<Vec3> subjects) {
        if (!isRoomy(level, eye)) return 0.0;
        double seen = 0.0;
        for (Vec3 subject : subjects) if (sees(level, eye, subject)) seen += 1.0;
        Vec3 forward = center.subtract(eye).normalize();
        Vec3 side = new Vec3(-forward.z, 0.0, forward.x).normalize();
        for (int wide = -2; wide <= 2; wide++) if (sees(level, eye, eye.add(forward.scale(3.0)).add(side.scale(wide * 1.2)))) seen += 0.4;
        return seen;
    }

    private static boolean sees(ServerLevel level, Vec3 eye, Vec3 target) {
        return level.clip(new ClipContext(eye, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    private static void gateOpens(Reel reel, Gate gate, double wait, Consumer<ServerPlayer> open) {
        double rising = gate.risingSeconds();
        reel.shot(gate.at(gate.room * 0.42, 0.7, gate.width * 0.22), gate.at(0.0, gate.height * 0.62, 0.0));
        reel.film.after(wait).shake(0.7, rising).after(wait).sound(SoundEvents.WARDEN_DIG, 1.2, 0.5);
        if (open != null) reel.film.after(wait).run(open);
        reel.move(wait + rising * 0.8, gate.at(gate.room * 0.9, 2.4, gate.width * 0.1), gate.at(0.0, gate.height * 0.45, 0.0));
        reel.move(1.8, gate.at(gate.room * 0.8, 2.7, 0.0), gate.at(-4.0, 1.8, 0.0));
        reel.move(2.6, gate.at(1.6, 3.2, 0.0), gate.at(-8.0, 0.8, 0.0)).film.ease(OWEasing.IN);
    }

    static boolean fire(ServerLevel level, BlockPos brazier, List<BlockPos> way, boolean last, List<BlockPos> wayOut, List<BlockPos> sealed) {
        List<ServerPlayer> audience = audience(level, brazier);
        if (audience.isEmpty()) return false;
        Vec3 flame = Vec3.atCenterOf(brazier).add(0.0, 0.3, 0.0);
        BlockState emblem = level.getBlockState(brazier.below());
        Direction facing = emblem.getValue(TempleEmblemBlock.FACING);
        Vec3 out = Vec3.atLowerCornerOf(facing.getNormal());
        double angle = clearAngle(level, flame, out);
        Reel reel = new Reel("temple_fire");
        reel.shot(around(flame, out, angle, 0.2), flame.add(0.0, -0.6, 0.0));
        reel.move(2.4, around(flame, out, angle + SWEEP, 1.0), flame.add(0.0, -0.3, 0.0));
        if (!way.isEmpty()) {
            Vec3 heart = heart(level, way);
            follow(reel, way, Math.max(0, (int) (2.0 / SECONDS_PER_CHANNEL)), heart);
            Vec3 back = heart.subtract(flame).multiply(1.0, 0.0, 1.0).normalize();
            Vec3 across = new Vec3(-back.z, 0.0, back.x);
            reel.move(1.4, heart.add(back.scale(-6.5)).add(0.0, 2.8, 0.0), heart);
            if (last) {
                reel.film.shake(0.9, 1.6).sound(SoundEvents.FIRECHARGE_USE, 1.6, 0.4);
                reel.move(2.6, heart.add(back.scale(-5.0)).add(across.scale(4.0)).add(0.0, 1.8, 0.0), heart.add(0.0, 0.8, 0.0));
            } else {
                reel.move(1.8, heart.add(back.scale(-7.5)).add(across.scale(1.5)).add(0.0, 3.6, 0.0), heart);
            }
            if (last && !wayOut.isEmpty()) door(level, reel, wayOut);
        }
        Vec3 hall = way.isEmpty() ? flame : heart(level, way);
        for (BlockPos door : sealed) gateOpens(reel, Gate.of(level, TempleDoorBlock.connected(level, door), hall), 0.9, viewer -> TempleDoorBlock.raise(level, door));
        reel.play(audience);
        return true;
    }

    private static Vec3 around(Vec3 center, Vec3 out, double degrees, double height) {
        return center.add(out.scale(ORBIT).yRot((float) Math.toRadians(degrees))).add(0.0, height, 0.0);
    }

    private static double clearAngle(ServerLevel level, Vec3 flame, Vec3 out) {
        for (int turn = 0; turn <= 180; turn += 15) {
            for (int way = -1; way <= 1; way += 2) {
                double angle = turn * way - SWEEP / 2.0;
                boolean clear = true;
                for (int part = 0; part <= 4 && clear; part++) clear = isOpen(level, around(flame, out, angle + SWEEP * part / 4.0, 0.2 + 0.2 * part), flame);
                if (clear) return angle;
            }
        }
        return -SWEEP / 2.0;
    }

    private static boolean isOpen(ServerLevel level, Vec3 eye, Vec3 flame) {
        BlockPos center = BlockPos.containing(eye);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof BaseFireBlock || state.blocksMotion()) return false;
        }
        for (int step = 1; step <= 6; step++) {
            BlockState state = level.getBlockState(BlockPos.containing(eye.lerp(flame, step / 8.0)));
            if (state.getBlock() instanceof BaseFireBlock || state.blocksMotion() && !(state.getBlock() instanceof TempleBrazierBlock)) return false;
        }
        return true;
    }

    private static void door(ServerLevel level, Reel reel, List<BlockPos> wayOut) {
        BlockPos end = wayOut.get(wayOut.size() - 1);
        BlockPos door = TempleEmbers.beside(level, end, state -> state.getBlock() instanceof TempleDoorBlock);
        if (door == null) return;
        Gate gate = Gate.of(level, TempleDoorBlock.connected(level, door), Vec3.atCenterOf(end));
        double left = wayOut.size() * SECONDS_PER_CHANNEL - 2.6;
        gateOpens(reel, gate, Math.max(0.8, left), null);
    }

    private static Vec3 heart(ServerLevel level, List<BlockPos> way) {
        BlockPos bowl = TempleEmbers.bowlOver(level, way.get(way.size() - 1));
        if (bowl == null) return Vec3.atCenterOf(way.get(way.size() - 1));
        Vec3 sum = Vec3.ZERO;
        Set<BlockPos> hearth = TempleEmbers.hearth(level, bowl);
        for (BlockPos pos : hearth) sum = sum.add(Vec3.atCenterOf(pos));
        return sum.scale(1.0 / hearth.size());
    }

    private static void follow(Reel reel, List<BlockPos> way, int begin, Vec3 goal) {
        int last = way.size() - 1;
        int first = Math.min(begin, Math.max(0, last - BEND));
        reel.shot(over(way, first), ahead(way, first, goal));
        for (int i = first; i < last; ) {
            int next = Math.min(last, i + BEND);
            if (last - next < 3) next = last;
            Vec3 eye = over(way, next);
            reel.move(Math.max(0.6, (next - i) * SECONDS_PER_CHANNEL), next == last ? eye.lerp(goal, -0.5).with(Direction.Axis.Y, eye.y) : eye, ahead(way, next, goal));
            i = next;
        }
    }

    private static Vec3 over(List<BlockPos> way, int index) {
        return Vec3.atCenterOf(way.get(Math.max(0, index - LEAD))).add(0.0, FOLLOW_HEIGHT, 0.0);
    }

    private static Vec3 ahead(List<BlockPos> way, int index, Vec3 goal) {
        return index + LEAD >= way.size() ? goal : Vec3.atCenterOf(way.get(index + 1));
    }

    static void flambeau(BlockPos sconce, Direction facing, ServerPlayer player) {
        Vec3 flame = Vec3.atCenterOf(sconce).add(0.0, 0.3, 0.0);
        Vec3 out = Vec3.atLowerCornerOf(facing.getNormal());
        Vec3 side = new Vec3(-out.z, 0.0, out.x);
        Reel reel = new Reel("temple_flambeau");
        reel.shot(flame.add(out.scale(5.0)).add(0.0, 5.5, 0.0), flame.add(out.scale(-14.0)).add(0.0, 1.0, 0.0));
        reel.move(2.8, flame.add(out.scale(4.0)).add(0.0, 3.0, 0.0), flame.add(out.scale(-4.0)));
        reel.shot(flame.add(out.scale(3.6)).add(side.scale(1.8)).add(0.0, 0.7, 0.0), flame);
        reel.film.after(0.2).sound(SoundEvents.FIRE_AMBIENT, 1.4, 0.8).after(0.3).caption(Component.translatable("owquests.temple.hint.flambeau"), 3.6);
        reel.move(4.0, flame.add(out.scale(1.8)).add(side.scale(-0.5)).add(0.0, 0.2, 0.0), flame);
        reel.play(List.of(player));
    }

    static void lesson(ServerLevel level, BlockPos brazier, Direction facing, List<BlockPos> way, ServerPlayer player) {
        Vec3 bowl = Vec3.atCenterOf(brazier);
        Vec3 out = Vec3.atLowerCornerOf(facing.getNormal());
        Vec3 side = new Vec3(-out.z, 0.0, out.x);
        Reel reel = new Reel("temple_lesson");
        reel.shot(bowl.add(out.scale(3.4)).add(side.scale(1.2)).add(0.0, 1.8, 0.0), bowl);
        reel.film.after(0.3).caption(Component.translatable("owquests.temple.hint.brazier"), 3.6);
        reel.move(2.6, bowl.add(out.scale(2.4)).add(side.scale(-0.8)).add(0.0, 1.4, 0.0), bowl);
        if (!way.isEmpty()) {
            BlockPos end = way.get(way.size() - 1);
            Gate gate = Gate.of(level, TempleDoorBlock.connected(level, TempleEmbers.beside(level, end, state -> state.getBlock() instanceof TempleDoorBlock)), bowl);
            reel.shot(gate.at(gate.room * 0.9, 3.0, -gate.width * 0.5), gate.at(0.0, 0.6, 0.0));
            reel.move(2.2, gate.at(gate.room * 0.6, 2.2, 0.0), gate.at(0.0, gate.height * 0.5, 0.0));
        }
        reel.play(List.of(player));
    }

    static void dawn(ServerLevel level, BlockPos brazier, BlockPos sconce, Direction facing, List<BlockPos> way) {
        List<ServerPlayer> audience = audience(level, brazier);
        if (audience.isEmpty()) return;
        Vec3 bowl = Vec3.atCenterOf(brazier).add(0.0, 0.3, 0.0);
        Vec3 stele = Vec3.atCenterOf(sconce);
        Vec3 out = Vec3.atLowerCornerOf(facing.getNormal());
        Vec3 side = new Vec3(-out.z, 0.0, out.x);
        Reel reel = new Reel("temple_dawn");
        reel.shot(bowl.add(out.scale(3.0)).add(side.scale(1.2)).add(0.0, 1.0, 0.0), bowl);
        reel.move(1.4, bowl.add(out.scale(2.4)).add(0.0, 1.0, 0.0), bowl);
        reel.shot(stele.add(out.scale(4.5)).add(0.0, 5.0, 0.0), stele.add(out.scale(-13.0)).add(0.0, 0.5, 0.0));
        reel.move(3.2, stele.add(out.scale(3.5)).add(0.0, 6.0, 0.0), stele.add(out.scale(-13.0)).add(0.0, 0.5, 0.0));
        if (!way.isEmpty()) {
            Gate gate = Gate.of(level, TempleDoorBlock.connected(level, TempleEmbers.beside(level, way.get(way.size() - 1), state -> state.getBlock() instanceof TempleDoorBlock)), bowl);
            gateOpens(reel, gate, Math.max(0.8, way.size() * SECONDS_PER_CHANNEL - 4.6), null);
        }
        reel.play(audience);
    }

    static void vines(ServerLevel level, BlockPos repaired) {
        List<BlockPos> way = TempleEmbers.way(level, List.of(repaired), pos -> TempleEmbers.beside(level, pos, TempleEmbers::isPlant) != null);
        List<ServerPlayer> audience = audience(level, repaired);
        if (way.isEmpty() || audience.isEmpty()) return;
        BlockPos end = way.get(way.size() - 1);
        Vec3 vines = Vec3.atCenterOf(TempleEmbers.beside(level, end, TempleEmbers::isPlant)).add(0.0, 1.6, 0.0);
        Vec3 back = way.size() > 1 ? Vec3.atCenterOf(way.get(Math.max(0, way.size() - 4))).subtract(vines).multiply(1.0, 0.0, 1.0).normalize() : audience.get(0).position().subtract(vines).multiply(1.0, 0.0, 1.0).normalize();
        Vec3 side = new Vec3(-back.z, 0.0, back.x);
        Vec3 piece = Vec3.atCenterOf(repaired);
        double travel = way.size() * SECONDS_PER_CHANNEL;
        Reel reel = new Reel("temple_vines");
        reel.shot(piece.add(back.scale(2.4)).add(side.scale(1.4)).add(0.0, 2.4, 0.0), piece.add(0.0, 0.4, 0.0));
        reel.move(Math.max(1.6, travel + 0.6), vines.add(back.scale(6.0)).add(side.scale(0.6)).add(0.0, 2.0, 0.0), vines);
        reel.move(TempleBlaze.SMOULDER_TICKS / 20.0 + 1.6, vines.add(back.scale(4.8)).add(0.0, 1.6, 0.0), vines);
        reel.move(2.4, vines.add(back.scale(2.6)).add(0.0, 1.3, 0.0), vines.subtract(back.scale(8.0)).add(0.0, -0.8, 0.0)).film.ease(OWEasing.IN);
        reel.play(audience);
    }
}
