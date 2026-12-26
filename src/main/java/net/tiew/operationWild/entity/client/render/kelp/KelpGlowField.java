package net.tiew.operationWild.entity.client.render.kelp;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

final class KelpGlowField {

    private static final float RADIUS = 9.0f;
    private static final float DETOUR = 0.6f;
    private static final int MARGIN = 11;
    private static final int SIZE = 16 + MARGIN * 2;
    private static final int[] STEPS = {1, -1, SIZE, -SIZE, SIZE * SIZE, -SIZE * SIZE};

    private final float[] glow = new float[SIZE * SIZE * SIZE];
    private final boolean[] solid = new boolean[SIZE * SIZE * SIZE];

    private KelpGlowField() {
    }

    @Nullable
    static KelpGlowField compute(RenderChunkRegion region, BlockPos origin) {
        KelpGlowField field = new KelpGlowField();
        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        int[] source = new int[SIZE * SIZE * SIZE];
        int[] steps = new int[SIZE * SIZE * SIZE];
        Arrays.fill(source, -1);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = 0; y < SIZE; y++) {
            for (int z = 0; z < SIZE; z++) {
                for (int x = 0; x < SIZE; x++) {
                    cursor.set(origin.getX() + x - MARGIN, origin.getY() + y - MARGIN, origin.getZ() + z - MARGIN);
                    BlockState state = region.getBlockState(cursor);
                    int cell = index(x, y, z);
                    field.solid[cell] = state.isSolidRender(region, cursor);
                    if (!KelpGlowGeometry.isBulb(state)) continue;
                    source[cell] = cell;
                    field.glow[cell] = 1.0f;
                    queue.enqueue(cell);
                }
            }
        }
        if (queue.isEmpty()) return null;

        while (!queue.isEmpty()) {
            int cell = queue.dequeueInt();
            int x = cell % SIZE, z = cell / SIZE % SIZE, y = cell / (SIZE * SIZE);
            for (int i = 0; i < STEPS.length; i++) {
                int axis = i < 2 ? x : i < 4 ? z : y;
                if (axis == ((i & 1) == 0 ? SIZE - 1 : 0)) continue;
                int next = cell + STEPS[i];
                if (field.solid[next] || source[next] >= 0) continue;
                int from = source[cell];
                float dx = next % SIZE - from % SIZE, dz = next / SIZE % SIZE - from / SIZE % SIZE, dy = next / (SIZE * SIZE) - from / (SIZE * SIZE);
                float distance = Math.max(Mth.sqrt(dx * dx + dy * dy + dz * dz), (steps[cell] + 1) * DETOUR);
                if (distance >= RADIUS) continue;
                source[next] = from;
                steps[next] = steps[cell] + 1;
                field.glow[next] = 1.0f - distance / RADIUS;
                queue.enqueue(next);
            }
        }
        return field;
    }

    boolean isLitAround(int x, int y, int z) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (glow[index(x + dx + MARGIN, y + dy + MARGIN, z + dz + MARGIN)] > 0.0f) return true;
                }
            }
        }
        return false;
    }

    float sample(float x, float y, float z) {
        float px = x + MARGIN - 0.5f, py = y + MARGIN - 0.5f, pz = z + MARGIN - 0.5f;
        int x0 = Mth.floor(px), y0 = Mth.floor(py), z0 = Mth.floor(pz);
        float fx = px - x0, fy = py - y0, fz = pz - z0;
        float total = 0.0f, weight = 0.0f;
        for (int i = 0; i < 8; i++) {
            int cx = x0 + (i & 1), cy = y0 + (i >> 1 & 1), cz = z0 + (i >> 2);
            if (cx < 0 || cy < 0 || cz < 0 || cx >= SIZE || cy >= SIZE || cz >= SIZE) continue;
            int cell = index(cx, cy, cz);
            if (solid[cell]) continue;
            float share = ((i & 1) == 0 ? 1.0f - fx : fx) * ((i >> 1 & 1) == 0 ? 1.0f - fy : fy) * (i >> 2 == 0 ? 1.0f - fz : fz);
            total += glow[cell] * share;
            weight += share;
        }
        return weight < 1.0E-4f ? 0.0f : total / weight;
    }

    private static int index(int x, int y, int z) {
        return x + z * SIZE + y * SIZE * SIZE;
    }
}
