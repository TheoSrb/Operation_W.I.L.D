package net.tiew.operationWild.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.Submarine;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SubmarineSonar {

    private static final ResourceLocation FACE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/misc/sonar_face.png");
    private static final double RANGE = 48.0;
    private static final double SPREAD_PER_TICK = 2.0;
    private static final int RAYS = 3600;
    private static final int RAYS_PER_TICK = 450;
    private static final int LIFE_TICKS = 120;
    private static final int FADE_TICKS = 30;
    private static final float FLASH_TICKS = 8.0f;
    private static final double GOLDEN_ANGLE = Math.PI * (3.0 - Math.sqrt(5.0));
    private static final double FACE_LIFT = 0.02;
    private static final float ALPHA = 0.55f;

    private record Face(BlockPos pos, Direction side) {
    }

    private static final Map<Face, Integer> FACES = new HashMap<>();
    private static final Map<Integer, Integer> CREATURES = new HashMap<>();
    private static Submarine source;
    private static Vec3 origin = Vec3.ZERO;
    private static int age = -1;

    private SubmarineSonar() {
    }

    public static void ping(Submarine submarine) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getVehicle() != submarine) return;
        clear();
        source = submarine;
        origin = submarine.getBoundingBox().getCenter();
        age = 0;
    }

    public static boolean isRevealed(Entity entity) {
        Integer seen = CREATURES.get(entity.getId());
        return seen != null && age >= seen;
    }

    private static void clear() {
        FACES.clear();
        CREATURES.clear();
        source = null;
        age = -1;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (age < 0 || mc.isPaused()) return;
        if (mc.level == null || mc.player == null || mc.player.getVehicle() != source || age > LIFE_TICKS) {
            clear();
            return;
        }
        castRays(mc.level);
        findCreatures(mc);
        age++;
    }

    private static void castRays(ClientLevel level) {
        for (int ray = age * RAYS_PER_TICK; ray < Math.min(RAYS, (age + 1) * RAYS_PER_TICK); ray++) {
            double y = 1.0 - 2.0 * (ray * 7 % RAYS + 0.5) / RAYS;
            double flat = Math.sqrt(1.0 - y * y);
            double angle = GOLDEN_ANGLE * (ray * 7 % RAYS);
            Vec3 end = origin.add(Math.cos(angle) * flat * RANGE, y * RANGE, Math.sin(angle) * flat * RANGE);
            BlockHitResult hit = level.clip(new ClipContext(origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source));
            if (hit.getType() != HitResult.Type.BLOCK || hit.isInside()) continue;
            FACES.putIfAbsent(new Face(hit.getBlockPos().immutable(), hit.getDirection()), arrival(hit.getLocation()));
        }
    }

    private static int arrival(Vec3 point) {
        return Mth.ceil(point.distanceTo(origin) / SPREAD_PER_TICK);
    }

    private static void findCreatures(Minecraft mc) {
        double reach = age * SPREAD_PER_TICK;
        if (reach > RANGE + SPREAD_PER_TICK) return;
        for (LivingEntity creature : mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(origin, origin).inflate(reach), SubmarineSonar::isEcho)) {
            Vec3 center = creature.getBoundingBox().getCenter();
            if (center.distanceTo(origin) <= Math.min(reach, RANGE)) CREATURES.putIfAbsent(creature.getId(), arrival(center));
        }
    }

    private static boolean isEcho(LivingEntity entity) {
        return entity.isAlive() && entity != source && entity.getVehicle() != source && !(entity instanceof ArmorStand);
    }

    private static float fade(float time) {
        return Mth.clamp((LIFE_TICKS - time) / FADE_TICKS, 0.0f, 1.0f);
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (!isRevealed(event.getEntity())) return;
        float fade = Math.max(0.25f, fade(age));
        Minecraft.getInstance().renderBuffers().outlineBufferSource()
                .setColor((int) (90 * fade), (int) (240 * fade), (int) (255 * fade), (int) (255 * fade));
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || age < 0 || FACES.isEmpty()) return;
        float time = age + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();

        RenderSystem.getModelViewStack().pushMatrix().mul(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        try {
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, FACE);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            MeshData mesh = buildFaces(camera, time);
            if (mesh != null) BufferUploader.drawWithShader(mesh);
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }

    private static MeshData buildFaces(Vec3 camera, float time) {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        Matrix4f matrix = new Matrix4f();
        float fade = fade(time) * ALPHA;
        for (Map.Entry<Face, Integer> entry : FACES.entrySet()) {
            float shown = time - entry.getValue();
            if (shown < 0.0f) continue;
            float flash = Math.max(0.0f, 1.0f - shown / FLASH_TICKS);
            addFace(buffer, matrix, camera, entry.getKey(), Mth.lerp(flash, 0.25f, 0.9f), Mth.lerp(flash, 0.85f, 1.0f), fade * (1.0f + flash * 0.7f));
        }
        return buffer.build();
    }

    private static void addFace(BufferBuilder buffer, Matrix4f matrix, Vec3 camera, Face face, float red, float green, float alpha) {
        Vec3 normal = Vec3.atLowerCornerOf(face.side().getNormal());
        Vec3 center = Vec3.atCenterOf(face.pos()).add(normal.scale(0.5 + FACE_LIFT)).subtract(camera);
        Vec3 u = face.side().getAxis() == Direction.Axis.Y ? new Vec3(0.5, 0, 0) : new Vec3(normal.z * 0.5, 0, -normal.x * 0.5);
        Vec3 v = face.side().getAxis() == Direction.Axis.Y ? new Vec3(0, 0, 0.5) : new Vec3(0, 0.5, 0);
        corner(buffer, matrix, center.subtract(u).subtract(v), 0, 0, red, green, alpha);
        corner(buffer, matrix, center.add(u).subtract(v), 1, 0, red, green, alpha);
        corner(buffer, matrix, center.add(u).add(v), 1, 1, red, green, alpha);
        corner(buffer, matrix, center.subtract(u).add(v), 0, 1, red, green, alpha);
    }

    private static void corner(BufferBuilder buffer, Matrix4f matrix, Vec3 at, float u, float v, float red, float green, float alpha) {
        buffer.addVertex(matrix, (float) at.x, (float) at.y, (float) at.z).setUv(u, v).setColor(red, green, 1.0f, Math.min(1.0f, alpha));
    }
}
