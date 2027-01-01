package net.tiew.operationWild.block.custom;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.cinematic.OWCinematics;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.misc.TempleBoulderEntity;
import net.tiew.operationWild.entity.misc.TempleRubbleEntity;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.packets.to_client.StoryShakePacket;
import net.tiew.operationWild.particle.OWParticles;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleFlight {

    private static final double BOULDER_FROM = 64.0;
    private static final double BOULDER_WAKES = 80.0;
    private static final double BOULDER_BEHIND = 16.0;
    private static final double CRUSH = 3.9;
    private static final double SLOW = 0.17;
    private static final double CRUISE = 0.245;
    private static final double FAST = 0.32;
    private static final double CREEP = 0.04;
    private static final double SINK = 0.7;
    private static final int GROUND_SCAN = 16;
    private static final int BURIED_TICKS = 1500;
    private static final int HURRY_TICKS = 1200;
    private static final int FAULT_TICKS = 4;
    private static final int DROP_TICKS = 5;
    private static final int DROP_HEIGHT = 9;
    private static final int SURFACE = 30;
    private static final double LEASH = 7.0;
    private static final int GRACE_TICKS = 70;
    private static final int SWIM_TICKS = 20;
    private static final int SHAFT_DEPTH = 2;
    private static final int LID_AHEAD = 14;
    private static final double SHAFT_MOUTH = 4.0;
    private static final double UNDERTOW = 11.0;
    private static final double PULL = 0.24;
    private static final double PURSUIT = 0.05;
    private static final double CLOSE = 4.0;
    private static final int CLOUD_AHEAD = 2;
    private static final double BURIED = 1.2;
    private static final double ALTAR_ROOM = 20.0;
    private static final double SWALLOWED = 2.2;
    private static final double SAME_STEP = 1.1;
    private static final int WEDGED_TICKS = 24;
    private static final int RUMBLE_TICKS = 190;
    private static final int CRACK_TICKS = 5;
    private static final int EXIT_CHECK_TICKS = 20;
    private static final double LOST_BOULDER = 40.0;
    private static final int DAM_ACROSS = 24;
    private static final int DAM_HIGH = 10;
    private static final List<Run> RUNS = new ArrayList<>();

    private TempleFlight() {
    }

    public static void discover(BlockPos altar, BlockState state, List<ServerPlayer> newcomers) {
        Direction out = state.getValue(TempleAltarBlock.FACING);
        TempleFlightScenes.sanctum(altar, new TempleSerpent(newcomers.getFirst().serverLevel(), altar, out).lips(), out, newcomers);
    }

    static void begin(ServerLevel level, BlockPos altar, ServerPlayer thief) {
        if (RUNS.stream().anyMatch(run -> run.level == level && run.altar.equals(altar))) return;
        Direction out = level.getBlockState(altar).getValue(TempleAltarBlock.FACING);
        Run run = new Run(level, altar, out, thief.getUUID());
        RUNS.add(run);
        TempleFlightScenes.tear(run.serpent, altar, out, thief, () -> {
            level.setBlock(altar, level.getBlockState(altar).setValue(TempleAltarBlock.TEAR, false), Block.UPDATE_ALL);
            loseTear(thief);
            thief.getInventory().add(new ItemStack(OWItems.OBSIDIAN_TEAR.get()));
        }, run::start);
    }

    static void loseTear(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(OWItems.OBSIDIAN_TEAR.get())) player.getInventory().setItem(slot, ItemStack.EMPTY);
        }
    }

    static void fell(ServerPlayer player) {
        RUNS.stream().filter(run -> run.runner.equals(player.getUUID())).forEach(Run::rest);
    }

    static void shake(ServerPlayer player, double strength, int ticks) {
        PacketDistributor.sendToPlayer(player, new StoryShakePacket((float) strength, ticks));
    }

    private record Fall(TempleRubbleEntity stone, BlockPos landing, int at) {
    }

    private static final class Run {
        private final ServerLevel level;
        private final BlockPos altar;
        private final Direction out;
        private final UUID runner;
        private final TempleSerpent serpent;
        private final TempleRuin ruin;
        private final List<Fall> falls = new ArrayList<>();
        private final List<Vec3> trail = new ArrayList<>();
        private @Nullable TempleBoulderEntity boulder;
        private @Nullable BlockPos last;
        private @Nullable BlockPos dam;
        private boolean started;
        private boolean rolled;
        private boolean freed;
        private int wedged;
        private boolean filmed;
        private double along;
        private double height;
        private double front = -LEASH;
        private double gap = LEASH;
        private boolean breached;
        private boolean glanced;
        private int ruined = Integer.MIN_VALUE;
        private int clock;
        private int grace;
        private @Nullable Vec3 shaft;
        private int age;

        private Run(ServerLevel level, BlockPos altar, Direction out, UUID runner) {
            this.level = level;
            this.altar = altar;
            this.out = out;
            this.runner = runner;
            this.serpent = new TempleSerpent(level, altar, out);
            this.ruin = new TempleRuin(level);
        }

        private void start() {
            if (started || !(level.getPlayerByUUID(runner) instanceof ServerPlayer player)) return;
            started = true;
            TempleRevival.remember(player, altar.relative(out, 5).below(2));
            player.displayClientMessage(Component.translatable("owquests.temple.hint.run"), true);
            shake(player, 1.6, 50);
            rumble(player);
        }

        private boolean tick() {
            age++;
            land();
            if (!(level.getPlayerByUUID(runner) instanceof ServerPlayer player) || !player.isAlive()) return give();
            if (OWCinematics.isWatching(player)) {
                if (boulder != null && !rolled) roll(CREEP);
                else if (glanced && !trail.isEmpty()) ruin.smoke(cloud(), player);
                return false;
            }
            if (!started) start();
            if (player.getY() > altar.getY() + SURFACE && level.canSeeSky(player.blockPosition().above())) {
                stopBoulder();
                if (level.players().size() > 1) ruin.undo();
                TempleFarewell.begin(level, player, Vec3.atLowerCornerOf(out.getNormal()));
                return true;
            }
            BlockPos point = TempleRevival.last(player);
            clock = point != null && point.equals(last) ? clock + 1 : 0;
            last = point;
            if (clock == HURRY_TICKS) player.displayClientMessage(Component.translatable("owquests.temple.hurry"), true);
            if (clock > BURIED_TICKS && TempleGates.plays(player)) {
                TempleRevival.fall(player);
                return false;
            }
            carry(player);
            if (grace > 0) grace--;
            else if (pursue(player)) return false;
            if (!freed && age % EXIT_CHECK_TICKS == 0) freed = TempleThreshold.release(level, player.blockPosition()) != null;
            if (rolled && !breached && ++wedged > WEDGED_TICKS && age % FAULT_TICKS == 0) breach(player);
            tremble(player);
            chase(player);
            return false;
        }

        private boolean pursue(ServerPlayer player) {
            Vec3 here = player.position();
            boolean swallowed = isSwallowed(here);
            retrace(here);
            if (trail.isEmpty() || here.distanceTo(trail.getLast()) >= 1.0) trail.add(here);
            double before = gap;
            front = Math.max(front + PURSUIT, trail.size() - 1 - LEASH);
            gap = trail.size() - 1 - front;
            if (before > CLOSE && gap <= CLOSE) player.displayClientMessage(Component.translatable("owquests.temple.hurry"), true);
            collapse(player);
            chill(player);
            if (!swallowed && gap > BURIED || !TempleGates.plays(player)) return false;
            TempleRevival.fall(player);
            player.displayClientMessage(Component.translatable("owquests.temple.hint.buried"), true);
            return true;
        }

        private void retrace(Vec3 here) {
            for (int i = Math.max(0, Mth.ceil(front)); i < trail.size() - 1; i++) {
                if (here.distanceTo(trail.get(i)) > SAME_STEP) continue;
                trail.subList(i + 1, trail.size()).clear();
                return;
            }
        }

        private boolean isSwallowed(Vec3 here) {
            if (boulder != null || trail.isEmpty()) return false;
            if (front < 0.0) {
                Vec3 beyond = here.subtract(ruins());
                return beyond.x * out.getStepX() + beyond.z * out.getStepZ() < 0.0;
            }
            if (along(trail.getFirst()) < ALTAR_ROOM && along(here) < along(trail.getFirst())) return true;
            for (int i = 0; i <= Math.min((int) front, trail.size() - 1); i++) {
                Vec3 way = here.subtract(trail.get(i));
                if (way.horizontalDistance() < SWALLOWED && Math.abs(way.y) < SWALLOWED) return true;
            }
            return false;
        }

        private void rumble(ServerPlayer player) {
            player.playNotifySound(OWSounds.MINI_EARTHQUAKE.get(), SoundSource.HOSTILE, 0.9F, 0.75F);
        }

        private void collapse(ServerPlayer player) {
            ruin.tick(player.position());
            if (trail.isEmpty()) return;
            int at = Math.min(Mth.floor(front), trail.size() - 1);
            Vec3 spot = ruins();
            if (boulder != null) return;
            if (age % 2 == 0) ruin.smoke(cloud(), player);
            if (age % CRACK_TICKS == 0) ruin.crack(player);
            if (at == ruined) return;
            ruined = at;
            ruin.advance(spot, player);
            if (glanced || front < 0.0 || gap > LEASH || player.position().distanceTo(spot) < CLOSE) return;
            glanced = true;
            TempleFlightScenes.ruin(spot, player);
        }

        private Vec3 cloud() {
            return front + CLOUD_AHEAD < 0.0 ? ruins() : trail.get(Math.clamp((int) front + CLOUD_AHEAD, 0, trail.size() - 1));
        }

        private Vec3 ruins() {
            return front >= 0.0 ? trail.get(Math.min((int) front, trail.size() - 1)) : trail.getFirst().add(Vec3.atLowerCornerOf(out.getNormal()).scale(front));
        }

        private void chill(ServerPlayer player) {
            if (boulder != null || trail.isEmpty() || age % 2 != 0) return;
            Vec3 back = ruins();
            Vec3 way = player.position().subtract(back);
            if (way.lengthSqr() < 1.0) return;
            Vec3 blow = way.normalize().scale(0.45);
            for (int i = 0; i < (gap < CLOSE ? 6 : 2); i++) {
                Vec3 from = player.getEyePosition().subtract(blow.scale(5.0)).add((level.random.nextDouble() - 0.5) * 3.0, (level.random.nextDouble() - 0.5) * 2.0, (level.random.nextDouble() - 0.5) * 3.0);
                level.sendParticles(player, ParticleTypes.CLOUD, true, from.x, from.y, from.z, 0, blow.x, blow.y, blow.z, 1.0);
            }
            if (age % 6 != 0) return;
            Vec3 heels = player.position().add(way.normalize().scale(-1.5));
            level.sendParticles(player, ParticleTypes.CAMPFIRE_COSY_SMOKE, true, heels.x, heels.y + 1.2, heels.z, 0, blow.x * 0.6, 0.02, blow.z * 0.6, 1.0);
        }

        private void breach(ServerPlayer player) {
            List<BlockPos> hole = TempleFaultBlock.find(level, player.blockPosition());
            if (hole.isEmpty()) return;
            breached = true;
            shaft = shaft(hole);
            List<BlockPos> raised = TempleGates.raised(level, player.blockPosition(), DAM_ACROSS, DAM_HIGH);
            if (!raised.isEmpty()) {
                dam = raised.getFirst();
                TempleGates.lower(level, dam);
            }
            Vec3 stuck = boulder != null ? boulder.position() : null;
            TempleFlightScenes.breach(hole, stuck, player, () -> TempleFaultBlock.giveWay(level, hole));
            outrun();
        }

        private @Nullable Vec3 shaft(List<BlockPos> hole) {
            List<BlockPos> column = new ArrayList<>();
            for (BlockPos pos : hole) {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    if (level.getBlockState(pos.relative(side)).is(Blocks.BUBBLE_COLUMN)) column.add(pos.relative(side, SHAFT_DEPTH));
                }
            }
            return column.stream().map(Vec3::atCenterOf).reduce(Vec3::add).map(sum -> sum.scale(1.0 / column.size())).orElse(null);
        }

        private void carry(ServerPlayer player) {
            if (shaft == null || !player.isInWater() || !TempleGates.plays(player)) return;
            grace = Math.max(grace, SWIM_TICKS);
            Vec3 way = shaft.subtract(player.position());
            if (way.y < -SHAFT_MOUTH || way.length() > UNDERTOW || way.horizontalDistance() < 0.8) return;
            Vec3 pull = way.multiply(1.0, 0.0, 1.0).normalize().scale(PULL);
            Vec3 speed = player.getKnownMovement();
            player.setDeltaMovement(pull.x, Math.max(speed.y, 0.05), pull.z);
            player.hurtMarked = true;
        }

        private void outrun() {
            trail.clear();
            front = -LEASH;
            gap = LEASH;
            ruined = Integer.MIN_VALUE;
            grace = GRACE_TICKS;
            ruin.undo();
        }

        private boolean give() {
            stopBoulder();
            ruin.undo();
            if (dam != null) TempleGates.raise(level, dam);
            serpent.undo();
            falls.forEach(fall -> fall.stone.discard());
            if (level.getBlockState(altar).getBlock() instanceof TempleAltarBlock) level.setBlock(altar, level.getBlockState(altar).setValue(TempleAltarBlock.TEAR, true), Block.UPDATE_ALL);
            return true;
        }

        private void rest() {
            clock = 0;
            outrun();
            stopBoulder();
            if (!breached) rolled = false;
        }

        private void stopBoulder() {
            if (boulder != null) boulder.discard();
            boulder = null;
        }

        private void tremble(ServerPlayer player) {
            boolean late = clock > HURRY_TICKS || gap < CLOSE;
            if (age % 10 == 0) shake(player, late ? 1.1 : 0.4, 12);
            if (age % RUMBLE_TICKS == 0) rumble(player);
            if (age % 4 == 0) {
                Vec3 ahead = player.position().add(player.getLookAngle().multiply(8.0, 0.0, 8.0));
                level.sendParticles(player, ParticleTypes.WHITE_ASH, true, ahead.x, ahead.y + 3.0, ahead.z, 30, 7.0, 3.0, 7.0, 0.0);
                level.sendParticles(player, ParticleTypes.CAMPFIRE_COSY_SMOKE, true, ahead.x, ahead.y + 4.0, ahead.z, 1, 5.0, 2.0, 5.0, 0.01);
            }
            if (age % (late ? 4 : DROP_TICKS) == 0) drop(player);
        }

        private void drop(ServerPlayer player) {
            Vec3 way = player.getKnownMovement().multiply(1.0, 0.0, 1.0);
            Vec3 lead = way.lengthSqr() > 0.001 ? way.normalize() : Vec3.ZERO;
            Vec3 spot = player.position().add(lead.scale(3.0 + level.random.nextDouble() * 9.0)).add((level.random.nextDouble() - 0.5) * 9.0, 0.0, (level.random.nextDouble() - 0.5) * 9.0);
            drop(spot);
        }

        private void drop(Vec3 spot) {
            BlockPos floor = BlockPos.containing(spot.x, spot.y + 1.0, spot.z);
            if (!level.getBlockState(floor).isAir()) return;
            BlockPos top = floor;
            while (top.getY() < floor.getY() + DROP_HEIGHT && level.getBlockState(top.above()).isAir()) top = top.above();
            while (level.getBlockState(floor.below()).isAir() && floor.getY() > top.getY() - DROP_HEIGHT * 2) floor = floor.below();
            if (top.getY() - floor.getY() < 3) return;
            TempleRubbleEntity stone = TempleRubbleEntity.fall(level, Vec3.atCenterOf(top), floor.getY(), 0.6F + level.random.nextFloat() * 0.6F);
            falls.add(new Fall(stone, floor, age + stone.ticksToGround()));
        }

        private void land() {
            for (Iterator<Fall> iterator = falls.iterator(); iterator.hasNext(); ) {
                Fall fall = iterator.next();
                if (age < fall.at) continue;
                Vec3 point = Vec3.atBottomCenterOf(fall.landing);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, OWBlocks.CRACKED_TEMPLE_BRICKS.get().defaultBlockState()), point.x, point.y + 0.3, point.z, 16, 0.4, 0.3, 0.4, 0.1);
                level.sendParticles(OWParticles.TEMPLE_DUST.get(), point.x, point.y + 0.4, point.z, 2, 0.4, 0.2, 0.4, 0.02);
                if (fall.landing.getY() % 2 == 0) level.playSound(null, fall.landing, SoundEvents.DEEPSLATE_BRICKS_FALL, SoundSource.HOSTILE, 1.0F, 0.6F);
                if (level.getPlayerByUUID(runner) instanceof ServerPlayer player && player.distanceToSqr(point) < 2.0) player.hurt(level.damageSources().fallingBlock(fall.stone), 3.0F);
                iterator.remove();
            }
        }

        private double along(Vec3 position) {
            Vec3 way = position.subtract(Vec3.atCenterOf(altar));
            return way.x * out.getStepX() + way.z * out.getStepZ();
        }

        private Vec3 point(double distance, double y) {
            return new Vec3(altar.getX() + 0.5 + out.getStepX() * distance, y, altar.getZ() + 0.5 + out.getStepZ() * distance);
        }

        private void chase(ServerPlayer player) {
            if (rolled) {
                if (boulder != null && player.getY() > boulder.getY() + LOST_BOULDER / 2.0) stopBoulder();
                return;
            }
            double ahead = along(player.position());
            if (boulder == null) {
                if (ahead > BOULDER_WAKES) release(player, Math.max(BOULDER_FROM, ahead - BOULDER_BEHIND));
                return;
            }
            double gap = ahead - along;
            if (gap < -LOST_BOULDER) {
                wedge();
                return;
            }
            roll(gap > 13.0 ? FAST : gap < 7.0 ? SLOW : CRUISE);
            if (boulder == null) return;
            if (age % 6 == 0) {
                shake(player, Math.max(0.2, 1.1 - gap / 20.0), 8);
                level.playSound(null, boulder.blockPosition(), SoundEvents.DEEPSLATE_STEP, SoundSource.HOSTILE, 3.0F, 0.4F);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, OWBlocks.TEMPLE_BRICKS.get().defaultBlockState()), boulder.getX(), boulder.getY() - TempleBoulderEntity.RADIUS + 0.3, boulder.getZ(), 20, 1.6, 0.2, 1.6, 0.1);
            }
            if (TempleGates.plays(player) && player.getBoundingBox().getCenter().distanceTo(boulder.position()) < CRUSH) TempleRevival.fall(player);
        }

        private void release(ServerPlayer player, double start) {
            ruin.undo();
            boulder = OWEntityRegistry.TEMPLE_BOULDER.get().create(level);
            if (boulder == null) return;
            along = start;
            height = ground(start, player.getY() + 14.0);
            boulder.setPos(point(along, height + TempleBoulderEntity.RADIUS));
            level.addFreshEntity(boulder);
            level.playSound(null, boulder.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 3.0F, 0.5F);
            if (!filmed) TempleFlightScenes.boulder(boulder.position(), out, player);
            filmed = true;
        }

        private void roll(double speed) {
            along += speed;
            double floor = Math.max(ground(along, height + 4.0), Math.max(ground(along - 2.0, height + 4.0), ground(along + 2.0, height + 4.0)));
            height = floor > height ? floor : Math.max(floor, height - SINK);
            boulder.setPos(point(along, height + TempleBoulderEntity.RADIUS));
            BlockPos wall = BlockPos.containing(point(along + TempleBoulderEntity.RADIUS, height + TempleBoulderEntity.RADIUS + 1.0));
            if (level.getBlockState(wall).isCollisionShapeFullBlock(level, wall)) wedge();
        }

        private double ground(double distance, double from) {
            BlockPos pos = BlockPos.containing(point(distance, from));
            for (int i = 0; i < GROUND_SCAN; i++) {
                BlockState state = level.getBlockState(pos);
                if (!state.getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) return pos.getY() + 1.0;
                pos = pos.below();
            }
            return from - GROUND_SCAN;
        }

        private void wedge() {
            Vec3 center = boulder.position();
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, OWBlocks.TEMPLE_BRICKS.get().defaultBlockState()), center.x, center.y, center.z, 220, 2.6, 2.6, 2.6, 0.25);
            level.sendParticles(OWParticles.TEMPLE_DUST.get(), center.x, center.y, center.z, 40, 2.8, 2.4, 2.8, 0.06);
            level.playSound(null, boulder.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 4.0F, 0.4F);
            if (level.getPlayerByUUID(runner) instanceof ServerPlayer player) shake(player, 2.2, 22);
            rolled = true;
            wedged = 0;
        }
    }

    private static void surge(ServerLevel level, ServerPlayer player) {
        if (!player.isInWaterOrBubble() || !TempleGates.plays(player)) return;
        BlockPos pos = player.blockPosition();
        if (!level.getBlockState(pos).is(Blocks.BUBBLE_COLUMN) && !level.getBlockState(pos.above()).is(Blocks.BUBBLE_COLUMN)) return;
        for (int i = 0; i < LID_AHEAD && !level.getFluidState(pos).isEmpty(); i++) pos = pos.above();
        if (!(level.getBlockState(pos).getBlock() instanceof TempleFaultBlock)) return;
        TempleFaultBlock.giveWay(level, TempleFaultBlock.find(level, pos));
        shake(player, 1.4, 20);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!RUNS.isEmpty() && event.getLevel() instanceof ServerLevel level) RUNS.removeIf(run -> run.level == level && run.tick());
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        level.players().forEach(player -> surge(level, player));
        TempleFarewell.tick(level);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        RUNS.forEach(Run::give);
        RUNS.clear();
        TempleFarewell.clear();
    }
}
