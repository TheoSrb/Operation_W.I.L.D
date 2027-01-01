package net.tiew.operationWild.quests.story;

import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.minecraft.world.level.biome.Biomes;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class OWExpeditionSearch {

    private static final int STEP = 80;
    private static final int MAX_RING = 200;
    private static final int SUBMERGED_DEPTH = 12;
    private static final int TEMPLE_FIRST_RING = 4;
    private static final int[] HILL = {-60, 50, -44, 44, 22};
    private static final int[][] ROOMS = {{70, 190, -115, 100, 43}, {225, 375, -40, 30, 35}};
    private static final int HIGHEST = 50;
    private static final int SMOOTH = 110;
    private static final int DROWNED = 34;
    private static final int MAX_FLAT_TRIES = 2500;
    private static final int[] JUNGLE_REACH = {45, 85, 130};
    private static final int JUNGLE_SIDES = 10;
    private static final int CLEARING = 32;
    private static final int WALK = 40;
    private static final int SEARCH_BEYOND = 60;

    private final ServerLevel level;
    private final ChunkGenerator generator;
    private final RandomState random;
    private final Climate.Sampler sampler;
    private final OWStoryQuest quest;
    private final BlockPos origin;

    private int ring;
    private int flatTries;
    private int firstRing = -1;
    private @Nullable BlockPos fallback;
    private int fallbackRoughness = Integer.MAX_VALUE;
    private int ringIndex;
    private BlockPos site;

    public OWExpeditionSearch(ServerLevel level, OWStoryQuest quest, BlockPos origin) {
        this.level = level;
        this.generator = level.getChunkSource().getGenerator();
        this.random = level.getChunkSource().randomState();
        this.sampler = random.sampler();
        this.quest = quest;
        this.origin = origin;
        this.ring = quest == OWStoryQuest.BURIED_TEMPLE ? TEMPLE_FIRST_RING : 0;
    }

    public Optional<BlockPos> run() {
        while (site == null) {
            if (ring > MAX_RING || firstRing >= 0 && ring > firstRing + SEARCH_BEYOND) return Optional.ofNullable(fallback);
            testSite();
        }
        return Optional.of(site);
    }

    private void testSite() {
        int x = origin.getX() + ringX() * STEP;
        int z = origin.getZ() + ringZ() * STEP;
        advanceRing();
        if (!level.getWorldBorder().isWithinBounds(x, z)) return;
        if (!quest.matches(biome(x, quest.biomeY(), z))) return;
        int height = height(x, z);
        if (quest.submerged() ? height > generator.getSeaLevel() - SUBMERGED_DEPTH : height <= generator.getSeaLevel()) return;
        BlockPos candidate = new BlockPos(x, height, z);
        if (quest != OWStoryQuest.BURIED_TEMPLE) {
            site = candidate;
            return;
        }
        if (firstRing < 0) firstRing = ring;
        int wild = clearings(x, z) * CLEARING + (int) Math.sqrt(origin.distSqr(candidate.atY(origin.getY()))) / WALK;
        if (wild >= fallbackRoughness) return;
        weigh(x, z, wild);
        if (fallbackRoughness <= SMOOTH || ++flatTries >= MAX_FLAT_TRIES) site = fallback;
    }

    private int clearings(int x, int z) {
        int missing = isDense(x, z) ? 0 : 2;
        for (int reach : JUNGLE_REACH) {
            for (int i = 0; i < JUNGLE_SIDES; i++) {
                double angle = Math.PI * 2.0 * i / JUNGLE_SIDES;
                if (!isDense(x + (int) (Math.cos(angle) * reach), z + (int) (Math.sin(angle) * reach))) missing++;
            }
        }
        for (int[] area : ROOMS) {
            for (int dx = area[0]; dx <= area[1]; dx += area[4]) {
                for (int dz = area[2]; dz <= area[3]; dz += area[4]) if (!isDense(x + dx, z + dz)) missing++;
            }
        }
        return missing;
    }

    private boolean isDense(int x, int z) {
        Holder<Biome> biome = biome(x, quest.biomeY(), z);
        return biome.is(Biomes.JUNGLE) || biome.is(Biomes.BAMBOO_JUNGLE) || biome.is(OWBiomes.CANOPY_RAINFOREST_BIOME);
    }

    private void weigh(int x, int z, int wild) {
        List<Integer> hill = sample(x, z, HILL);
        List<Integer> rooms = new ArrayList<>();
        for (int[] area : ROOMS) rooms.addAll(sample(x, z, area));
        int sea = generator.getSeaLevel();
        long drowned = hill.stream().filter(height -> height <= sea).count() * 2 + rooms.stream().filter(height -> height <= sea).count();
        for (int y = sea + 2; y <= sea + HIGHEST; y++) {
            int cost = wild + (int) drowned * DROWNED;
            for (int height : hill) cost += Math.abs(height - y) * 2;
            for (int height : rooms) cost += Math.max(0, y - height);
            if (cost >= fallbackRoughness) continue;
            fallbackRoughness = cost;
            fallback = new BlockPos(x, y, z);
        }
    }

    private List<Integer> sample(int x, int z, int[] area) {
        List<int[]> points = new ArrayList<>();
        for (int dx = area[0]; dx <= area[1]; dx += area[4]) {
            for (int dz = area[2]; dz <= area[3]; dz += area[4]) points.add(new int[]{x + dx, z + dz});
        }
        return points.parallelStream().map(point -> height(point[0], point[1])).toList();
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
