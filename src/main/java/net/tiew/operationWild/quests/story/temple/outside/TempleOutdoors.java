package net.tiew.operationWild.quests.story.temple.outside;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.tiew.operationWild.entity.misc.CollectorEntity;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.StoryDialoguePacket;
import net.tiew.operationWild.quests.story.temple.OWTempleRun;
import net.tiew.operationWild.quests.story.temple.OWTempleStage;
import net.tiew.operationWild.quests.story.temple.build.TempleCanvas;
import net.tiew.operationWild.quests.story.temple.build.TempleFrame;
import net.tiew.operationWild.quests.story.temple.build.TempleGround;
import net.tiew.operationWild.quests.story.temple.build.TemplePlan;
import net.tiew.operationWild.quests.story.temple.build.TempleWorks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class TempleOutdoors {

    private enum Speech {
        MEET(5), WAITING(1), REWARD(4), AFTER(1);

        private final int lines;

        Speech(int lines) {
            this.lines = lines;
        }
    }

    public static final int CLUES = 3;
    private static final int CAMP_DISTANCE = 270;
    private static final int LAIR_DISTANCE = 230;
    private static final int CAMP_SEEN = 26;
    private static final int PEOPLE_RANGE = 70;
    private static final int SMOKE_RANGE = 460;
    private static final double TALK_RANGE = 7.0;

    private final OWTempleRun run;
    private final TempleFrame frame;
    private final TempleHunt hunt;
    private @Nullable CompletableFuture<TempleCanvas> drawing;

    public TempleOutdoors(OWTempleRun run, TempleFrame frame) {
        this.run = run;
        this.frame = frame;
        this.hunt = new TempleHunt(run);
    }

    public TempleHunt hunt() {
        return hunt;
    }

    public boolean isReady() {
        return run.works().isDone("camp");
    }

    public @Nullable BlockPos camp() {
        return run.state().place("camp");
    }

    private TempleFrame campFrame() {
        return new TempleFrame(camp(), Direction.SOUTH);
    }

    public int cluesFound() {
        return run.value("clue");
    }

    public void tick(ServerPlayer player) {
        if (camp() == null) choosePlaces();
        construct();
        if (!run.works().isDone("camp")) return;
        people(player);
        smoke(player);
        if (run.stage().before(OWTempleStage.MEET_COLLECTOR) && player.blockPosition().closerThan(camp(), CAMP_SEEN)) {
            run.advanceTo(player, OWTempleStage.MEET_COLLECTOR);
            run.checkpoint(player, campFrame().at(-15, 0, 0));
        }
        hunt.tick(player);
    }

    private void people(ServerPlayer player) {
        if (run.time() % 40 != 0 || !player.blockPosition().closerThan(camp(), PEOPLE_RANGE)) return;
        if (run.value("people") == 0) {
            run.value("people", 1);
            TempleCamp.populate(run.level(), campFrame());
        }
        TempleCamp.keepTogether(run.level(), campFrame());
    }

    private void smoke(ServerPlayer player) {
        if (run.time() % 5 != 0 || run.stage() != OWTempleStage.FIND_CAMP || !player.blockPosition().closerThan(camp(), SMOKE_RANGE)) return;
        for (int i = 0; i < 4; i++) {
            run.level().sendParticles(player, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, camp().getX() + 0.5, camp().getY() + 4 + i * 9, camp().getZ() + 0.5, 1, 0.6, 2.5, 0.6, 0.01);
        }
    }

    private void construct() {
        if (run.works().isDone("camp") || run.works().isQueued("camp")) return;
        if (drawing == null) {
            sampleCamp();
            return;
        }
        if (drawing.isDone()) run.works().add("camp", drawing.join());
    }

    private void sampleCamp() {
        TempleFrame rough = campFrame();
        if (!TempleWorks.isLoaded(run.level(), rough.at(-TempleCamp.REACH, 0, -TempleCamp.REACH), rough.at(TempleCamp.REACH, 0, TempleCamp.REACH))) return;
        TempleGround probe = TempleGround.sample(run.level(), rough, -10, -10, 10, 10);
        long sum = 0;
        for (int f = -10; f <= 10; f++) {
            for (int r = -10; r <= 10; r++) sum += probe.height(f, r);
        }
        run.state().place("camp", camp().above((int) Math.round(sum / 441.0)));
        TempleFrame settled = campFrame();
        TempleGround ground = TempleGround.sample(run.level(), settled, -TempleCamp.REACH, -TempleCamp.REACH, TempleCamp.REACH, TempleCamp.REACH);
        drawing = CompletableFuture.supplyAsync(() -> {
            TempleCanvas canvas = new TempleCanvas();
            TempleCamp.build(new TemplePlan(canvas, settled), ground);
            return canvas;
        });
    }

    private void choosePlaces() {
        BlockPos camp = choose(frame.origin(), CAMP_DISTANCE, 25, 230, 12);
        BlockPos lair = choose(camp, LAIR_DISTANCE, 25, 200, 9);
        for (int i = 0; i < CLUES; i++) {
            double part = (i + 1.0) / (CLUES + 1.0);
            double bend = (i % 2 == 0 ? 14.0 : -14.0) / LAIR_DISTANCE;
            int dx = lair.getX() - camp.getX();
            int dz = lair.getZ() - camp.getZ();
            BlockPos clue = camp.offset((int) (dx * part - dz * bend), 0, (int) (dz * part + dx * bend));
            run.state().place("clue_" + i, clue.atY(height(clue.getX(), clue.getZ())));
        }
        run.state().place("lair", lair);
        run.state().place("camp", camp);
    }

    private BlockPos choose(BlockPos around, int distance, int spread, int clearance, int reach) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int ring = 0; ring < 3; ring++) {
            for (int i = 0; i < 24; i++) {
                double angle = Math.PI * 2.0 * i / 24.0;
                double away = distance + (ring - 1) * spread;
                int x = around.getX() + (int) (Math.cos(angle) * away);
                int z = around.getZ() + (int) (Math.sin(angle) * away);
                double score = score(x, z, clearance, reach);
                if (score >= bestScore) continue;
                bestScore = score;
                best = new BlockPos(x, height(x, z), z);
            }
        }
        return best != null ? best : around.offset(0, 0, distance);
    }

    private double score(int x, int z, int clearance, int reach) {
        double score = 0.0;
        int center = height(x, z);
        int sea = run.level().getSeaLevel();
        for (int[] side : new int[][]{{0, 0}, {reach, 0}, {-reach, 0}, {0, reach}, {0, -reach}}) {
            int y = height(x + side[0], z + side[1]);
            score += Math.abs(y - center) * 2.0;
            if (y <= sea) score += 200.0;
        }
        AABB temple = run.bounds();
        if (temple.inflate(24.0).contains(x + 0.5, temple.getCenter().y, z + 0.5)) score += 400.0;
        double toDoor = Math.sqrt(frame.origin().distToCenterSqr(x, frame.origin().getY(), z));
        if (toDoor < clearance) score += (clearance - toDoor) * 3.0;
        if (camp() != null && camp().closerThan(new BlockPos(x, camp().getY(), z), 120.0)) score += 300.0;
        return score;
    }

    private int height(int x, int z) {
        ChunkGenerator generator = run.level().getChunkSource().getGenerator();
        return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, run.level(), run.level().getChunkSource().randomState());
    }

    public Optional<BlockPos> target() {
        if (camp() == null) return Optional.empty();
        return switch (run.stage()) {
            case TRACK_TIGER -> Optional.ofNullable(run.state().place("clue_" + cluesFound()));
            case SLAY_TIGER -> Optional.ofNullable(run.state().place("lair"));
            case FIND_CAMP -> Optional.of(campFrame().at(-15, 0, 0));
            default -> Optional.of(TempleCamp.collectorSpot(campFrame()));
        };
    }

    public boolean isProtected(BlockPos pos) {
        BlockPos camp = camp();
        return camp != null && camp.atY(pos.getY()).closerThan(pos, TempleCamp.RADIUS + 3);
    }

    public boolean talk(ServerPlayer player, Entity target) {
        if (!(target instanceof CollectorEntity)) return false;
        List<Component> lines = new ArrayList<>();
        Speech speech = speech();
        for (int i = 1; i <= speech.lines; i++) lines.add(Component.translatable("owquests.temple.collector." + speech.name().toLowerCase(Locale.ROOT) + "." + i));
        OWNetworkHandler.sendToClient(new StoryDialoguePacket(target.getId(), target.getDisplayName(), lines), player);
        return true;
    }

    private Speech speech() {
        return switch (run.stage()) {
            case REACH_TEMPLE, INSPECT_DOOR, FIND_CAMP, MEET_COLLECTOR -> Speech.MEET;
            case TRACK_TIGER, SLAY_TIGER -> Speech.WAITING;
            case RETURN_TO_COLLECTOR -> Speech.REWARD;
            default -> Speech.AFTER;
        };
    }

    public void heard(ServerPlayer player, int speaker) {
        if (!(run.level().getEntity(speaker) instanceof CollectorEntity collector) || collector.distanceTo(player) > TALK_RANGE * 2.0) return;
        if (run.stage().before(OWTempleStage.TRACK_TIGER)) {
            run.advanceTo(player, OWTempleStage.TRACK_TIGER);
            return;
        }
        if (run.stage() != OWTempleStage.RETURN_TO_COLLECTOR) return;
        reward(player);
    }

    public void reward(ServerPlayer player) {
        player.getInventory().placeItemBackInInventory(new ItemStack(OWItems.RUNE_JAGUAR.get()));
        player.getInventory().placeItemBackInInventory(new ItemStack(OWItems.RUNE_SERPENT.get()));
        run.advanceTo(player, OWTempleStage.OPEN_DOOR);
        run.hint(player, "owquests.temple.hint.runes");
    }
}
