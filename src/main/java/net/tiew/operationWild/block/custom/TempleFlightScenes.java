package net.tiew.operationWild.block.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematics;
import net.tiew.operationWild.cinematic.OWEasing;
import net.tiew.operationWild.entity.bosses.BasiliskEntity;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;

import java.util.List;

final class TempleFlightScenes {

    private TempleFlightScenes() {
    }

    private record Stage(Vec3 altar, Vec3 out, Vec3 side) {

        private static Stage of(BlockPos altar, Direction out) {
            return of(Vec3.atBottomCenterOf(altar), out);
        }

        private static Stage of(Vec3 origin, Direction out) {
            Vec3 way = Vec3.atLowerCornerOf(out.getNormal());
            return new Stage(origin, way, new Vec3(-way.z, 0.0, way.x));
        }

        private Vec3 at(double forward, double up, double across) {
            return altar.add(out.scale(forward)).add(side.scale(across)).add(0.0, up, 0.0);
        }
    }

    private static OWCinematic.Builder from(OWCinematic.Builder film, Vec3 eye, Vec3 target) {
        return film.from(eye.x, eye.y, eye.z).lookAt(target.x, target.y, target.z);
    }

    private static OWCinematic.Builder cut(OWCinematic.Builder film, Vec3 eye, Vec3 target) {
        return film.cut(eye.x, eye.y, eye.z).lookAt(target.x, target.y, target.z);
    }

    private static OWCinematic.Builder to(OWCinematic.Builder film, double seconds, Vec3 eye, Vec3 target) {
        return film.to(seconds, eye.x, eye.y, eye.z).lookAt(target.x, target.y, target.z);
    }

    private static void line(OWCinematic.Builder film, String key, double delay, double seconds) {
        film.after(delay).caption(Component.translatable(key).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), seconds);
    }

    private static void speak(OWCinematic.Builder film, ServerLevel level, Vec3 lips, Direction out, String key, double delay, double seconds) {
        line(film, key, delay, seconds);
        film.after(delay).run(viewer -> TempleIdolVoice.speak(level, lips, out, seconds));
    }

    static void sanctum(BlockPos altar, Vec3 lips, Direction out, List<ServerPlayer> audience) {
        Stage stage = Stage.of(altar, out);
        Stage face = Stage.of(lips, out);
        OWCinematic.Builder film = OWCinematic.create("temple_sanctum");
        from(film, stage.at(38.0, 20.0, 0.0), face.at(0.0, 16.0, 0.0)).sound(SoundEvents.WARDEN_HEARTBEAT, 1.6, 0.5);
        to(film, 4.4, stage.at(22.0, 14.0, -4.0), face.at(0.0, 16.0, 0.0)).sound(SoundEvents.WARDEN_HEARTBEAT, 1.6, 0.5);
        cut(film, stage.at(3.4, 1.8, 2.2), stage.at(0.0, 1.3, 0.0));
        to(film, 2.2, stage.at(2.6, 1.6, 0.8), stage.at(0.0, 1.3, 0.0));
        cut(film, face.at(15.0, 2.0, -9.0), face.at(0.0, 16.0, 0.0)).lowTitle("owquests.temple.scene.sanctum", null, 3.6);
        to(film, 4.0, face.at(21.0, 15.0, 5.0), face.at(0.0, 16.5, 0.0)).sound(SoundEvents.WARDEN_AMBIENT, 1.4, 0.5);
        speak(film, audience.getFirst().serverLevel(), lips, out, "owquests.temple.voice.sanctum", 0.4, 2.8);
        to(film, 3.6, face.at(23.0, 16.0, 0.0), face.at(0.0, 16.5, 0.0));
        OWCinematics.play(audience, film.avoidWalls().fadeIn(0.6).fadeOut(0.7).build());
    }

    static void tear(TempleSerpent serpent, BlockPos altar, Direction out, ServerPlayer thief, Runnable take, Runnable flee) {
        Stage stage = Stage.of(altar, out);
        Stage face = Stage.of(serpent.lips(), out);
        OWCinematic.Builder film = OWCinematic.create("temple_tear");
        from(film, stage.at(3.6, 2.6, 2.2), stage.at(0.0, 1.3, 0.0));
        film.after(1.2).run(viewer -> take.run()).after(1.2).shake(1.0, 0.9).after(1.2).sound(SoundEvents.BEACON_DEACTIVATE, 2.0, 0.5);
        to(film, 2.4, stage.at(2.6, 1.9, 0.6), stage.at(0.0, 1.3, 0.0));
        cut(film, face.at(24.0, 14.0, 0.0), face.at(0.0, 15.5, 0.0)).shake(0.6, 2.2);
        speak(film, thief.serverLevel(), serpent.lips(), out, "owquests.temple.voice.tear_1", 0.3, 1.8);
        to(film, 2.2, face.at(17.0, 14.0, 0.0), face.at(0.0, 15.0, 0.0));
        mouth(film, face, serpent);
        serpent(film, face, serpent);
        cut(film, face.at(17.0, 7.0, -10.0), face.at(0.0, 5.0, 0.0)).shake(1.8, 3.2).run(viewer -> serpent.collapse());
        speak(film, thief.serverLevel(), serpent.lips(), out, "owquests.temple.voice.tear_2", 0.2, 2.8);
        film.after(1.6).run(viewer -> serpent.bury());
        Vec3 dust = face.at(3.0, 5.0, 0.0);
        film.after(0.3).particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, dust.x, dust.y, dust.z, 60, 6.0);
        to(film, 3.4, face.at(21.0, 8.0, 4.0), face.at(0.0, 6.0, 0.0));
        Vec3 way = stage.at(40.0, 19.0, 0.0);
        cut(film, stage.at(10.0, 5.0, -5.0), way).shake(1.8, 3.2).sound(OWSounds.MINI_EARTHQUAKE, 1.0, 0.8);
        film.after(0.5).particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, way.x, way.y + 2.0, way.z, 60, 3.0);
        speak(film, thief.serverLevel(), serpent.lips(), out, "owquests.temple.voice.tear_3", 0.1, 3.0);
        to(film, 3.0, stage.at(26.0, 16.0, 0.0), stage.at(44.0, 18.5, 0.0)).ease(OWEasing.IN);
        film.run(viewer -> flee.run());
        OWCinematics.play(thief, film.avoidWalls().fadeIn(0.4).fadeOut(0.6).build());
    }

    private static void mouth(OWCinematic.Builder film, Stage face, TempleSerpent serpent) {
        cut(film, face.at(12.0, 2.4, 5.5), face.at(0.8, 4.6, 0.0)).shake(1.0, 3.6).after(0.2).run(viewer -> serpent.openMouth());
        Vec3 chin = face.at(1.5, 0.4, 0.0);
        film.after(0.4).particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, chin.x, chin.y, chin.z, 30, 4.0);
        film.after(3.0).sound(OWSounds.CHAMELEON_HISS, 2.4, 0.45);
        to(film, 4.2, face.at(8.0, 1.6, 1.5), face.at(0.8, 2.6, 0.0));
    }

    private static void serpent(OWCinematic.Builder film, Stage face, TempleSerpent serpent) {
        double roar = BasiliskEntity.ROAR_TICK / 20.0;
        cut(film, face.at(6.0, 1.0, -2.4), face.at(-1.0, 1.7, 0.0)).run(viewer -> serpent.release());
        film.after(0.2).sound(OWSounds.BOA_SLITHER, 2.6, 0.5).after(1.6).sound(OWSounds.BOA_SLITHER, 2.6, 0.45);
        to(film, 3.4, face.at(4.8, 1.5, -2.8), face.at(1.2, 2.8, 0.0));
        cut(film, face.at(7.8, 2.4, 2.2), face.at(0.6, 2.9, 0.0)).after(0.5).sound(OWSounds.BOA_IDLE_2, 2.4, 0.5);
        to(film, roar - 3.9, face.at(6.2, 2.4, 1.2), face.at(0.6, 3.0, 0.0));
        cut(film, face.at(7.4, 1.0, 1.0), face.at(1.2, 3.6, 0.0)).after(0.45).shake(2.2, 1.5).after(0.45).sound(SoundEvents.RAVAGER_ROAR, 3.0, 0.5).after(0.45).sound(OWSounds.CHAMELEON_HISS, 2.6, 0.35);
        to(film, 2.1, face.at(8.2, 0.9, 0.6), face.at(1.6, 3.8, 0.0));
    }

    static void ruin(Vec3 spot, ServerPlayer player) {
        Vec3 runner = player.position();
        Vec3 way = runner.subtract(spot).multiply(1.0, 0.0, 1.0).normalize();
        Vec3 side = new Vec3(-way.z, 0.0, way.x);
        Vec3 fall = spot.add(0.0, 2.0, 0.0);
        OWCinematic.Builder film = OWCinematic.create("temple_ruin");
        from(film, runner.add(way.scale(2.5)).add(side.scale(1.4)).add(0.0, 1.4, 0.0), fall).shake(1.8, 2.0).sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 2.0, 0.4);
        to(film, 1.7, runner.add(way.scale(3.6)).add(side.scale(0.8)).add(0.0, 1.8, 0.0), fall);
        OWCinematics.play(player, film.avoidWalls().fadeIn(0.0).flyBackToPlayer(0.4).build());
    }

    static void breach(List<BlockPos> hole, @Nullable Vec3 boulder, ServerPlayer player, Runnable giveWay) {
        AABB wall = hole.stream().map(AABB::new).reduce(AABB::minmax).orElseThrow();
        Vec3 center = wall.getCenter();
        Vec3 toPlayer = player.position().subtract(center);
        Vec3 out = wall.getXsize() > wall.getZsize() ? new Vec3(0.0, 0.0, toPlayer.z < 0.0 ? -1.0 : 1.0) : new Vec3(toPlayer.x < 0.0 ? -1.0 : 1.0, 0.0, 0.0);
        Vec3 side = new Vec3(-out.z, 0.0, out.x);
        Vec3 eye = new Vec3(center.x, player.getEyeY() + 0.3, center.z);
        OWCinematic.Builder film = OWCinematic.create("temple_breach");
        Vec3 first = eye.add(out.scale(8.0)).add(side.scale(2.2)).add(0.0, 0.8, 0.0);
        if (boulder == null) from(film, first, center);
        else {
            Vec3 aside = player.position().subtract(boulder).multiply(1.0, 0.0, 1.0).normalize();
            Vec3 watch = boulder.add(aside.scale(7.5)).add(0.0, -0.4, 0.0);
            from(film, watch, boulder).shake(1.4, 1.2).sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 2.0, 0.4);
            to(film, 1.5, watch.add(aside.scale(0.8)), boulder);
            cut(film, first, center);
        }
        film.after(0.35).run(viewer -> giveWay.run()).after(0.35).shake(1.6, 1.0).after(0.35).sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.6, 0.7);
        film.after(0.5).caption(Component.translatable("owquests.temple.hint.updraft"), 3.4);
        to(film, 2.0, eye.add(out.scale(5.0)).add(side.scale(0.8)), center);
        to(film, 2.0, eye.add(out.scale(1.8)), center.add(out.scale(-2.0)).add(0.0, 7.0, 0.0));
        OWCinematics.play(player, film.avoidWalls().fadeIn(0.2).flyBackToPlayer(0.5).build());
    }

    static void boulder(Vec3 center, Direction out, ServerPlayer player) {
        Vec3 way = Vec3.atLowerCornerOf(out.getNormal());
        Vec3 side = new Vec3(-way.z, 0.0, way.x);
        Vec3 low = center.add(way.scale(8.0)).add(side.scale(1.5)).add(0.0, -2.2, 0.0);
        Vec3 back = center.add(way.scale(10.5)).add(side.scale(-1.0)).add(0.0, -1.9, 0.0);
        OWCinematic.Builder film = OWCinematic.create("temple_boulder");
        from(film, low, center).shake(1.6, 2.4);
        to(film, 2.0, back, center.add(way.scale(1.5)));
        OWCinematics.play(player, film.fadeIn(0.0).flyBackToPlayer(0.5).build());
    }
}
