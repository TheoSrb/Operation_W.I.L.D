package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Rhinoceros;
import net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class OrangutanQuakeRenderer {

    private static final float RISE_TICKS = 3f;
    private static final float HOLD_TICKS = 7f;
    private static final float SINK_TICKS = 10f;
    private static final float LIFETIME_MARGIN = 4f;
    private static final int SEARCH_UP = 2;
    private static final int SEARCH_DOWN = 5;

    private static final class Slab {
        final BlockState state;
        final double x, groundY, z;
        final float delay, height, size, yaw, pitch, roll;
        boolean popped;

        Slab(BlockState state, double x, double groundY, double z, float delay, float height, float size, float yaw, float pitch, float roll) {
            this.state = state;
            this.x = x;
            this.groundY = groundY;
            this.z = z;
            this.delay = delay;
            this.height = height;
            this.size = size;
            this.yaw = yaw;
            this.pitch = pitch;
            this.roll = roll;
        }
    }

    private record Quake(long start, float lifetime, List<Slab> slabs) {}

    private static final List<Quake> QUAKES = new ArrayList<>();

    private OrangutanQuakeRenderer() {
    }

    public static void receive(OrangutanQuakePacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        RandomSource random = RandomSource.create(Mth.getSeed(BlockPos.containing(packet.x(), packet.y(), packet.z())) ^ level.getGameTime());
        List<Slab> slabs = packet.mode() == OrangutanQuakePacket.RING
                ? buildRing(level, random, packet)
                : buildWave(level, random, packet);
        if (slabs.isEmpty()) return;
        float last = 0f;
        for (Slab slab : slabs) last = Math.max(last, slab.delay);
        QUAKES.add(new Quake(level.getGameTime(), last + RISE_TICKS + HOLD_TICKS + SINK_TICKS + LIFETIME_MARGIN, slabs));
    }

    private static List<Slab> buildWave(ClientLevel level, RandomSource random, OrangutanQuakePacket packet) {
        List<Slab> slabs = new ArrayList<>();
        Vec3 forward = new Vec3(packet.dirX(), 0, packet.dirZ());
        if (forward.lengthSqr() < 1.0E-4) return slabs;
        forward = forward.normalize();
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        for (int row = 0; row < Rhinoceros.THUNDER_ROWS; row++) {
            double distance = Rhinoceros.THUNDER_START + row;
            double halfWidth = RhinocerosEntity.thunderHalfWidth(row);
            int columns = Mth.floor(halfWidth);
            for (int column = -columns; column <= columns; column++) {
                double across = column + (random.nextDouble() - 0.5) * 0.3;
                double along = distance + (random.nextDouble() - 0.5) * 0.3;
                double x = packet.x() + forward.x * along + side.x * across;
                double z = packet.z() + forward.z * along + side.z * across;
                float edge = (float) (1.0 - Math.abs(across) / (halfWidth + 1.0));
                float delay = row * Rhinoceros.THUNDER_ROW_DELAY + Math.abs(column) * 0.4f + random.nextFloat() * 0.6f;
                float height = (0.55f + 0.65f * edge) * (0.85f + random.nextFloat() * 0.3f);
                float outward = column == 0 ? (random.nextFloat() - 0.5f) * 10f : Math.signum(column) * (8f + random.nextFloat() * 14f);
                addSlab(slabs, level, random, x, packet.y(), z, delay, height, outward, (float) Math.toDegrees(Math.atan2(forward.x, forward.z)));
            }
        }
        return slabs;
    }

    private static List<Slab> buildRing(ClientLevel level, RandomSource random, OrangutanQuakePacket packet) {
        List<Slab> slabs = new ArrayList<>();
        double radius = Math.max(1.5, packet.radius());
        for (double ring = 1.3; ring <= radius; ring += 1.0) {
            int count = Math.max(6, Mth.ceil(Mth.TWO_PI * ring / 1.05));
            double offset = random.nextDouble() * Mth.TWO_PI;
            float falloff = (float) (1.0 - 0.45 * ring / radius);
            for (int i = 0; i < count; i++) {
                double angle = offset + Mth.TWO_PI * i / count;
                double r = ring + (random.nextDouble() - 0.5) * 0.25;
                double x = packet.x() + Math.cos(angle) * r;
                double z = packet.z() + Math.sin(angle) * r;
                float delay = (float) (ring - 1.3) * 1.2f + random.nextFloat() * 0.5f;
                float height = (0.4f + 0.5f * falloff) * (0.85f + random.nextFloat() * 0.3f);
                float yaw = (float) Math.toDegrees(Math.atan2(Math.cos(angle), Math.sin(angle))) + 90f;
                addSlab(slabs, level, random, x, packet.y(), z, delay, height, 10f + random.nextFloat() * 14f, yaw);
            }
        }
        return slabs;
    }

    private static void addSlab(List<Slab> slabs, ClientLevel level, RandomSource random, double x, double y, double z,
                                float delay, float height, float tilt, float facing) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int baseY = Mth.floor(y);
        for (int dy = SEARCH_UP; dy >= -SEARCH_DOWN; dy--) {
            cursor.set(Mth.floor(x), baseY + dy - 1, Mth.floor(z));
            BlockState state = level.getBlockState(cursor);
            if (state.isAir() || state.getRenderShape() != RenderShape.MODEL || !state.isCollisionShapeFullBlock(level, cursor)) continue;
            BlockState above = level.getBlockState(cursor.above());
            if (above.isCollisionShapeFullBlock(level, cursor.above())) continue;
            slabs.add(new Slab(state, x, cursor.getY() + 1.0, z, delay, height, 0.92f + random.nextFloat() * 0.1f,
                    facing + (random.nextFloat() - 0.5f) * 30f, tilt, (random.nextFloat() - 0.5f) * 16f));
            return;
        }
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || QUAKES.isEmpty()) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = mc.level.getGameTime();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        Iterator<Quake> iterator = QUAKES.iterator();
        while (iterator.hasNext()) {
            Quake quake = iterator.next();
            float age = now - quake.start() + partialTick;
            if (age > quake.lifetime() || age < -20f) {
                iterator.remove();
                continue;
            }
            for (Slab slab : quake.slabs()) {
                float local = age - slab.delay;
                if (local <= 0f) continue;
                if (!slab.popped) {
                    slab.popped = true;
                    for (int i = 0; i < 3; i++) {
                        mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, slab.state),
                                slab.x + (mc.level.random.nextDouble() - 0.5) * 0.8, slab.groundY + 0.1, slab.z + (mc.level.random.nextDouble() - 0.5) * 0.8,
                                0, 0.25, 0);
                    }
                }
                float rise = Mth.clamp(local / RISE_TICKS, 0f, 1f);
                float sink = Mth.clamp((local - RISE_TICKS - HOLD_TICKS) / SINK_TICKS, 0f, 1f);
                if (sink >= 1f) continue;
                float lift = slab.height * easeOutBack(rise) * (1f - sink * sink);
                float tilt = Mth.lerp(rise, 0f, 1f) * (1f - sink);

                int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(slab.x, slab.groundY + 0.2, slab.z));
                poseStack.pushPose();
                poseStack.translate(slab.x - cam.x, slab.groundY - 0.5 + lift - cam.y, slab.z - cam.z);
                poseStack.mulPose(Axis.YP.rotationDegrees(slab.yaw));
                poseStack.mulPose(Axis.XP.rotationDegrees(slab.pitch * tilt));
                poseStack.mulPose(Axis.ZP.rotationDegrees(slab.roll * tilt));
                poseStack.scale(slab.size, slab.size, slab.size);
                poseStack.translate(-0.5f, -0.5f, -0.5f);
                mc.getBlockRenderer().renderSingleBlock(slab.state, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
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
