package net.tiew.operationWild.quests.story;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import org.jetbrains.annotations.Nullable;

public final class OWExpeditionSearch {

    public enum Result { RUNNING, FOUND, FAILED }

    private static final int STEP = 80;
    private static final int MAX_RING = 200;
    private static final int SUBMERGED_DEPTH = 12;

    private final ServerLevel level;
    private final ChunkGenerator generator;
    private final RandomState random;
    private final Climate.Sampler sampler;
    private final OWStoryQuest quest;
    private final BlockPos origin;

    private int ring;
    private int ringIndex;
    private BlockPos site;

    public OWExpeditionSearch(ServerLevel level, OWStoryQuest quest, BlockPos origin) {
        this.level = level;
        this.generator = level.getChunkSource().getGenerator();
        this.random = level.getChunkSource().randomState();
        this.sampler = random.sampler();
        this.quest = quest;
        this.origin = origin;
    }

    public @Nullable BlockPos site() {
        return site;
    }

    public Result step(long budgetNanos) {
        long deadline = System.nanoTime() + budgetNanos;
        do {
            if (ring > MAX_RING) return Result.FAILED;
            testSite();
            if (site != null) return Result.FOUND;
        } while (System.nanoTime() < deadline);
        return Result.RUNNING;
    }

    private void testSite() {
        int x = origin.getX() + ringX() * STEP;
        int z = origin.getZ() + ringZ() * STEP;
        advanceRing();
        if (!level.getWorldBorder().isWithinBounds(x, z)) return;
        if (!quest.matches(biome(x, quest.biomeY(), z))) return;
        int height = height(x, z);
        if (quest.submerged() ? height > generator.getSeaLevel() - SUBMERGED_DEPTH : height <= generator.getSeaLevel()) return;
        site = new BlockPos(x, height, z);
    }

    private Holder<Biome> biome(int x, int y, int z) {
        return generator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), sampler);
    }

    private int height(int x, int z) {
        return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
    }

    private int ringX() {
        int side = ring * 2;
        if (ring == 0) return 0;
        int edge = ringIndex / side;
        int offset = ringIndex % side;
        return switch (edge) {
            case 0 -> -ring + offset;
            case 1 -> ring;
            case 2 -> ring - offset;
            default -> -ring;
        };
    }

    private int ringZ() {
        int side = ring * 2;
        if (ring == 0) return 0;
        int edge = ringIndex / side;
        int offset = ringIndex % side;
        return switch (edge) {
            case 0 -> -ring;
            case 1 -> -ring + offset;
            case 2 -> ring;
            default -> ring - offset;
        };
    }

    private void advanceRing() {
        if (++ringIndex >= Math.max(1, ring * 8)) {
            ringIndex = 0;
            ring++;
        }
    }
}
