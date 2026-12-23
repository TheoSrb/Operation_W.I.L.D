package net.tiew.operationWild.quests.story;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class OWExpeditionSearch {

    public enum Result { RUNNING, FOUND, FAILED }

    private static final int STEP = 80;
    private static final int MAX_RING = 200;
    private static final int SURFACE_Y = 80;
    private static final int SITE_SPACING = 1024;
    private static final int SUBMERGED_DEPTH = 12;
    private static final int ARRIVAL_MIN = 176;
    private static final int ARRIVAL_MAX = 2400;
    private static final int ARRIVAL_STEP = 48;
    private static final int ARRIVAL_ANGLES = 16;

    private final ServerLevel level;
    private final ChunkGenerator generator;
    private final RandomState random;
    private final Climate.Sampler sampler;
    private final OWStoryQuest quest;
    private final BlockPos origin;
    private final List<BlockPos> usedSites;

    private int ring;
    private int ringIndex;
    private int arrivalRadius = ARRIVAL_MIN;
    private int arrivalAngle;
    private BlockPos site;
    private BlockPos arrival;

    public OWExpeditionSearch(ServerLevel level, OWStoryQuest quest, BlockPos origin, List<BlockPos> usedSites) {
        this.level = level;
        this.generator = level.getChunkSource().getGenerator();
        this.random = level.getChunkSource().randomState();
        this.sampler = random.sampler();
        this.quest = quest;
        this.origin = origin;
        this.usedSites = List.copyOf(usedSites);
    }

    public @Nullable BlockPos site() {
        return site;
    }

    public @Nullable BlockPos arrival() {
        return arrival;
    }

    public Result step(long budgetNanos) {
        long deadline = System.nanoTime() + budgetNanos;
        do {
            if (site == null) {
                if (ring > MAX_RING) return Result.FAILED;
                testSite();
            } else {
                if (arrivalRadius > ARRIVAL_MAX) return Result.FAILED;
                testArrival();
                if (arrival != null) return Result.FOUND;
            }
        } while (System.nanoTime() < deadline);
        return Result.RUNNING;
    }

    private void testSite() {
        int x = origin.getX() + ringX() * STEP;
        int z = origin.getZ() + ringZ() * STEP;
        advanceRing();
        if (!level.getWorldBorder().isWithinBounds(x, z)) return;
        if (!quest.matches(biome(x, quest.biomeY(), z))) return;
        for (BlockPos used : usedSites) {
            if (Math.abs(used.getX() - x) < SITE_SPACING && Math.abs(used.getZ() - z) < SITE_SPACING) return;
        }
        int height = height(x, z);
        if (quest.submerged() ? height > generator.getSeaLevel() - SUBMERGED_DEPTH : height <= generator.getSeaLevel()) return;
        site = new BlockPos(x, height, z);
    }

    private void testArrival() {
        double angle = arrivalAngle * Mth.TWO_PI / ARRIVAL_ANGLES;
        int x = site.getX() + Mth.floor(Math.cos(angle) * arrivalRadius);
        int z = site.getZ() + Mth.floor(Math.sin(angle) * arrivalRadius);
        if (++arrivalAngle >= ARRIVAL_ANGLES) {
            arrivalAngle = 0;
            arrivalRadius += ARRIVAL_STEP;
        }
        if (!level.getWorldBorder().isWithinBounds(x, z)) return;
        Holder<Biome> biome = biome(x, SURFACE_Y, z);
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER)) return;
        int height = height(x, z);
        if (height <= generator.getSeaLevel()) return;
        arrival = new BlockPos(x, height, z);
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
