package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Mole;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class MoleMoundRenderer {

    private static final float RISE_TICKS = 3.5f;
    private static final float RING_DELAY = 1.2f;
    private static final float SINK_TICKS = 14f;
    private static final float SINK_STAGGER = 6f;

    private static final int MID_CLODS = 5;
    private static final int BASE_CLODS = 8;
    private static final int SCATTER_CLODS = 3;

    private record Clod(BlockState state, double x, double y, double z, float size, float yaw, float pitch, float roll,
                        float delay, float sinkDelay) {}

    private record Mound(Vec3 at, long start, List<Clod> clods) {}

    private static final List<Mound> MOUNDS = new ArrayList<>();

    private MoleMoundRenderer() {
    }

    public static void receive(Vec3 at, int stateId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        BlockState state = Block.stateById(stateId);
        if (state.isAir()) return;
        RandomSource random = RandomSource.create(Mth.getSeed(BlockPos.containing(at)) ^ mc.level.getGameTime());
        MOUNDS.add(new Mound(at, mc.level.getGameTime(), buildClods(state, random)));
    }

    private static List<Clod> buildClods(BlockState state, RandomSource random) {
        List<Clod> clods = new ArrayList<>();
        ring(clods, state, random, BASE_CLODS, 0.36, 0.05, 0.19f, 0.26f, 0f);
        ring(clods, state, random, MID_CLODS, 0.19, 0.15, 0.23f, 0.29f, RING_DELAY);
        clods.add(clod(state, random, 0.0, 0.25, 0.0, 0.28f, 0.32f, RING_DELAY * 2f));
        for (int i = 0; i < SCATTER_CLODS; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double radius = 0.55 + random.nextDouble() * 0.15;
            clods.add(clod(state, random, Math.cos(angle) * radius, 0.03, Math.sin(angle) * radius, 0.11f, 0.15f, RING_DELAY * 0.5f));
        }
        return clods;
    }

    private static void ring(List<Clod> clods, BlockState state, RandomSource random, int count, double radius, double height,
                             float minSize, float maxSize, float delay) {
        double offset = random.nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < count; i++) {
            double angle = offset + Mth.TWO_PI * i / count + (random.nextDouble() - 0.5) * 0.4;
            double r = radius + (random.nextDouble() - 0.5) * 0.08;
            clods.add(clod(state, random, Math.cos(angle) * r, height + random.nextDouble() * 0.03, Math.sin(angle) * r, minSize, maxSize, delay));
        }
    }

    private static Clod clod(BlockState state, RandomSource random, double x, double y, double z, float minSize, float maxSize, float delay) {
        BlockState look = state;
        if (state.is(Blocks.DIRT) && random.nextInt(3) == 0) look = Blocks.COARSE_DIRT.defaultBlockState();
        return new Clod(look, x + (random.nextDouble() - 0.5) * 0.05, y, z + (random.nextDouble() - 0.5) * 0.05,
                Mth.lerp(random.nextFloat(), minSize, maxSize), random.nextFloat() * 360f, (random.nextFloat() - 0.5f) * 50f,
                (random.nextFloat() - 0.5f) * 50f, delay + random.nextFloat() * 0.6f, random.nextFloat() * SINK_STAGGER);
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || MOUNDS.isEmpty()) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = mc.level.getGameTime();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        Iterator<Mound> iterator = MOUNDS.iterator();
        while (iterator.hasNext()) {
            Mound mound = iterator.next();
            float age = now - mound.start() + partialTick;
            if (age > Mole.MOUND_LIFETIME_TICKS || age < -20f) {
                iterator.remove();
                continue;
            }
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(mound.at().x, mound.at().y + 0.1, mound.at().z));
            float sinkStart = Mole.MOUND_LIFETIME_TICKS - SINK_TICKS - SINK_STAGGER;
            for (Clod clod : mound.clods()) {
                float rise = Mth.clamp((age - clod.delay()) / RISE_TICKS, 0f, 1f);
                if (rise <= 0f) continue;
                float sink = Mth.clamp((age - sinkStart - clod.sinkDelay()) / SINK_TICKS, 0f, 1f);
                float grow = easeOutBack(rise);
                float size = clod.size() * Math.max(0f, grow) * (1f - 0.35f * sink);
                if (size <= 0.01f) continue;
                double lift = (clod.y() + clod.size() * 0.35) * (1f - sink * sink) - clod.size() * (1f - rise) - sink * sink * clod.size();

                poseStack.pushPose();
                poseStack.translate(mound.at().x + clod.x() - cam.x, mound.at().y + lift - cam.y, mound.at().z + clod.z() - cam.z);
                poseStack.mulPose(Axis.YP.rotationDegrees(clod.yaw()));
                poseStack.mulPose(Axis.XP.rotationDegrees(clod.pitch()));
                poseStack.mulPose(Axis.ZP.rotationDegrees(clod.roll()));
                poseStack.scale(size, size, size);
                poseStack.translate(-0.5f, -0.5f, -0.5f);
                mc.getBlockRenderer().renderSingleBlock(clod.state(), poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }
        }
        buffers.endBatch();
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1f;
        float u = t - 1f;
        return 1f + c3 * u * u * u + c1 * u * u;
    }
}
