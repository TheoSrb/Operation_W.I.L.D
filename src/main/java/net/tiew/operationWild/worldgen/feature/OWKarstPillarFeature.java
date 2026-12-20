package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;
import net.tiew.operationWild.worldgen.OWConfiguredFeatures;
import net.tiew.operationWild.worldgen.OWKarstLagoon;

import java.util.ArrayList;
import java.util.List;

public class OWKarstPillarFeature extends Feature<NoneFeatureConfiguration> {
    private static final int WATER_TOP = 62;
    private static final int MAX_REACH = 20;

    public OWKarstPillarFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private record Spire(double x, double z, int base, int top, float radius, float flare, int lobes, float lobePhase,
                         int flutes, float flutePhase, float wobblePhase, float stripePhase, float stripeFreq) {

        float shape(double px, int y, double pz) {
            float t = Mth.clamp((float) (y - this.base) / Math.max(1, this.top - this.base), 0.0F, 1.0F);
            double cx = this.x + Mth.sin(y * 0.09F + this.wobblePhase) * 0.7F;
            double cz = this.z + Mth.cos(y * 0.07F + this.wobblePhase) * 0.7F;
            double dx = px - cx;
            double dz = pz - cz;
            float angle = (float) Mth.atan2(dz, dx);
            float foot = (1.0F - t);
            float profile = this.radius * (1.0F + this.flare * foot * foot * foot) * (1.0F - 0.12F * t);
            float modulation = 1.0F + 0.13F * Mth.sin(angle * this.lobes + this.lobePhase + t * 0.8F)
                    + 0.07F * Mth.sin(angle * this.flutes + this.flutePhase);
            return profile * modulation - (float) Math.sqrt(dx * dx + dz * dz);
        }

        float groove(double px, double pz) {
            float angle = (float) Mth.atan2(pz - this.z, px - this.x);
            return Mth.sin(angle * this.flutes + this.flutePhase);
        }

        float stripe(double px, int y, double pz) {
            float angle = (float) Mth.atan2(pz - this.z, px - this.x);
            return Mth.sin(angle * this.stripeFreq + this.stripePhase + Mth.sin(y * 0.11F) * 0.35F)
                    + 0.45F * Mth.sin(angle * (this.stripeFreq * 2.3F) + this.stripePhase * 1.7F);
        }
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        ChunkPos chunk = new ChunkPos(context.origin());
        int cx = chunk.getMinBlockX() + 8 + random.nextInt(7) - 3;
        int cz = chunk.getMinBlockZ() + 8 + random.nextInt(7) - 3;

        float roll = random.nextFloat();
        int height;
        float radius;
        if (roll < 0.2F) {
            height = 30 + random.nextInt(14);
            radius = 4.5F + random.nextFloat() * 1.5F;
        } else if (roll < 0.7F) {
            height = 44 + random.nextInt(20);
            radius = 6.0F + random.nextFloat() * 2.5F;
        } else {
            height = 62 + random.nextInt(24);
            radius = 8.0F + random.nextFloat() * 2.5F;
        }

        int ground = this.lowestGround(level, cx, cz, Mth.ceil(radius * 1.5F));
        if (ground < level.getMinBuildHeight() + 2 || ground > 110) {
            return false;
        }

        List<Spire> spires = new ArrayList<>();
        int water = Math.max(ground, OWKarstLagoon.FLOOR);
        Spire main = this.spire(random, cx + 0.5, cz + 0.5, ground - 5, water + height, radius);
        spires.add(main);
        if (random.nextFloat() < 0.5F) {
            int satellites = 1 + random.nextInt(2);
            for (int i = 0; i < satellites; i++) {
                float angle = random.nextFloat() * Mth.TWO_PI;
                float satRadius = radius * (0.4F + random.nextFloat() * 0.25F);
                float distance = Math.min(radius * (0.8F + random.nextFloat() * 0.4F), MAX_REACH - 2 - satRadius * 1.45F);
                int satHeight = (int) (height * (0.45F + random.nextFloat() * 0.4F));
                spires.add(this.spire(random, main.x() + Mth.cos(angle) * distance, main.z() + Mth.sin(angle) * distance,
                        ground - 5, water + satHeight, satRadius));
            }
        }

        List<BlockPos> summit = new ArrayList<>();
        for (Spire spire : spires) {
            this.buildSpire(level, random, spire, cx, cz, summit);
        }
        this.buildLedges(level, random, main, cx, cz);
        this.decorateSummit(level, context.chunkGenerator(), random, summit, main, cx, cz);
        return true;
    }

    private Spire spire(RandomSource random, double x, double z, int base, int top, float radius) {
        return new Spire(x, z, base, top, radius, 0.15F + random.nextFloat() * 0.2F,
                3 + random.nextInt(3), random.nextFloat() * Mth.TWO_PI,
                7 + random.nextInt(4), random.nextFloat() * Mth.TWO_PI,
                random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, 5.0F + random.nextInt(4));
    }

    private int lowestGround(WorldGenLevel level, int x, int z, int reach) {
        int lowest = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        for (int i = 0; i < 8; i++) {
            float angle = i * Mth.TWO_PI / 8;
            int px = x + Math.round(Mth.cos(angle) * reach);
            int pz = z + Math.round(Mth.sin(angle) * reach);
            lowest = Math.min(lowest, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, px, pz));
        }
        return lowest;
    }

    private boolean inReach(int x, int z, int cx, int cz) {
        return Math.abs(x - cx) <= MAX_REACH && Math.abs(z - cz) <= MAX_REACH;
    }

    private void buildSpire(WorldGenLevel level, RandomSource random, Spire spire, int cx, int cz, List<BlockPos> summit) {
        int reach = Mth.ceil(spire.radius() * (1.0F + spire.flare()) * 1.25F) + 2;
        int ox = Mth.floor(spire.x());
        int oz = Mth.floor(spire.z());
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = ox + dx;
                int z = oz + dz;
                if (!this.inReach(x, z, cx, cz)) continue;
                double px = x + 0.5;
                double pz = z + 0.5;
                float edge = (float) Math.sqrt((px - spire.x()) * (px - spire.x()) + (pz - spire.z()) * (pz - spire.z()));
                if (edge > reach) continue;
                float spread = edge / Math.max(1.0F, spire.radius());
                float dome = spire.top() - spread * spread * 2.2F;
                int columnTop = Integer.MIN_VALUE;
                BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
                for (int y = spire.base(); y <= spire.top() && y <= dome; y++) {
                    float depth = spire.shape(px, y, pz);
                    if (depth < 0.0F) continue;
                    columnTop = y;
                    BlockState current = level.getBlockState(cursor.set(x, y, z));
                    if (current.is(Blocks.BEDROCK)) continue;
                    BlockState rock = this.rock(random, spire, px, y, pz, depth);
                    if (current == rock) continue;
                    this.setBlock(level, cursor.immutable(), rock);
                }
                if (columnTop != Integer.MIN_VALUE && columnTop > spire.top() - 4 && level.getBlockState(new BlockPos(x, columnTop + 1, z)).isAir()) {
                    BlockPos top = new BlockPos(x, columnTop, z);
                    this.setBlock(level, top, Blocks.GRASS_BLOCK.defaultBlockState());
                    this.setBlock(level, top.below(), Blocks.DIRT.defaultBlockState());
                    if (spire.shape(px, columnTop - 2, pz) > 1.0F) {
                        this.setBlock(level, top.below(2), Blocks.DIRT.defaultBlockState());
                    }
                    summit.add(top.above());
                }
            }
        }
        this.hangVines(level, random, spire, cx, cz);
    }

    private BlockState rock(RandomSource random, Spire spire, double px, int y, double pz, float depth) {
        if (depth > 1.4F) {
            return Blocks.STONE.defaultBlockState();
        }
        float t = (float) (y - spire.base()) / Math.max(1, spire.top() - spire.base());
        float groove = spire.groove(px, pz);
        if (groove < -0.55F && t > 0.25F && random.nextFloat() < 0.25F + t * 0.4F) {
            return random.nextFloat() < 0.6F ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        }
        if (y <= WATER_TOP + 2 && random.nextFloat() < 0.45F) {
            return random.nextBoolean() ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
        }
        float stripe = spire.stripe(px, y, pz);
        if (stripe > 0.85F) {
            return Blocks.ANDESITE.defaultBlockState();
        }
        if (stripe < -1.05F) {
            return random.nextFloat() < 0.7F ? Blocks.CALCITE.defaultBlockState() : Blocks.DIORITE.defaultBlockState();
        }
        if (random.nextFloat() < 0.06F) {
            return Blocks.COBBLESTONE.defaultBlockState();
        }
        return Blocks.STONE.defaultBlockState();
    }

    private void hangVines(WorldGenLevel level, RandomSource random, Spire spire, int cx, int cz) {
        int reach = Mth.ceil(spire.radius() * (1.0F + spire.flare()) * 1.25F) + 3;
        int ox = Mth.floor(spire.x());
        int oz = Mth.floor(spire.z());
        int strands = 10 + (int) (spire.radius() * 6.0F);
        for (int i = 0; i < strands; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            boolean fromTop = random.nextFloat() < 0.6F;
            int startY = fromTop ? spire.top() - 1 - random.nextInt(3) : spire.base() + 8 + random.nextInt(Math.max(1, spire.top() - spire.base() - 10));
            BlockPos air = null;
            Direction face = null;
            for (int r = reach; r >= 0; r--) {
                int x = ox + Math.round(Mth.cos(angle) * r);
                int z = oz + Math.round(Mth.sin(angle) * r);
                BlockPos pos = new BlockPos(x, startY, z);
                if (!level.getBlockState(pos).isAir()) {
                    if (air != null) break;
                    continue;
                }
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockState wall = level.getBlockState(pos.relative(direction));
                    if (wall.is(BlockTags.BASE_STONE_OVERWORLD) || wall.is(Blocks.MOSS_BLOCK) || wall.is(Blocks.MOSSY_COBBLESTONE)
                            || wall.is(Blocks.COBBLESTONE) || wall.is(Blocks.CALCITE)) {
                        air = pos;
                        face = direction;
                        break;
                    }
                }
            }
            if (air == null || !this.inReach(air.getX(), air.getZ(), cx, cz)) continue;
            int length = 3 + random.nextInt(fromTop ? 16 : 8);
            BlockState vine = Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(face), true);
            BlockPos cursor = air;
            for (int k = 0; k < length; k++) {
                if (!level.getBlockState(cursor).isAir() || !level.getBlockState(cursor.relative(face)).isSolidRender(level, cursor.relative(face))) break;
                this.setBlock(level, cursor, vine);
                cursor = cursor.below();
            }
        }
    }

    private void buildLedges(WorldGenLevel level, RandomSource random, Spire main, int cx, int cz) {
        if (main.top() - main.base() < 28) {
            return;
        }
        int ledges = 2 + random.nextInt(3);
        for (int i = 0; i < ledges; i++) {
            int y = main.base() + (int) ((main.top() - main.base()) * (0.35F + random.nextFloat() * 0.45F));
            float angle = random.nextFloat() * Mth.TWO_PI;
            float span = 0.6F + random.nextFloat() * 0.6F;
            int depth = 2 + random.nextInt(2);
            int reach = Mth.ceil(main.radius() * 1.5F) + depth + 1;
            int ox = Mth.floor(main.x());
            int oz = Mth.floor(main.z());
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    int x = ox + dx;
                    int z = oz + dz;
                    if (!this.inReach(x, z, cx, cz)) continue;
                    float a = (float) Mth.atan2(dz, dx);
                    float diff = Math.abs(Mth.wrapDegrees((a - angle) * Mth.RAD_TO_DEG)) * Mth.DEG_TO_RAD;
                    if (diff > span) continue;
                    double px = x + 0.5;
                    double pz = z + 0.5;
                    float out = -main.shape(px, y, pz);
                    float allowed = depth * (1.0F - diff / span);
                    if (out < 0.0F || out > allowed) continue;
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir()) continue;
                    this.setBlock(level, pos, Blocks.GRASS_BLOCK.defaultBlockState());
                    this.setBlock(level, pos.below(), out > allowed - 1.0F ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    BlockPos above = pos.above();
                    if (level.getBlockState(above).isAir()) {
                        float plant = random.nextFloat();
                        if (plant < 0.35F) {
                            this.setBlock(level, above, Blocks.SHORT_GRASS.defaultBlockState());
                        } else if (plant < 0.5F) {
                            this.setBlock(level, above, Blocks.FERN.defaultBlockState());
                        } else if (plant < 0.62F) {
                            this.setBlock(level, above, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
                        }
                    }
                }
            }
        }
    }

    private void decorateSummit(WorldGenLevel level, ChunkGenerator generator, RandomSource random, List<BlockPos> summit, Spire main, int cx, int cz) {
        if (summit.isEmpty()) {
            return;
        }
        var registry = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        Holder<ConfiguredFeature<?, ?>> pine = registry.getHolderOrThrow(OWConfiguredFeatures.PINE);
        Holder<ConfiguredFeature<?, ?>> giantPine = registry.getHolderOrThrow(OWConfiguredFeatures.GIANT_PINE);
        Holder<ConfiguredFeature<?, ?>> bush = registry.getHolderOrThrow(TreeFeatures.JUNGLE_BUSH);

        int trees = Math.max(1, Math.min(7, summit.size() / 16));
        BlockPos mainCenter = BlockPos.containing(main.x(), main.top(), main.z());
        for (int i = 0; i < trees; i++) {
            BlockPos spot = summit.get(random.nextInt(summit.size()));
            if (spot.distManhattan(mainCenter) > main.radius() + 4 && random.nextBoolean()) {
                spot = summit.get(random.nextInt(summit.size()));
            }
            if (!this.inReach(spot.getX(), spot.getZ(), cx, cz) || Math.abs(spot.getX() - cx) > 12 || Math.abs(spot.getZ() - cz) > 12) continue;
            boolean giant = i < 2 && random.nextFloat() < 0.5F;
            this.placeTree(level, generator, random, giant ? giantPine : pine, spot);
        }

        int bushes = summit.size() / 10;
        for (int i = 0; i < bushes; i++) {
            BlockPos spot = summit.get(random.nextInt(summit.size()));
            if (Math.abs(spot.getX() - cx) > 14 || Math.abs(spot.getZ() - cz) > 14) continue;
            this.placeTree(level, generator, random, bush, spot);
        }

        for (BlockPos spot : summit) {
            if (!level.getBlockState(spot).isAir() || !level.getBlockState(spot.below()).is(Blocks.GRASS_BLOCK)) continue;
            float plant = random.nextFloat();
            if (plant < 0.4F) {
                this.setBlock(level, spot, Blocks.SHORT_GRASS.defaultBlockState());
            } else if (plant < 0.52F) {
                this.setBlock(level, spot, Blocks.FERN.defaultBlockState());
            } else if (plant < 0.6F) {
                this.setBlock(level, spot, Blocks.MOSS_CARPET.defaultBlockState());
            }
        }
    }

    private void placeTree(WorldGenLevel level, ChunkGenerator generator, RandomSource random, Holder<ConfiguredFeature<?, ?>> tree, BlockPos spot) {
        if (!level.getBlockState(spot.below()).is(Blocks.GRASS_BLOCK) || !level.getBlockState(spot).isAir()
                || !level.getFluidState(spot).is(Fluids.EMPTY)) {
            return;
        }
        tree.value().place(level, generator, random, spot);
    }
}
