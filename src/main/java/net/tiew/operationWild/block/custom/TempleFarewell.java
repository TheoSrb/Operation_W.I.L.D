package net.tiew.operationWild.block.custom;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematics;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.packets.to_client.StoryTumblePacket;
import net.tiew.operationWild.particle.OWParticles;
import net.tiew.operationWild.sound.OWSounds;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class TempleFarewell {

    private static final int DUST_TICKS = 44;
    private static final int RUIN_TICK = 27;
    private static final int LET_GO = 33;
    private static final int IMPACT = 34;
    private static final int ROLL_TICKS = 52;
    private static final int SPIDER_COMES = 108;
    private static final int SPIDER_ARRIVES = 158;
    private static final int SPIDER_LEAVES = 176;
    private static final int OVER = 340;
    private static final int LATEST_START = 100;
    private static final int DOOR_REACH = 18;
    private static final int EDGE_SCAN = 12;
    private static final double RUN = 7.4;
    private static final double BODY = 2.4;
    private static final double FAR_HEIGHT = 36.0;
    private static final double THROW = 0.21;
    private static final double ROLL_DRAG = 0.985;
    private static final double BOUNCE = 0.42;
    private static final double SPIDER_FLIGHT = 0.34;
    private static final double SPIDER_SCALE = 0.75;
    private static final double MOWN_LENGTH = 16.0;
    private static final double MOWN_WIDTH = 7.0;
    private static final int MOWN_HEIGHT = 5;
    private static final List<Farewell> SCENES = new ArrayList<>();

    private TempleFarewell() {
    }

    static void begin(ServerLevel level, ServerPlayer player, Vec3 out) {
        Farewell farewell = new Farewell(level, player, out);
        SCENES.add(farewell);
        farewell.play(player);
    }

    static void tick(ServerLevel level) {
        if (!SCENES.isEmpty()) SCENES.removeIf(scene -> scene.level == level && scene.tick());
    }

    static void clear() {
        SCENES.forEach(Farewell::end);
        SCENES.clear();
    }

    private static final class Farewell {
        private final ServerLevel level;
        private final UUID hero;
        private final Vec3 origin;
        private final Vec3 out;
        private final Vec3 side;
        private final TempleRuin ruin;
        private final List<Vec3> roll = new ArrayList<>();
        private final List<Integer> bounces = new ArrayList<>();
        private final Map<BlockPos, BlockState> mown = new LinkedHashMap<>();
        private @Nullable ItemEntity tear;
        private @Nullable CaveSpider spider;
        private int swapped = -1;
        private int waiting;
        private int ticks = -1;

        private Farewell(ServerLevel level, ServerPlayer player, Vec3 out) {
            this.level = level;
            this.hero = player.getUUID();
            this.out = out;
            this.side = new Vec3(-out.z, 0.0, out.x);
            this.ruin = new TempleRuin(level);
            Vec3 start = settle(player.position());
            double edge = 4.0;
            for (double step = 0.5; step <= EDGE_SCAN; step += 0.25) {
                if (settle(start.add(out.scale(step))).y > start.y - 0.4) continue;
                edge = step;
                break;
            }
            this.origin = start.add(out.scale(edge - BODY));
        }

        private Vec3 at(double forward, double up, double across) {
            return origin.add(out.scale(forward)).add(side.scale(across)).add(0.0, up, 0.0);
        }

        private Vec3 onGround(double forward, double across) {
            return settle(at(forward, 0.0, across));
        }

        private Vec3 settle(Vec3 point) {
            BlockPos pos = BlockPos.containing(point.x, point.y + 0.5, point.z);
            for (int i = 0; i < 6 && !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty(); i++) pos = pos.above();
            for (int i = 0; i < 12 && level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty(); i++) pos = pos.below();
            return new Vec3(point.x, pos.getY(), point.z);
        }

        private void throwTear() {
            Vec3 spot = at(1.5, 0.7, 0.35);
            double speed = THROW;
            double rise = 0.12;
            for (int i = 0; i <= ROLL_TICKS; i++) {
                roll.add(spot);
                rise -= 0.045;
                double ground = settle(spot.add(out.scale(speed))).y;
                double height = spot.y + rise;
                if (height <= ground) {
                    if (rise < -0.09) bounces.add(i);
                    height = ground;
                    rise = rise < -0.09 ? -rise * BOUNCE : 0.0;
                }
                spot = new Vec3(spot.x + out.x * speed, height, spot.z + out.z * speed);
                speed *= ROLL_DRAG;
            }
        }

        private void play(ServerPlayer player) {
            float yaw = (float) (Mth.atan2(out.z, out.x) * Mth.RAD_TO_DEG) - 90.0F;
            player.stopRiding();
            player.setHealth(player.getMaxHealth());
            hold(player);
            TempleRevival.forget(player);
            player.teleportTo(level, origin.x, origin.y, origin.z, yaw, 0.0F);
            player.setDeltaMovement(Vec3.ZERO);
            for (BlockPos gate : TempleGates.raised(level, BlockPos.containing(origin), DOOR_REACH, DOOR_REACH / 2)) TempleGates.lower(level, gate);
            mow();
            throwTear();
            Vec3 rest = roll.getLast();
            Vec3 arch = at(-RUN + 1.5, 1.8, 0.0);
            Vec3 face = at(1.3, 0.35, 0.0);
            Vec3 forest = at(60.0, 4.0, 40.0);
            OWCinematic.Builder film = OWCinematic.create("temple_ending");
            film.from(at(4.6, 0.9, 1.7).x, at(4.6, 0.9, 1.7).y, at(4.6, 0.9, 1.7).z).lookAt(arch.x, arch.y, arch.z).run(viewer -> start()).shake(2.0, 1.6).sound(OWSounds.MINI_EARTHQUAKE, 0.9, 0.8);
            to(film, 1.2, at(3.4, 0.7, 1.4), at(-1.8, 1.1, 0.0));
            cut(film, at(-0.9, 0.9, -3.5), at(-0.6, 0.9, 0.0));
            film.after(0.5).shake(1.6, 0.7);
            to(film, 1.3, at(0.9, 0.55, -3.0), at(1.0, 0.25, 0.0));
            Vec3 below = onGround(9.6, 1.1);
            cut(film, below.add(0.0, 0.7, 0.0), at(2.0, 0.2, 0.2));
            film.after(0.9).caption(Component.translatable("owquests.temple.ending.silence"), 2.6);
            to(film, 2.6, below.add(side.scale(0.6)).add(out.scale(0.8)).add(0.0, 0.9, 0.0), at(2.4, -0.4, 0.2));
            cut(film, at(3.7, 0.15, 0.9), face);
            to(film, 1.7, at(3.3, 0.35, 0.5), face);
            cut(film, rest.add(out.scale(2.0)).add(side.scale(-1.5)).add(0.0, 0.7, 0.0), rest.add(0.0, 0.35, 0.0));
            film.after(0.8).caption(Component.translatable("owquests.temple.ending.spider"), 2.4);
            to(film, 2.4, rest.add(out.scale(1.7)).add(side.scale(-1.1)).add(0.0, 0.55, 0.0), rest.add(0.0, 0.3, 0.0));
            cut(film, at(-1.5, 1.5, -0.9), rest.add(out.scale(3.0)).add(side.scale(4.0)));
            to(film, 1.9, at(-1.9, 1.8, -1.0), rest.add(out.scale(8.0)).add(side.scale(9.0)));
            to(film, 2.6, at(2.0, FAR_HEIGHT, 0.0), forest);
            film.hold(3.4).caption(Component.translatable("owquests.temple.ending.forest"), 3.2);
            OWCinematics.play(player, film.unskippable().fadeIn(0.3).fadeOut(1.0).build());
            tumble(player);
        }

        private static void cut(OWCinematic.Builder film, Vec3 eye, Vec3 target) {
            film.cut(eye.x, eye.y, eye.z).lookAt(target.x, target.y, target.z);
        }

        private static void to(OWCinematic.Builder film, double seconds, Vec3 eye, Vec3 target) {
            film.to(seconds, eye.x, eye.y, eye.z).lookAt(target.x, target.y, target.z);
        }

        private void tumble(ServerPlayer player) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new StoryTumblePacket(player.getId(), (float) RUN, player.getYRot()));
        }

        private void hold(ServerPlayer player) {
            Inventory inventory = player.getInventory();
            int found = -1;
            for (int slot = 0; slot < inventory.items.size() && found < 0; slot++) if (inventory.getItem(slot).is(OWItems.OBSIDIAN_TEAR.get())) found = slot;
            if (found < 0 || found == inventory.selected) return;
            ItemStack held = inventory.getItem(inventory.selected);
            inventory.setItem(inventory.selected, inventory.getItem(found));
            inventory.setItem(found, held);
            swapped = found;
        }

        private void letGo(ServerPlayer player) {
            Inventory inventory = player.getInventory();
            TempleFlight.loseTear(player);
            if (swapped >= 0 && inventory.getItem(inventory.selected).isEmpty()) {
                inventory.setItem(inventory.selected, inventory.getItem(swapped));
                inventory.setItem(swapped, ItemStack.EMPTY);
            }
            swapped = -1;
        }

        private void start() {
            if (ticks >= 0) return;
            ticks = 0;
            if (level.getPlayerByUUID(hero) instanceof ServerPlayer player) tumble(player);
        }

        private boolean tick() {
            if (ticks < 0) {
                if (++waiting > LATEST_START) start();
                return false;
            }
            ticks++;
            ServerPlayer player = level.getPlayerByUUID(hero) instanceof ServerPlayer present ? present : null;
            if (player != null) crumble(player);
            if (ticks == LET_GO) {
                if (player != null) TempleFlight.loseTear(player);
                tear = new ItemEntity(level, 0.0, 0.0, 0.0, new ItemStack(OWItems.OBSIDIAN_TEAR.get()));
                tear.setNeverPickUp();
                tear.setNoGravity(true);
                tear.setUnlimitedLifetime();
                tear.setDeltaMovement(Vec3.ZERO);
                tear.setPos(roll.getFirst());
                level.addFreshEntity(tear);
            }
            if (tear != null && ticks >= LET_GO && ticks <= LET_GO + ROLL_TICKS) {
                Vec3 spot = roll.get(ticks - LET_GO);
                tear.setPos(spot);
                if (bounces.contains(ticks - LET_GO)) {
                    level.playSound(null, tear.blockPosition(), SoundEvents.AMETHYST_CLUSTER_STEP, SoundSource.BLOCKS, 1.4F, 1.2F);
                    level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, tear.getItem()), spot.x, spot.y + 0.1, spot.z, 5, 0.05, 0.05, 0.05, 0.05);
                }
            }
            if (ticks == SPIDER_COMES) spawn();
            if (spider != null) crawl();
            if (ticks < OVER) return false;
            end();
            if (player != null && OWExpeditionManager.isInside(player, OWStoryQuest.BURIED_TEMPLE)) OWExpeditionManager.finish(player);
            return true;
        }

        private void crumble(ServerPlayer player) {
            if (ticks <= DUST_TICKS && ticks % 2 == 0) ruin.smoke(at(-RUN + 1.0, 0.6, 0.0), player);
            if (ticks == RUIN_TICK || ticks == RUIN_TICK + 6) ruin.advance(at(-RUN - 0.5, 0.2, ticks == RUIN_TICK ? -0.8 : 0.8), player);
            if (ticks < RUIN_TICK && ticks % 5 == 0) level.playSound(null, BlockPos.containing(at(-RUN + ticks * 0.24, 0.0, 0.0)), SoundEvents.DEEPSLATE_BRICKS_STEP, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (ticks != IMPACT) return;
            Vec3 chest = at(0.6, 0.15, 0.0);
            level.sendParticles(OWParticles.TEMPLE_DUST.get(), chest.x, chest.y, chest.z, 8, 0.5, 0.05, 0.4, 0.03);
            level.sendParticles(ParticleTypes.POOF, chest.x, chest.y, chest.z, 14, 0.6, 0.05, 0.4, 0.06);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BIG_FALL, SoundSource.PLAYERS, 1.4F, 0.8F);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 0.9F, 0.9F);
        }

        private void spawn() {
            spider = EntityType.CAVE_SPIDER.create(level);
            if (spider == null) return;
            spider.setNoAi(true);
            spider.setInvulnerable(true);
            spider.setSilent(true);
            spider.setNoGravity(true);
            if (spider.getAttribute(Attributes.SCALE) != null) spider.getAttribute(Attributes.SCALE).setBaseValue(SPIDER_SCALE);
            Vec3 start = settle(roll.getLast().add(side.scale(7.5)).add(out.scale(1.5)));
            spider.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
            level.addFreshEntity(spider);
        }

        private void crawl() {
            boolean leaving = ticks >= SPIDER_LEAVES;
            Vec3 goal = leaving ? at(60.0, 0.0, 40.0) : roll.getLast();
            Vec3 way = goal.subtract(spider.position()).multiply(1.0, 0.0, 1.0);
            if (way.length() > (leaving ? 1.0 : 0.35) && (leaving || ticks < SPIDER_ARRIVES)) {
                double pace = leaving ? SPIDER_FLIGHT : Math.max(0.06, way.length() / Math.max(1, SPIDER_ARRIVES - ticks));
                Vec3 next = settle(spider.position().add(way.normalize().scale(Math.min(pace, way.length()))));
                float yaw = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F;
                spider.moveTo(next.x, next.y, next.z, yaw, 0.0F);
                spider.setYBodyRot(yaw);
                spider.setYHeadRot(yaw);
                spider.walkAnimation.setSpeed(1.0F);
                if (ticks % 4 == 0) level.playSound(null, spider.blockPosition(), SoundEvents.SPIDER_STEP, SoundSource.HOSTILE, 0.7F, 1.6F);
            }
            if (ticks == SPIDER_ARRIVES + 8) level.playSound(null, spider.blockPosition(), SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1.0F, 1.7F);
            if (leaving && tear != null) tear.setPos(spider.getX(), spider.getY() + 0.45, spider.getZ());
        }

        private void mow() {
            for (double forward = 0.0; forward <= MOWN_LENGTH; forward += 0.5) {
                for (double across = -MOWN_WIDTH; across <= MOWN_WIDTH; across += 0.5) {
                    BlockPos column = BlockPos.containing(at(forward, 0.0, across));
                    for (int y = -MOWN_HEIGHT; y <= 2; y++) {
                        BlockPos pos = column.above(y);
                        BlockState plant = level.getBlockState(pos);
                        if (plant.isAir() || !plant.canBeReplaced() || !plant.getFluidState().isEmpty()) continue;
                        mown.putIfAbsent(pos, plant);
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }

        private void end() {
            if (level.getPlayerByUUID(hero) instanceof ServerPlayer player) letGo(player);
            mown.forEach((pos, plant) -> level.setBlock(pos, plant, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
            ruin.undo();
            if (spider != null) spider.discard();
            if (tear != null) tear.discard();
        }
    }
}
