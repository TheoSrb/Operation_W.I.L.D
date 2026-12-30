package net.tiew.operationWild.entity.client.render.kelp;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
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
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.AbyssalKelpBlock;
import net.tiew.operationWild.block.custom.GlowingKelpBlock;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightShaders;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class KelpGlowGeometry {

    public static final KelpGlowGeometry INSTANCE = new KelpGlowGeometry();

    private static final int VIEW_SECTIONS = 4;
    private static final int MAX_PENDING = 8;
    private static final int UNUSED_FRAMES = 1200;
    private static final float KELP_SHARE = 0.55f;

    static final class Section {
        final SectionPos pos;
        @Nullable
        VertexBuffer buffer;
        private boolean dirty = true;
        private boolean pending;
        private long lastUsed;

        private Section(SectionPos pos) {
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

    private final LongOpenHashSet sources = new LongOpenHashSet();
    private final Long2ObjectMap<Section> sections = new Long2ObjectOpenHashMap<>();
    private final Queue<Result> results = new ConcurrentLinkedQueue<>();
    @Nullable
    private ClientLevel level;
    private int epoch;
    private int pending;
    private long frame;

    private KelpGlowGeometry() {
    }

    static boolean isBulb(BlockState state) {
        return state.getBlock() instanceof GlowingKelpBlock ? state.getValue(GlowingKelpBlock.BULBS) : state.is(OWBlocks.POTTED_GLOWING_KELP);
    }

    void clearMeshes() {
        epoch++;
        pending = 0;
        for (Section section : sections.values()) section.release();
        sections.clear();
    }

    private void follow(@Nullable ClientLevel current) {
        if (current == level) return;
        clearMeshes();
        sources.clear();
        level = current;
    }

    void chunkLoaded(ClientLevel current, ChunkAccess chunk) {
        follow(current);
        ChunkPos pos = chunk.getPos();
        for (int i = 0; i < chunk.getSectionsCount(); i++) {
            long key = SectionPos.asLong(pos.x, chunk.getSectionYFromSectionIndex(i), pos.z);
            if (chunk.getSection(i).maybeHas(KelpGlowGeometry::isBulb)) sources.add(key);
            else sources.remove(key);
        }
        for (Section section : sections.values()) {
            if (Math.abs(section.pos.x() - pos.x) <= 1 && Math.abs(section.pos.z() - pos.z) <= 1) section.dirty = true;
        }
    }

    void chunkUnloaded(ClientLevel current, ChunkPos pos) {
        if (current != level || sources.isEmpty()) return;
        LongIterator iterator = sources.iterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            if (SectionPos.x(key) == pos.x && SectionPos.z(key) == pos.z) iterator.remove();
        }
    }

    public void blockChanged(BlockPos pos, BlockState newState) {
        if (isBulb(newState)) sources.add(SectionPos.asLong(pos));
        if (sections.isEmpty()) return;
        int x = SectionPos.blockToSectionCoord(pos.getX()), y = SectionPos.blockToSectionCoord(pos.getY()), z = SectionPos.blockToSectionCoord(pos.getZ());
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Section section = sections.get(SectionPos.asLong(x + dx, y + dy, z + dz));
                    if (section != null) section.dirty = true;
                }
            }
        }
    }

    boolean hasSources() {
        return !sources.isEmpty();
    }

    List<Section> collect(ClientLevel current, Vec3 camera) {
        follow(current);
        frame++;
        receive();
        if (frame % 200 == 0) evict();
        List<Section> found = new ArrayList<>();
        if (sources.isEmpty()) return found;
        int cx = SectionPos.blockToSectionCoord(camera.x), cy = SectionPos.blockToSectionCoord(camera.y), cz = SectionPos.blockToSectionCoord(camera.z);
        LongIterator iterator = sources.iterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            int x = SectionPos.x(key), y = SectionPos.y(key), z = SectionPos.z(key);
            if (Math.abs(x - cx) > VIEW_SECTIONS || Math.abs(y - cy) > VIEW_SECTIONS || Math.abs(z - cz) > VIEW_SECTIONS) continue;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) use(x + dx, y + dy, z + dz, found);
                }
            }
        }
        rebuild(found, camera);
        found.removeIf(section -> section.buffer == null);
        return found;
    }

    private void use(int x, int y, int z, List<Section> found) {
        if (y < level.getMinSection() || y >= level.getMaxSection() || !level.hasChunk(x, z)) return;
        long key = SectionPos.asLong(x, y, z);
        Section section = sections.get(key);
        if (section == null) {
            section = new Section(SectionPos.of(x, y, z));
            sections.put(key, section);
        }
        if (section.lastUsed == frame) return;
        section.lastUsed = frame;
        found.add(section);
    }

    private void rebuild(List<Section> wanted, Vec3 camera) {
        if (pending >= MAX_PENDING) return;
        List<Section> queue = new ArrayList<>();
        for (Section section : wanted) {
            if (section.dirty && !section.pending) queue.add(section);
        }
        if (queue.isEmpty()) return;
        queue.sort(Comparator.comparingDouble(section -> section.pos.center().distToCenterSqr(camera)));
        RenderRegionCache regions = new RenderRegionCache();
        for (Section section : queue) {
            if (pending >= MAX_PENDING) break;
            section.dirty = false;
            RenderChunkRegion region = regions.createRegion(level, section.pos);
            if (region == null) {
                section.release();
                continue;
            }
            section.pending = true;
            pending++;
            int jobEpoch = epoch;
            BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
            Util.backgroundExecutor().execute(() -> results.add(build(jobEpoch, section.pos, region, dispatcher)));
        }
    }

    private void receive() {
        Result result;
        while ((result = results.poll()) != null) {
            Section section = result.epoch() == epoch ? sections.get(result.key()) : null;
            if (result.epoch() == epoch) pending--;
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
        BlockPos origin = section.origin();
        ByteBufferBuilder storage = null;
        try {
            KelpGlowField field = KelpGlowField.compute(region, origin);
            if (field == null) return new Result(epoch, section.asLong(), null, null);
            storage = new ByteBufferBuilder(32768);
            BufferBuilder builder = new BufferBuilder(storage, VertexFormat.Mode.QUADS, SubmarineLightShaders.FORMAT);
            LitQuads collector = new LitQuads(builder, field);
            RandomSource random = RandomSource.create();
            PoseStack pose = new PoseStack();
            for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(15, 15, 15))) {
                BlockState state = region.getBlockState(pos);
                int x = pos.getX() - origin.getX(), y = pos.getY() - origin.getY(), z = pos.getZ() - origin.getZ();
                if (state.getRenderShape() != RenderShape.MODEL || !field.isLitAround(x, y, z)) continue;
                BakedModel model = dispatcher.getBlockModel(state);
                ModelData data = model.getModelData(region, pos, state, region.getModelData(pos));
                random.setSeed(state.getSeed(pos));
                for (RenderType type : model.getRenderTypes(state, random, data)) {
                    if (type == RenderType.translucent() || type == RenderType.tripwire()) continue;
                    collector.sharp = type == RenderType.cutout();
                    collector.kelp = state.getBlock() instanceof AbyssalKelpBlock || state.is(OWBlocks.POTTED_GLOWING_KELP) || state.is(OWBlocks.POTTED_ABYSSAL_KELP);
                    pose.pushPose();
                    pose.translate(x, y, z);
                    dispatcher.renderBatched(state, pos, region, pose, collector, true, random, data, type);
                    pose.popPose();
                }
            }
            MeshData mesh = builder.build();
            if (mesh != null) return new Result(epoch, section.asLong(), storage, mesh);
        } catch (RuntimeException ignored) {
            if (storage != null) storage.close();
            return new Result(epoch, section.asLong(), null, null);
        }
        storage.close();
        return new Result(epoch, section.asLong(), null, null);
    }

    private static final class LitQuads implements VertexConsumer {
        private final BufferBuilder target;
        private final KelpGlowField field;
        private final float[] x = new float[4], y = new float[4], z = new float[4], u = new float[4], v = new float[4], glow = new float[4];
        private final int[] color = new int[4], light = new int[4];
        private int count;
        private boolean sharp;
        private boolean kelp;

        private LitQuads(BufferBuilder target, KelpGlowField field) {
            this.target = target;
            this.field = field;
        }

        @Override
        public void addVertex(float px, float py, float pz, int argb, float tu, float tv, int overlay, int packedLight, float nx, float ny, float nz) {
            x[count] = px;
            y[count] = py;
            z[count] = pz;
            u[count] = tu;
            v[count] = tv;
            color[count] = kelp ? -1 : argb;
            light[count] = packedLight;
            if (++count == 4) flush();
        }

        private void flush() {
            count = 0;
            float ax = x[2] - x[0], ay = y[2] - y[0], az = z[2] - z[0];
            float bx = x[3] - x[1], by = y[3] - y[1], bz = z[3] - z[1];
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
            boolean flat = length > 1.0E-6f && Math.max(Math.abs(nx), Math.max(Math.abs(ny), Math.abs(nz))) > length * 0.98f;
            float push = flat ? 0.5f / length : 0.0f;
            float strongest = 0.0f;
            for (int i = 0; i < 4; i++) {
                glow[i] = field.sample(x[i] + nx * push, y[i] + ny * push, z[i] + nz * push) * (kelp ? KELP_SHARE : 1.0f);
                strongest = Math.max(strongest, glow[i]);
            }
            if (strongest < 0.01f) return;
            for (int i = 0; i < 4; i++) {
                target.addVertex(x[i], y[i], z[i])
                        .setUv(u[i], v[i])
                        .setColor((color[i] >> 16) & 0xFF, (color[i] >> 8) & 0xFF, color[i] & 0xFF, sharp ? 0 : 255)
                        .setLight(light[i])
                        .setNormal(glow[i], 0.0f, 0.0f);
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
}
