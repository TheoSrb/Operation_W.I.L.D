package net.tiew.operationWild.quests.story.temple;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematics;
import net.tiew.operationWild.cinematic.OWEasing;
import net.tiew.operationWild.entity.misc.TempleTigerEntity;
import net.tiew.operationWild.quests.story.temple.build.TempleFrame;

public final class OWTempleScenes {

    private static final double LENS = 1.5;
    private static final int LENS_STEPS = 8;

    private final OWTempleRun run;

    OWTempleScenes(OWTempleRun run) {
        this.run = run;
    }

    public boolean isPlaying(ServerPlayer player) {
        return OWCinematics.isWatching(player);
    }

    private static final class Reel {
        private final OWCinematic.Builder film;
        private TempleFrame frame;

        private Reel(String name, TempleFrame frame) {
            this.film = OWCinematic.create(name);
            this.frame = frame;
        }

        private Reel from(double f, double y, double r) {
            Vec3 point = frame.point(f, y, r);
            film.from(point.x, point.y, point.z);
            return this;
        }

        private Reel to(double seconds, double f, double y, double r) {
            Vec3 point = frame.point(f, y, r);
            film.to(seconds, point.x, point.y, point.z);
            return this;
        }

        private Reel look(double f, double y, double r) {
            Vec3 point = frame.point(f, y, r);
            film.lookAt(point.x, point.y, point.z);
            return this;
        }
    }

    public void discovery(ServerPlayer player) {
        Reel reel = new Reel("temple_discovery", run.frame());
        reel.from(-3.5, 2.2, 1).look(2, 13, 0);
        reel.film.sound(SoundEvents.WARDEN_HEARTBEAT, 1.6, 0.6);
        reel.to(2.6, -6.5, 4.5, 0.5).look(2, 14, 0);
        reel.film.sound(SoundEvents.WARDEN_HEARTBEAT, 1.6, 0.6);
        reel.to(4.2, -17, 8, 0).look(2, 11, 0);
        reel.film.fov(82).after(0.2).lowTitle("owquests.quest.buried_temple.title", null, 4.2);
        if (isClear(player, run.frame().point(-17, 8, 0))) reel.film.fadeIn(0.8).flyBackToPlayer(1.3);
        else reel.film.fadeIn(0.8).fadeOut(0.6);
        OWCinematics.play(player, reel.film.build());
    }

    private boolean isClear(ServerPlayer player, Vec3 point) {
        return run.level().clip(new ClipContext(player.getEyePosition(), point, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    public void tiger(ServerPlayer player, TempleTigerEntity tiger) {
        TempleFrame lair = new TempleFrame(tiger.blockPosition(), Direction.NORTH);
        double[][] track = {{-9, 3.5}, {-5.5, -1.8}, {-4.2, -4.4}};
        double height = tiger.getY() + LENS;
        for (int i = 0; i <= LENS_STEPS; i++) {
            double[] from = track[i < LENS_STEPS / 2 ? 0 : 1];
            double[] to = track[i < LENS_STEPS / 2 ? 1 : 2];
            double part = i % (LENS_STEPS / 2) / (LENS_STEPS / 2.0);
            BlockPos spot = BlockPos.containing(lair.point(from[0] + (to[0] - from[0]) * part, 0, from[1] + (to[1] - from[1]) * part));
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) height = Math.max(height, run.level().getHeight(Heightmap.Types.MOTION_BLOCKING, spot.getX() + dx, spot.getZ() + dz) + LENS / 2.0);
            }
        }
        Vec3 far = lair.point(track[0][0], height - tiger.blockPosition().getY(), track[0][1]);
        Vec3 near = lair.point(track[1][0], height - tiger.blockPosition().getY(), track[1][1]);
        Vec3 side = lair.point(track[2][0], height - tiger.blockPosition().getY(), track[2][1]);
        tiger.setNoAi(true);
        OWCinematics.play(player, OWCinematic.create("temple_tiger")
                .from(far.x, far.y, far.z).lookAt(tiger).sound(SoundEvents.WARDEN_HEARTBEAT, 1.6, 0.7)
                .to(2.8, near.x, near.y, near.z).lookAt(tiger)
                .run(viewer -> tiger.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.7F)).shake(1.8, 1.6)
                .lowTitle("entity.ow.temple_tiger", "owquests.temple.hint.tiger_awakes", 2.8)
                .to(2.8, side.x, side.y, side.z).lookAt(tiger).ease(OWEasing.OUT)
                .run(viewer -> tiger.setNoAi(false))
                .fadeIn(0.4).flyBackToPlayer(0.8).build());
    }
}
