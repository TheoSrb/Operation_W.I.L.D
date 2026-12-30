package net.tiew.operationWild.note;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.OWAbyssCaverns;
import net.tiew.operationWild.worldgen.biome.OWIcebergSeaSites;
import net.tiew.operationWild.worldgen.iceberg.OWIceberg;
import net.tiew.operationWild.worldgen.iceberg.OWIcebergField;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;

public class OWNoteFeature extends Feature<NoneFeatureConfiguration> {

    private static final int COLUMNS = 96;
    private static final int TRENCH_TOP = 20;
    private static final int NEAR_REACH = 6;
    private static final int NEAR_HEIGHT = 3;

    public OWNoteFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        OWNoteSpawns spawns = OWNoteSpawns.get();
        if (spawns == null) return false;
        ChunkPos chunk = new ChunkPos(context.origin());
        boolean placed = false;
        for (OWNote note : OWNotes.all()) {
            for (int index = 0; index < note.spawns().size(); index++) {
                OWSpawnRule rule = OWSpawnRule.of(note.spawns().get(index));
                if (rule.error() == null) placed |= apply(level, spawns, chunk, note.id(), rule, index);
            }
        }
        return placed;
    }

    private static RandomSource random(WorldGenLevel level, ChunkPos chunk, String note, int index) {
        long seed = level.getSeed() ^ chunk.toLong() * 341873128712L ^ note.hashCode() * 132897987541L ^ index * 42317861L;
        return RandomSource.create(seed);
    }

    private boolean apply(WorldGenLevel level, OWNoteSpawns spawns, ChunkPos chunk, String note, OWSpawnRule rule, int index) {
        ServerLevel server = level.getLevel();
        BlockPos fixed = rule.position();
        if (fixed != null) {
            if (server.dimension() != Level.OVERWORLD || !new ChunkPos(fixed).equals(chunk)) return false;
            spawns.claim(server, note, fixed, 0, OWNoteSpawns.NO_STRUCTURE);
            put(level, fixed, note, random(level, chunk, note, index));
            return true;
        }
        if (rule.biomes().isEmpty() && rule.structures().isEmpty() && server.dimension() != Level.OVERWORLD) return false;
        if (rule.place() == OWSpawnRule.Place.MUR_DE_GLACE) return atFrozenWall(level, spawns, chunk, note, rule, index);
        RandomSource random = random(level, chunk, note, index);
        if (!rule.structures().isEmpty()) return inStructures(level, spawns, chunk, note, rule, random);
        if (random.nextDouble() * 100.0D >= rule.chance() || !rule.biomes().isEmpty() && !holds(level, chunk, rule)) return false;
        return search(level, spawns, chunk, note, rule, random, null, OWNoteSpawns.NO_STRUCTURE);
    }

    private boolean inStructures(WorldGenLevel level, OWNoteSpawns spawns, ChunkPos chunk, String note, OWSpawnRule rule, RandomSource random) {
        ServerLevel server = level.getLevel();
        Registry<Structure> registry = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
        StructureManager manager = level instanceof WorldGenRegion region ? server.structureManager().forWorldGenRegion(region) : server.structureManager();
        boolean placed = false;
        for (StructureStart start : manager.startsForStructure(chunk,
                structure -> OWSpawnRule.matches(registry.wrapAsHolder(structure), Registries.STRUCTURE, rule.structures()))) {
            if (random(level, start.getChunkPos(), note, 0).nextDouble() * 100.0D >= rule.chance()) continue;
            List<BoundingBox> boxes = start.getPieces().stream().map(StructurePiece::getBoundingBox).toList();
            placed |= search(level, spawns, chunk, note, rule, random, boxes, start.getChunkPos().toLong());
        }
        return placed;
    }

    private boolean atFrozenWall(WorldGenLevel level, OWNoteSpawns spawns, ChunkPos chunk, String note, OWSpawnRule rule, int index) {
        ServerLevel server = level.getLevel();
        if (server.dimension() != Level.OVERWORLD || !(server.getChunkSource().getGenerator().getBiomeSource() instanceof OWIcebergSeaSites.Source source)) return false;
        OWIcebergField field = source.ow$icebergField(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ(), server.getChunkSource().randomState().sampler());
        if (field == null) return false;
        ChunkPos site = new ChunkPos(BlockPos.containing(field.centerX, 0.0D, field.centerZ));
        if (random(level, site, note, index).nextDouble() * 100.0D >= rule.chance()) return false;
        OWIceberg mother = field.mother();
        int floor = mother.frozenFloor(server.getChunkSource().getGenerator().getSeaLevel());
        List<BlockPos> found = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = chunk.getMinBlockX() + lx;
                int z = chunk.getMinBlockZ() + lz;
                if (!mother.facesFrozenWall(x, z)) continue;
                for (int y = floor - 4; y <= floor + 8; y++) {
                    pos.set(x, y, z);
                    if (!level.getBlockState(pos).isAir() || !floor(level, pos.below()) || !fits(level, pos, rule)) continue;
                    found.add(pos.immutable());
                    break;
                }
            }
        }
        RandomSource random = random(level, chunk, note, index);
        if (found.isEmpty()) return false;
        BlockPos spot = found.get(random.nextInt(found.size()));
        if (!spawns.claim(server, note, spot, rule.gap(), site.toLong())) return false;
        put(level, spot, note, random);
        return true;
    }

    private static boolean holds(WorldGenLevel level, ChunkPos chunk, OWSpawnRule rule) {
        AtomicBoolean found = new AtomicBoolean();
        for (LevelChunkSection section : level.getChunk(chunk.x, chunk.z).getSections()) {
            section.getBiomes().getAll(biome -> {
                if (biome(biome, rule)) found.set(true);
            });
            if (found.get()) return true;
        }
        return false;
    }

    private static boolean biome(Holder<Biome> biome, OWSpawnRule rule) {
        return OWSpawnRule.matches(biome, Registries.BIOME, rule.biomes());
    }

    private boolean search(WorldGenLevel level, OWNoteSpawns spawns, ChunkPos chunk, String note, OWSpawnRule rule, RandomSource random,
                           @Nullable List<BoundingBox> boxes, long structure) {
        boolean trench = rule.place() == OWSpawnRule.Place.FOSSE;
        OWAbyssCaverns.Trench rifts = trench ? OWAbyssCaverns.trench(level.getLevel(), chunk) : null;
        if (trench && rifts == null) return false;
        List<Integer> columns = new ArrayList<>(IntStream.range(0, 256).boxed().toList());
        Util.shuffle(columns, random);
        int tried = trench || boxes != null ? columns.size() : COLUMNS;
        List<BlockPos> outside = null;
        for (int column = 0; column < tried; column++) {
            int lx = columns.get(column) & 15;
            int lz = columns.get(column) >> 4;
            List<BlockPos> spots = spots(level, chunk.getMinBlockX() + lx, chunk.getMinBlockZ() + lz, rule, rifts, boxes);
            if (spots.isEmpty()) continue;
            if (boxes != null && !covered(level, spots.getFirst())) {
                if (outside == null) outside = spots;
                continue;
            }
            if (leave(level, spawns, note, rule, random, spots, structure)) return true;
        }
        return outside != null && leave(level, spawns, note, rule, random, outside, structure);
    }

    private boolean leave(WorldGenLevel level, OWNoteSpawns spawns, String note, OWSpawnRule rule, RandomSource random,
                          List<BlockPos> spots, long structure) {
        BlockPos spot = spots.get(random.nextInt(spots.size()));
        if (!spawns.claim(level.getLevel(), note, spot, rule.gap(), structure)) return false;
        put(level, spot, note, random);
        return true;
    }

    private List<BlockPos> spots(WorldGenLevel level, int x, int z, OWSpawnRule rule, OWAbyssCaverns.@Nullable Trench rifts,
                                 @Nullable List<BoundingBox> boxes) {
        int top = Math.min(rule.maxY(), level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z));
        int bottom = Math.max(rule.minY(), level.getMinBuildHeight() + 1);
        if (rifts != null) {
            top = Math.min(top, TRENCH_TOP);
            bottom = Math.max(bottom, OWAbyssCaverns.CEILING);
        }
        List<BlockPos> found = new ArrayList<>();
        List<BlockPos> covered = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = bottom; y <= top; y++) {
            pos.set(x, y, z);
            if (boxes != null && boxes.stream().noneMatch(box -> box.isInside(pos))) continue;
            if (!free(level.getBlockState(pos)) || !floor(level, pos.below())) continue;
            if (rifts != null && !rifts.contains(x & 15, y, z & 15)) continue;
            if (!fits(level, pos, rule)) continue;
            found.add(pos.immutable());
            if (boxes != null && covered(level, pos)) covered.add(pos.immutable());
        }
        if (found.isEmpty()) return found;
        return switch (rule.place()) {
            case SURFACE -> sheltered(level, found.getLast()) ? List.of() : List.of(found.getLast());
            case FOND -> found.stream().filter(spot -> level.getBlockState(spot).is(Blocks.WATER)).limit(1).toList();
            case GROTTE -> found.stream().filter(spot -> level.getBlockState(spot).isAir() && covered(level, spot)).toList();
            default -> covered.isEmpty() ? found : covered;
        };
    }

    private static boolean free(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) && state.getFluidState().isSource();
    }

    private static boolean floor(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isFaceSturdy(level, pos, Direction.UP) && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS);
    }

    private static boolean covered(WorldGenLevel level, BlockPos pos) {
        return pos.getY() < level.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ()) - 1;
    }

    private static boolean sheltered(WorldGenLevel level, BlockPos pos) {
        return pos.getY() < level.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ()) - 6;
    }

    private static boolean fits(WorldGenLevel level, BlockPos pos, OWSpawnRule rule) {
        if (!rule.biomes().isEmpty() && !biome(level.getBiome(pos), rule)) return false;
        if (!rule.on().isEmpty() && !block(level.getBlockState(pos.below()), rule.on())) return false;
        if (rule.near().isEmpty()) return true;
        ChunkPos own = new ChunkPos(pos);
        for (BlockPos around : BlockPos.betweenClosed(pos.offset(-NEAR_REACH, -NEAR_HEIGHT, -NEAR_REACH), pos.offset(NEAR_REACH, NEAR_HEIGHT, NEAR_REACH))) {
            if (Math.abs((around.getX() >> 4) - own.x) > 1 || Math.abs((around.getZ() >> 4) - own.z) > 1) continue;
            if (block(level.getBlockState(around), rule.near())) return true;
        }
        return false;
    }

    private static boolean block(BlockState state, List<String> names) {
        return OWSpawnRule.matches(state.getBlockHolder(), Registries.BLOCK, names);
    }

    private static void put(WorldGenLevel level, BlockPos pos, String note, RandomSource random) {
        BlockState state = OWBlocks.ADVENTURER_NOTE.get().defaultBlockState()
                .setValue(AdventurerNoteBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random))
                .setValue(AdventurerNoteBlock.WATERLOGGED, level.getFluidState(pos).isSource());
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof AdventurerNoteBlockEntity entity) entity.setNote(note);
    }
}
