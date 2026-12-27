package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class SubmarineLightGeometry {

    public static final SubmarineLightGeometry INSTANCE = new SubmarineLightGeometry();

    private static final int MAX_PENDING = 12;
    private static final int MAX_SUBMITTED_PER_FRAME = 6;
    private static final int UNUSED_FRAMES = 1200;

    static final class Section {
        final SectionPos pos;
        @Nullable
        VertexBuffer buffer;
        boolean dirty = true;
        boolean pending;
        long lastUsed;

        Section(SectionPos pos) {
            this.pos = pos;
        }

        private void release() {
            if (buffer != null) buffer.close();
            buffer = null;
        }
    }

    private record Result(int epoch, long key, @Nullable ByteBufferBuilder storage, @Nullable MeshData mesh) {
        private void discard() {
            if (mesh != null) mesh.close();
            if (storage != null) storage.close();
        }
    }

    private final Long2ObjectMap<Section> sections = new Long2ObjectOpenHashMap<>();
    private final Queue<Result> results = new ConcurrentLinkedQueue<>();
    @Nullable
    private ClientLevel level;
    private int epoch;
    private int pending;
    private long frame;

    private SubmarineLightGeometry() {
    }

    void clear() {
        epoch++;
        pending = 0;
        for (Section section : sections.values()) section.release();
        sections.clear();
    }

    public void blockChanged(BlockPos pos) {
        if (sections.isEmpty()) return;
        int minX = SectionPos.blockToSectionCoord(pos.getX() - 1), maxX = SectionPos.blockToSectionCoord(pos.getX() + 1);
        int minY = SectionPos.blockToSectionCoord(pos.getY() - 1), maxY = SectionPos.blockToSectionCoord(pos.getY() + 1);
        int minZ = SectionPos.blockToSectionCoord(pos.getZ() - 1), maxZ = SectionPos.blockToSectionCoord(pos.getZ() + 1);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Section section = sections.get(SectionPos.asLong(x, y, z));
                    if (section != null) section.dirty = true;
                }
            }
        }
    }

    public void chunkChanged(ChunkPos chunk) {
        for (Section section : sections.values()) {
            if (Math.abs(section.pos.x() - chunk.x) <= 1 && Math.abs(section.pos.z() - chunk.z) <= 1) section.dirty = true;
        }
    }

    void beginFrame(ClientLevel current) {
        if (current != level) {
            clear();
            level = current;
        }
        frame++;
        receive();
        if (frame % 200 == 0) evict();
    }

    void idle() {
        if (sections.isEmpty() && results.isEmpty()) return;
        frame++;
        receive();
        if (frame % 200 == 0) evict();
    }

    @FunctionalInterface
    interface SectionFilter {
        boolean reaches(double centerX, double centerY, double centerZ);
    }

    List<Section> collect(SubmarineSpotlight light) {
        return collect(light.center, light.range + 2.0, light::reachesSection);
    }

    List<Section> collect(Vec3 center, double reach) {
        return collect(center, reach, (x, y, z) -> true);
    }

    private List<Section> collect(Vec3 center, double reach, SectionFilter filter) {
        List<Section> found = new ArrayList<>();
        if (level == null) return found;
        int minX = SectionPos.blockToSectionCoord(center.x - reach), maxX = SectionPos.blockToSectionCoord(center.x + reach);
        int minZ = SectionPos.blockToSectionCoord(center.z - reach), maxZ = SectionPos.blockToSectionCoord(center.z + reach);
        int minY = Math.max(level.getMinSection(), SectionPos.blockToSectionCoord(center.y - reach));
        int maxY = Math.min(level.getMaxSection() - 1, SectionPos.blockToSectionCoord(center.y + reach));
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!level.hasChunk(x, z)) continue;
                for (int y = minY; y <= maxY; y++) {
                    if (!filter.reaches((x << 4) + 8, (y << 4) + 8, (z << 4) + 8)) continue;
                    long key = SectionPos.asLong(x, y, z);
                    Section section = sections.get(key);
                    if (section == null) {
                        section = new Section(SectionPos.of(x, y, z));
                        sections.put(key, section);
                    }
                    section.lastUsed = frame;
                    found.add(section);
                }
            }
        }
        return found;
    }

    void rebuild(List<Section> wanted, Vec3 origin) {
        if (level == null || pending >= MAX_PENDING) return;
        List<Section> queue = new ArrayList<>();
        for (Section section : wanted) {
            if (section.dirty && !section.pending) queue.add(section);
        }
        if (queue.isEmpty()) return;
        queue.sort(Comparator.comparingDouble(section -> section.pos.center().distToCenterSqr(origin)));
        RenderRegionCache regions = new RenderRegionCache();
        int submitted = 0;
        for (Section section : queue) {
            if (submitted >= MAX_SUBMITTED_PER_FRAME || pending >= MAX_PENDING) break;
            section.dirty = false;
            RenderChunkRegion region = regions.createRegion(level, section.pos);
            if (region == null) {
                section.release();
                continue;
            }
            section.pending = true;
            pending++;
            submitted++;
            int jobEpoch = epoch;
            BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
            Util.backgroundExecutor().execute(() -> results.add(build(jobEpoch, section.pos, region, dispatcher)));
        }
    }

    private void receive() {
        Result result;
        while ((result = results.poll()) != null) {
            if (result.epoch() != epoch) {
                result.discard();
                continue;
            }
            pending--;
            Section section = sections.get(result.key());
            if (section == null) {
                result.discard();
                continue;
            }
            section.pending = false;
            if (result.mesh() == null) {
                section.release();
            } else {
                if (section.buffer == null) section.buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                section.buffer.bind();
                section.buffer.upload(result.mesh());
                VertexBuffer.unbind();
            }
            if (result.storage() != null) result.storage().close();
        }
    }

    private void evict() {
        ObjectIterator<Section> iterator = sections.values().iterator();
        while (iterator.hasNext()) {
            Section section = iterator.next();
            if (section.pending || frame - section.lastUsed < UNUSED_FRAMES) continue;
            section.release();
            iterator.remove();
        }
    }

    private static Result build(int epoch, SectionPos section, RenderChunkRegion region, BlockRenderDispatcher dispatcher) {
        ByteBufferBuilder storage = new ByteBufferBuilder(65536);
        try {
            BufferBuilder builder = new BufferBuilder(storage, VertexFormat.Mode.QUADS, SubmarineLightShaders.FORMAT);
            QuadCollector collector = new QuadCollector(builder);
            BlockAndTintGetter view = new UnshadedView(region);
            RandomSource random = RandomSource.create();
            PoseStack pose = new PoseStack();
            BlockPos origin = section.origin();
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(15, 15, 15))) {
                BlockState state = region.getBlockState(pos);
                if (state.getRenderShape() != RenderShape.MODEL || isBuried(region, pos, cursor)) continue;
                BakedModel model = dispatcher.getBlockModel(state);
                ModelData data = model.getModelData(region, pos, state, region.getModelData(pos));
                random.setSeed(state.getSeed(pos));
                for (RenderType type : model.getRenderTypes(state, random, data)) {
                    if (type == RenderType.translucent() || type == RenderType.tripwire()) continue;
                    collector.sharp = type == RenderType.cutout();
                    pose.pushPose();
                    pose.translate(pos.getX() - origin.getX(), pos.getY() - origin.getY(), pos.getZ() - origin.getZ());
                    dispatcher.renderBatched(state, pos, view, pose, collector, true, random, data, type);
                    pose.popPose();
                }
            }
            MeshData mesh = builder.build();
            if (mesh == null) {
                storage.close();
                return new Result(epoch, section.asLong(), null, null);
            }
            return new Result(epoch, section.asLong(), storage, mesh);
        } catch (RuntimeException e) {
            storage.close();
            return new Result(epoch, section.asLong(), null, null);
        }
    }

    private static boolean isBuried(RenderChunkRegion region, BlockPos pos, BlockPos.MutableBlockPos cursor) {
        for (Direction direction : Direction.values()) {
            cursor.setWithOffset(pos, direction);
            if (!region.getBlockState(cursor).isSolidRender(region, cursor)) return false;
        }
        return true;
    }

    private static final class QuadCollector implements VertexConsumer {
        private final BufferBuilder target;
        private final float[] x = new float[4], y = new float[4], z = new float[4], u = new float[4], v = new float[4];
        private final int[] color = new int[4], light = new int[4];
        private int count;
        private boolean sharp;

        private QuadCollector(BufferBuilder target) {
            this.target = target;
        }

        @Override
        public void addVertex(float px, float py, float pz, int argb, float tu, float tv, int overlay, int packedLight, float nx, float ny, float nz) {
            x[count] = px;
            y[count] = py;
            z[count] = pz;
            u[count] = tu;
            v[count] = tv;
            color[count] = argb;
            light[count] = packedLight;
            if (++count == 4) flush(nx, ny, nz);
        }

        private void flush(float fallbackX, float fallbackY, float fallbackZ) {
            count = 0;
            float ax = x[2] - x[0], ay = y[2] - y[0], az = z[2] - z[0];
            float bx = x[3] - x[1], by = y[3] - y[1], bz = z[3] - z[1];
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
            if (length < 1.0E-6f) {
                nx = fallbackX;
                ny = fallbackY;
                nz = fallbackZ;
            } else {
                nx /= length;
                ny /= length;
                nz /= length;
            }
            int alpha = sharp ? 0 : 255;
            for (int i = 0; i < 4; i++) {
                target.addVertex(x[i], y[i], z[i])
                        .setUv(u[i], v[i])
                        .setColor((color[i] >> 16) & 0xFF, (color[i] >> 8) & 0xFF, color[i] & 0xFF, alpha)
                        .setLight(light[i])
                        .setNormal(nx, ny, nz);
            }
        }

        @Override
        public VertexConsumer addVertex(float px, float py, float pz) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float tu, float tv) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int tu, int tv) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int tu, int tv) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float nx, float ny, float nz) {
            return this;
        }
    }

    private record UnshadedView(RenderChunkRegion region) implements BlockAndTintGetter {
        @Override
        public float getShade(Direction direction, boolean shade) {
            return 1.0f;
        }

        @Override
        public float getShade(float normalX, float normalY, float normalZ, boolean shade) {
            return 1.0f;
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return region.getLightEngine();
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver resolver) {
            return region.getBlockTint(pos, resolver);
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return region.getBlockEntity(pos);
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return region.getBlockState(pos);
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return region.getFluidState(pos);
        }

        @Override
        public int getHeight() {
            return region.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return region.getMinBuildHeight();
        }

        @Override
        public ModelData getModelData(BlockPos pos) {
            return region.getModelData(pos);
        }

        @Override
        public AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
            return region.getAuxLightManager(pos);
        }
    }
}
