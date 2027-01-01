package net.tiew.operationWild.quests.story.temple.outside;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.misc.TempleTigerEntity;
import net.tiew.operationWild.quests.story.temple.OWTempleRun;
import net.tiew.operationWild.quests.story.temple.OWTempleStage;
import net.tiew.operationWild.quests.story.temple.build.TempleCanvas;
import net.tiew.operationWild.quests.story.temple.build.TempleGround;
import net.tiew.operationWild.quests.story.temple.build.TempleMaterial;
import org.jetbrains.annotations.Nullable;

public final class TempleHunt {

    private static final double NOTICE = 6.0;
    private static final double AMBUSH = 26.0;
    private static final double LEASH = 60.0;
    private static final int DRESS_RANGE = 90;
    private static final int CLEARING = 5;

    private final OWTempleRun run;
    private @Nullable TempleTigerEntity tiger;

    public TempleHunt(OWTempleRun run) {
        this.run = run;
    }

    public void tick(ServerPlayer player) {
        if (run.time() % 10 == 0) dress(player);
        if (run.stage() == OWTempleStage.TRACK_TIGER) track(player);
        if (run.stage() == OWTempleStage.SLAY_TIGER) fight(player);
    }

    private void track(ServerPlayer player) {
        int index = run.value("clue");
        BlockPos clue = run.state().place("clue_" + index);
        if (clue == null) return;
        if (run.time() % 6 == 0 && player.blockPosition().closerThan(clue, 48.0)) {
            run.level().sendParticles(ParticleTypes.WAX_OFF, clue.getX() + 0.5, clue.getY() + 1.0, clue.getZ() + 0.5, 3, 1.0, 0.6, 1.0, 0.0);
        }
        double dx = player.getX() - clue.getX() - 0.5;
        double dz = player.getZ() - clue.getZ() - 0.5;
        if (dx * dx + dz * dz > NOTICE * NOTICE) return;
        run.value("clue", index + 1);
        run.hint(player, "owquests.temple.hint.clue_" + (index + 1));
        player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1.0F, 0.8F + index * 0.2F);
        if (index + 1 < TempleOutdoors.CLUES) return;
        run.advanceTo(player, OWTempleStage.SLAY_TIGER);
        player.playNotifySound(SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.2F, 0.8F);
    }

    private void fight(ServerPlayer player) {
        BlockPos lair = run.state().place("lair");
        if (lair == null) return;
        if (run.scenes().isPlaying(player)) return;
        if (tiger != null && !tiger.isRemoved()) {
            if (tiger.distanceToSqr(Vec3.atBottomCenterOf(lair)) > LEASH * LEASH || player.distanceTo(tiger) > LEASH * 1.5 || !player.isAlive()) tiger.retreat(lair);
            else if (run.time() % 10 == 0 && !player.isCreative() && !player.isSpectator()) tiger.hunt(player);
            return;
        }
        if (run.value("dressed_lair") == 0 || !player.blockPosition().closerThan(lair, AMBUSH)) return;
        for (TempleTigerEntity stray : run.level().getEntitiesOfClass(TempleTigerEntity.class, new AABB(lair).inflate(LEASH))) {
            stray.setNoAi(false);
            tiger = stray;
            return;
        }
        tiger = OWEntityRegistry.TEMPLE_TIGER.get().create(run.level());
        if (tiger == null) return;
        tiger.moveTo(lair.getX() + 0.5, lair.getY() + 0.1, lair.getZ() + 0.5, 0.0F, 0.0F);
        tiger.prepare();
        run.level().addFreshEntity(tiger);
        run.checkpoint(player, player.blockPosition());
        run.scenes().tiger(player, tiger);
    }

    public void slain(ServerPlayer player) {
        tiger = null;
        if (run.stage() != OWTempleStage.SLAY_TIGER) return;
        run.advanceTo(player, OWTempleStage.RETURN_TO_COLLECTOR);
        run.hint(player, "owquests.temple.hint.tiger_slain");
    }

    private void dress(ServerPlayer player) {
        for (int i = 0; i < TempleOutdoors.CLUES; i++) dress(player, "clue_" + i, i);
        dress(player, "lair", TempleOutdoors.CLUES);
    }

    private void dress(ServerPlayer player, String key, int kind) {
        if (run.value("dressed_" + key) == 1) return;
        BlockPos place = run.state().place(key);
        if (place == null || !player.blockPosition().closerThan(place.atY(player.getBlockY()), DRESS_RANGE)) return;
        ServerLevel level = run.level();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getChunkSource().getChunkNow((place.getX() >> 4) + dx, (place.getZ() >> 4) + dz) == null) return;
            }
        }
        BlockPos ground = ground(level, place);
        run.state().place(key, ground);
        run.value("dressed_" + key, 1);
        if (kind < TempleOutdoors.CLUES) clear(level, ground);
        switch (kind) {
            case 0 -> scratches(level, ground);
            case 1 -> carcass(level, ground);
            case 2 -> cart(level, ground);
            default -> lair(level, ground);
        }
    }

    private static BlockPos ground(ServerLevel level, BlockPos place) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, place.getX(), place.getZ());
        return TempleGround.surfaceBelow(level, new BlockPos(place.getX(), top - 1, place.getZ())).above();
    }

    private static void put(ServerLevel level, BlockPos pos, BlockState state) {
        TempleCanvas.place(level, pos, state);
    }

    private static void onGround(ServerLevel level, BlockPos center, int dx, int dz, BlockState state) {
        BlockPos ground = ground(level, center.offset(dx, 0, dz));
        if (Math.abs(ground.getY() - center.getY()) <= 5) put(level, ground, state);
    }

    private static void clear(ServerLevel level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-CLEARING, 0, -CLEARING), center.offset(CLEARING, CLEARING, CLEARING))) {
            BlockState state = level.getBlockState(pos);
            if (pos.distSqr(center) > CLEARING * CLEARING * 1.6 || !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS) && !state.canBeReplaced()) continue;
            put(level, pos.immutable(), Blocks.AIR.defaultBlockState());
        }
    }

    private static void scratches(ServerLevel level, BlockPos center) {
        int[][] trunks = {{2, 1, 6}, {-2, 2, 5}, {0, -3, 7}};
        for (int[] trunk : trunks) {
            BlockPos base = ground(level, center.offset(trunk[0], 0, trunk[1]));
            for (int y = -1; y < trunk[2]; y++) {
                put(level, base.above(y), y > 0 && y < 4 ? OWBlocks.SCARIFIED_JUNGLE_LOG.get().defaultBlockState() : Blocks.JUNGLE_LOG.defaultBlockState());
            }
        }
        onGround(level, center, 1, 0, Blocks.REDSTONE_WIRE.defaultBlockState());
        onGround(level, center, -1, 0, Blocks.REDSTONE_WIRE.defaultBlockState());
    }

    private static void carcass(ServerLevel level, BlockPos center) {
        onGround(level, center, 0, 0, OWBlocks.ANIMAL_CARCASS.get().defaultBlockState());
        onGround(level, center, 3, 2, OWBlocks.ANIMAL_CARCASS.get().defaultBlockState());
        onGround(level, center, -2, 2, Blocks.BONE_BLOCK.defaultBlockState());
        for (int[] spot : new int[][]{{1, 0}, {1, 1}, {-1, 1}, {2, 2}, {0, -1}, {0, -2}}) onGround(level, center, spot[0], spot[1], Blocks.REDSTONE_WIRE.defaultBlockState());
    }

    private static void cart(ServerLevel level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) onGround(level, center, dx, 0, Blocks.JUNGLE_PLANKS.defaultBlockState());
        onGround(level, center, 2, 1, Blocks.BARREL.defaultBlockState());
        onGround(level, center, -2, -1, Blocks.JUNGLE_SLAB.defaultBlockState());
        onGround(level, center, 0, 2, Blocks.SKELETON_SKULL.defaultBlockState());
        onGround(level, center, 1, -2, Blocks.JUNGLE_TRAPDOOR.defaultBlockState());
        for (int[] spot : new int[][]{{0, 1}, {1, 1}, {-1, -1}, {-2, 1}}) onGround(level, center, spot[0], spot[1], Blocks.REDSTONE_WIRE.defaultBlockState());
    }

    private static void lair(ServerLevel level, BlockPos center) {
        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > 13.3) continue;
                BlockPos ground = ground(level, center.offset(dx, 0, dz));
                if (Math.abs(ground.getY() - center.getY()) > 9) continue;
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, ground.getX(), ground.getZ());
                for (int y = ground.getY(); y < top; y++) put(level, ground.atY(y), Blocks.AIR.defaultBlockState());
                if (distance > 10.5) {
                    boolean gap = dz > 0 && Math.abs(dx) < 5;
                    int height = gap ? 0 : 2 + TempleMaterial.hash(dx, 1, dz) % 5;
                    for (int y = -1; y < height; y++) put(level, ground.above(y), TempleMaterial.chance(dx, y, dz, 81) < 0.6F ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    continue;
                }
                float roll = TempleMaterial.chance(dx, 3, dz, 82);
                if (roll < 0.35F) put(level, ground.below(), Blocks.COARSE_DIRT.defaultBlockState());
                if (roll > 0.98F) put(level, ground, Blocks.SKELETON_SKULL.defaultBlockState());
                else if (roll > 0.95F) put(level, ground, Blocks.REDSTONE_WIRE.defaultBlockState());
                else if (roll > 0.935F) put(level, ground, OWBlocks.ANIMAL_CARCASS.get().defaultBlockState());
            }
        }
    }
}
