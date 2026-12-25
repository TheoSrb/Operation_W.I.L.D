package net.tiew.operationWild.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.tiew.operationWild.entity.skin.OWSkinFx;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class JellyfishLightningRenderer {

    private static final double RANGE = 48.0;
    private static final double STRIKE_RANGE = 14.0;
    private static final double BEACHED_DROP = 21.4 / 16.0;
    private static final float RESEED_MS = 40f;
    private static final double PIXEL = 1.0 / 16.0;
    private static final float CORE_WIDTH = (float) (PIXEL * 0.5);
    private static final float GLOW_WIDTH = (float) (PIXEL * 1.1);
    private static final float CRAWL_CORE_WIDTH = (float) (PIXEL * 0.4);
    private static final float CRAWL_GLOW_WIDTH = (float) (PIXEL * 0.8);
    private static final float FIRST_PERSON_REACH = 1.0f;
    private static final float[] CORE_COLOR = {0.82f, 0.92f, 1f};
    private static final float[] GLOW_COLOR = {0.3f, 0.45f, 0.75f};
    private static final float[] MEND_CORE_COLOR = {0.86f, 1f, 0.84f};
    private static final float[] MEND_GLOW_COLOR = {0.28f, 0.7f, 0.36f};
    private static final float WAVE_TICKS = 12f;
    private static final float WAVE_FADE_TICKS = 6f;
    private static final int WAVE_SEGMENTS = 48;
    private static final float MACE_TICKS = 14f;
    private static final float MACE_ARC_TICKS = 7f;
    private static final float MACE_BURST_TICKS = 4f;

    private static final Map<Integer, Integer> SEEN_WAVES = new HashMap<>();
    private static final List<Wave> WAVES = new ArrayList<>();
    private static final List<MaceShock> MACE_SHOCKS = new ArrayList<>();

    private JellyfishLightningRenderer() {}

    private record Tone(float[] core, float[] glow) {}

    private record Bolt(List<Vec3> points, float core, float glow, float alpha, Tone tone) {}

    private record Wave(Vec3 center, double radius, long seed, float start, Tone tone) {}

    private static final Tone PLAIN = new Tone(CORE_COLOR, GLOW_COLOR);
    private static final Tone MENDING = new Tone(MEND_CORE_COLOR, MEND_GLOW_COLOR);

    private record MaceShock(int attackerId, int targetId, float start) {}

    public static void addMaceShock(int attackerId, int targetId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) MACE_SHOCKS.add(new MaceShock(attackerId, targetId, mc.level.getGameTime()));
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SEEN_WAVES.clear();
        WAVES.clear();
        MACE_SHOCKS.clear();
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        float now = mc.level.getGameTime() + partial;
        List<JellyfishEntity> nearby = mc.level.getEntitiesOfClass(JellyfishEntity.class, new AABB(cam, cam).inflate(RANGE),
                j -> j.isAlive() && !j.isInvisible());

        List<Bolt> bolts = new ArrayList<>();
        for (JellyfishEntity jellyfish : nearby) {
            trackWave(jellyfish, now);
            if (jellyfish.isArcActive() || jellyfish.electricGlow(partial) > 0.02f) collectBolts(mc, camera, jellyfish, partial, bolts);
        }
        collectWaves(now, bolts);
        collectMaceShocks(mc, camera, partial, now, bolts);
        if (bolts.isEmpty()) return;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f matrix = pose.last().pose();

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (Bolt bolt : bolts) tube(buffer, matrix, bolt.points(), bolt.glow(), bolt.tone().glow(), bolt.alpha() * 0.5f);
        for (Bolt bolt : bolts) tube(buffer, matrix, bolt.points(), bolt.core(), bolt.tone().core(), bolt.alpha());
        MeshData mesh = buffer.build();
        if (mesh != null) {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            BufferUploader.drawWithShader(mesh);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
        pose.popPose();
    }

    private static Tone tone(JellyfishEntity jellyfish) {
        return new Tone(OWSkinFx.floats(jellyfish, CORE_COLOR, true), OWSkinFx.floats(jellyfish, GLOW_COLOR, false));
    }

    private static void trackWave(JellyfishEntity jellyfish, float now) {
        int count = jellyfish.getShockwaveCount();
        Integer seen = SEEN_WAVES.put(jellyfish.getId(), count);
        if (seen == null || count <= seen) return;
        WAVES.add(new Wave(jellyfish.bellPosition(1f), JellyfishEntity.SHOCKWAVE_RADIUS, jellyfish.getId() * 31L + count, now, tone(jellyfish)));
    }

    private static void collectWaves(float now, List<Bolt> bolts) {
        Iterator<Wave> it = WAVES.iterator();
        while (it.hasNext()) {
            Wave wave = it.next();
            float age = now - wave.start();
            if (age > WAVE_TICKS + WAVE_FADE_TICKS || age < -2f) {
                it.remove();
                continue;
            }
            float grow = Mth.clamp(age / WAVE_TICKS, 0f, 1f);
            float eased = 1f - (1f - grow) * (1f - grow) * (1f - grow);
            float alpha = age <= WAVE_TICKS ? 1f : 1f - (age - WAVE_TICKS) / WAVE_FADE_TICKS;
            double radius = wave.radius() * eased;
            if (radius < 0.2) continue;
            RandomSource random = RandomSource.create(wave.seed() * 7919L + (long) (age * 50f / RESEED_MS));
            ring(random, wave.center(), radius, 0.0, alpha, wave.tone(), bolts);
            ring(random, wave.center(), radius * 0.72, -0.5, alpha * 0.7f, wave.tone(), bolts);
        }
    }

    private static void ring(RandomSource random, Vec3 center, double radius, double drop, float alpha, Tone tone, List<Bolt> bolts) {
        List<Vec3> points = new ArrayList<>(WAVE_SEGMENTS + 1);
        Vec3 first = null;
        for (int i = 0; i < WAVE_SEGMENTS; i++) {
            double angle = i / (double) WAVE_SEGMENTS * Math.PI * 2;
            double wobble = (random.nextDouble() - 0.5) * 0.35;
            double y = drop + (random.nextDouble() - 0.5) * 0.3;
            Vec3 point = snap(center.add(Math.cos(angle) * (radius + wobble), y, Math.sin(angle) * (radius + wobble)));
            if (first == null) first = point;
            points.add(point);
        }
        points.add(first);
        bolts.add(new Bolt(points, CORE_WIDTH * 1.4f, GLOW_WIDTH * 1.6f, alpha, tone));
        for (int i = 0; i < 6; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            Vec3 foot = center.add(Math.cos(angle) * radius, drop, Math.sin(angle) * radius);
            Vec3 tip = foot.add((random.nextDouble() - 0.5) * 0.5, 0.4 + random.nextDouble() * 0.8, (random.nextDouble() - 0.5) * 0.5);
            bolts.add(new Bolt(jag(random, foot, tip, 3, 0.15), CORE_WIDTH, GLOW_WIDTH, alpha * 0.8f, tone));
        }
    }

    private static void collectBolts(Minecraft mc, Camera camera, JellyfishEntity jellyfish, float partial, List<Bolt> bolts) {
        boolean ownFirstPerson = jellyfish.getCarrier() == mc.player && mc.options.getCameraType().isFirstPerson();
        float charge = Math.min(1f, Math.max(jellyfish.electricGlow(partial), jellyfish.isArcActive() ? 1f : 0f));
        double scale = jellyfish.renderScale();
        Tone tone = tone(jellyfish);
        Vec3 bell = jellyfish.bellPosition(partial);
        if (!jellyfish.isCarried()) bell = bell.add(0, -jellyfish.landBlend(partial) * BEACHED_DROP * scale, 0);

        long step = (long) ((jellyfish.tickCount + partial) * 50f / RESEED_MS);
        long frame = step * 341873128712L + jellyfish.getId() * 132897987541L;
        RandomSource random = RandomSource.create(frame);

        if (!ownFirstPerson) {
            int crawls = 1 + Math.round(charge);
            for (int i = 0; i < crawls; i++) {
                Vec3 start = bell.add(onShell(random, 0.5 * scale, 0.1, 1.0));
                Vec3 end = random.nextFloat() < 0.55f
                        ? bell.add((random.nextDouble() - 0.5) * 0.9 * scale, -(0.35 + random.nextDouble() * 0.95) * scale, (random.nextDouble() - 0.5) * 0.9 * scale)
                        : bell.add(onShell(random, 0.5 * scale, -0.2, 0.6));
                bolts.add(new Bolt(jag(random, start, end, 4, 0.12 * scale), CRAWL_CORE_WIDTH * (float) scale,
                        CRAWL_GLOW_WIDTH * (float) scale, charge, tone));
            }
        }

        Vec3 from = ownFirstPerson
                ? camera.getPosition().add(new Vec3(camera.getLookVector()).scale(FIRST_PERSON_REACH))
                : bell.add(0, -0.3 * scale, 0);

        if (jellyfish.isArcActive()) {
            Tone arc = jellyfish.isMending() ? MENDING : tone;
            int[] chain = jellyfish.getArcChain();
            if (chain.length == 0) {
                strike(random, from, jellyfish.getArcPoint(), 1f, arc, bolts);
                return;
            }
            Vec3 link = from;
            for (int i = 0; i < chain.length; i++) {
                Entity target = mc.level.getEntity(chain[i]);
                if (target == null || !target.isAlive()) break;
                Vec3 to = aimOn(random, target);
                strike(random, link, to, 1f - JellyfishEntity.ARC_CHAIN_FALLOFF * i, arc, bolts);
                link = to;
            }
            return;
        }

        Entity target = mc.level.getEntity(jellyfish.getShockTargetId());
        if (target == null || !target.isAlive() || charge < 0.25f) return;
        strike(random, from, aimOn(random, target), charge, tone, bolts);

        if (jellyfish.getShockTimer() > JellyfishEntity.SHOCK_TICKS - 4) {
            Vec3 center = target.getBoundingBox().getCenter();
            double reach = Math.max(target.getBbWidth(), target.getBbHeight()) * 0.6;
            for (int i = 0; i < 3; i++) {
                Vec3 out = center.add(onShell(random, reach, -1, 1));
                bolts.add(new Bolt(jag(random, center, out, 4, reach * 0.25), CORE_WIDTH * 0.8f, GLOW_WIDTH * 0.7f, charge, tone));
            }
        }
    }

    private static void collectMaceShocks(Minecraft mc, Camera camera, float partial, float now, List<Bolt> bolts) {
        Iterator<MaceShock> it = MACE_SHOCKS.iterator();
        while (it.hasNext()) {
            MaceShock shock = it.next();
            float age = now - shock.start();
            Entity target = mc.level.getEntity(shock.targetId());
            if (age > MACE_TICKS || age < -2f || target == null) {
                it.remove();
                continue;
            }
            long step = (long) (now * 50f / RESEED_MS);
            RandomSource random = RandomSource.create(step * 341873128712L + shock.targetId() * 132897987541L);
            Vec3 drift = target.getPosition(partial).subtract(target.position());
            float fade = Mth.clamp((MACE_TICKS - age) / (MACE_TICKS - MACE_ARC_TICKS), 0f, 1f);

            if (age <= MACE_ARC_TICKS && mc.level.getEntity(shock.attackerId()) instanceof LivingEntity attacker) {
                strike(random, maceHead(mc, camera, attacker, partial), aimOn(random, target).add(drift), 1f, PLAIN, bolts);
            }

            Vec3 center = target.getBoundingBox().getCenter().add(drift);
            int crawls = Mth.clamp(3 + Math.round(target.getBbWidth() * target.getBbHeight()), 3, 10);
            for (int i = 0; i < crawls; i++) bolts.add(bodyCrawl(random, target, center, fade));

            if (age > MACE_BURST_TICKS) continue;
            double reach = Math.max(target.getBbWidth(), target.getBbHeight()) * 0.6;
            for (int i = 0; i < 3; i++) {
                Vec3 out = center.add(onShell(random, reach, -1, 1));
                bolts.add(new Bolt(jag(random, center, out, 4, reach * 0.25), CORE_WIDTH * 0.8f, GLOW_WIDTH * 0.7f, 1f, PLAIN));
            }
        }
    }

    private static Bolt bodyCrawl(RandomSource random, Entity target, Vec3 center, float alpha) {
        double width = target.getBbWidth() * 0.55;
        double height = target.getBbHeight() * 0.55;
        double angle = random.nextDouble() * Math.PI * 2;
        double turn = (random.nextBoolean() ? 1 : -1) * (0.4 + random.nextDouble() * 0.5);
        double low = -0.8 + random.nextDouble() * 1.6;
        double high = Mth.clamp(low + (random.nextDouble() - 0.5) * 1.2, -0.9, 0.9);
        Vec3 start = center.add(Math.cos(angle) * width, low * height, Math.sin(angle) * width);
        Vec3 end = center.add(Math.cos(angle + turn) * width, high * height, Math.sin(angle + turn) * width);
        return new Bolt(jag(random, start, end, 5, Math.min(0.3, start.distanceTo(end) * 0.16)), CORE_WIDTH, GLOW_WIDTH, alpha, PLAIN);
    }

    private static Vec3 maceHead(Minecraft mc, Camera camera, LivingEntity attacker, float partial) {
        double side = attacker.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (attacker == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return camera.getPosition()
                    .add(new Vec3(camera.getLookVector()).scale(FIRST_PERSON_REACH))
                    .add(new Vec3(camera.getLeftVector()).scale(-0.35 * side))
                    .add(new Vec3(camera.getUpVector()).scale(-0.1));
        }
        double yaw = Math.toRadians(Mth.rotLerp(partial, attacker.yBodyRotO, attacker.yBodyRot));
        Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        return attacker.getPosition(partial).add(0, attacker.getBbHeight() * 0.7, 0).add(forward.scale(1.1)).add(right.scale(0.35 * side));
    }

    private static Vec3 aimOn(RandomSource random, Entity target) {
        return target.getBoundingBox().getCenter().add(
                (random.nextDouble() - 0.5) * target.getBbWidth() * 0.6,
                (random.nextDouble() - 0.5) * target.getBbHeight() * 0.5,
                (random.nextDouble() - 0.5) * target.getBbWidth() * 0.6);
    }

    private static void strike(RandomSource random, Vec3 from, Vec3 to, float alpha, Tone tone, List<Bolt> bolts) {
        double distance = from.distanceTo(to);
        if (distance > STRIKE_RANGE || distance < 0.05) return;
        int segments = Mth.clamp((int) (distance * 3), 3, 12);
        List<Vec3> main = jag(random, from, to, segments, Math.min(0.35, distance * 0.14));
        bolts.add(new Bolt(main, CORE_WIDTH, GLOW_WIDTH, alpha, tone));
        if (random.nextInt(2) == 0 && main.size() > 2) {
            Vec3 root = main.get(1 + random.nextInt(main.size() - 2));
            Vec3 direction = to.subtract(from).normalize();
            Vec3 tip = root.add(direction.scale(0.2 + random.nextDouble() * 0.4))
                    .add((random.nextDouble() - 0.5) * 0.6, (random.nextDouble() - 0.5) * 0.6, (random.nextDouble() - 0.5) * 0.6);
            bolts.add(new Bolt(jag(random, root, tip, 3, 0.08), CORE_WIDTH * 0.7f, GLOW_WIDTH * 0.6f, alpha * 0.8f, tone));
        }
    }

    private static Vec3 onShell(RandomSource random, double radius, double minY, double maxY) {
        double theta = random.nextDouble() * Math.PI * 2;
        double y = Mth.clamp(minY + random.nextDouble() * (maxY - minY), -1, 1);
        double ring = Math.sqrt(Math.max(0, 1 - y * y));
        return new Vec3(Math.cos(theta) * ring * radius, y * radius, Math.sin(theta) * ring * radius);
    }

    private static List<Vec3> jag(RandomSource random, Vec3 from, Vec3 to, int segments, double jitter) {
        Vec3 span = to.subtract(from);
        Vec3 side = span.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0e-6) side = new Vec3(1, 0, 0);
        side = side.normalize();
        Vec3 up = side.cross(span).normalize();
        List<Vec3> points = new ArrayList<>(segments + 1);
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            boolean end = i == 0 || i == segments;
            double kick = end ? 0 : jitter;
            Vec3 point = from.add(span.scale(t))
                    .add(side.scale((random.nextDouble() - 0.5) * 2 * kick))
                    .add(up.scale((random.nextDouble() - 0.5) * 2 * kick));
            points.add(end ? point : snap(point));
        }
        return points;
    }

    private static Vec3 snap(Vec3 point) {
        return new Vec3(Math.round(point.x / PIXEL) * PIXEL, Math.round(point.y / PIXEL) * PIXEL, Math.round(point.z / PIXEL) * PIXEL);
    }

    private static void tube(BufferBuilder buffer, Matrix4f matrix, List<Vec3> points, float width, float[] color, float alpha) {
        float a = Mth.clamp(alpha, 0f, 1f);
        if (a <= 0.01f || points.size() < 2) return;
        double half = width * 0.5;
        for (int i = 0; i < points.size() - 1; i++) {
            Vec3 p0 = points.get(i);
            Vec3 p1 = points.get(i + 1);
            Vec3 axis = p1.subtract(p0);
            if (axis.lengthSqr() < 1.0e-8) continue;
            Vec3 side = axis.cross(Math.abs(axis.normalize().y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize().scale(half);
            Vec3 up = side.cross(axis).normalize().scale(half);
            Vec3[] corners = {side.add(up), side.subtract(up), side.scale(-1).subtract(up), side.scale(-1).add(up)};
            for (int c = 0; c < 4; c++) {
                Vec3 c0 = corners[c];
                Vec3 c1 = corners[(c + 1) % 4];
                vertex(buffer, matrix, p0.add(c0), color, a);
                vertex(buffer, matrix, p0.add(c1), color, a);
                vertex(buffer, matrix, p1.add(c1), color, a);
                vertex(buffer, matrix, p1.add(c0), color, a);
            }
        }
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, Vec3 point, float[] color, float alpha) {
        buffer.addVertex(matrix, (float) point.x, (float) point.y, (float) point.z).setColor(color[0], color[1], color[2], alpha);
    }
}
