package net.tiew.operationWild.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWRemotePilots;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.passives.OWAllies;
import net.tiew.operationWild.entity.passives.OWSpeciesPassives;
import net.tiew.operationWild.gui.OWEntityHud;
import net.tiew.operationWild.gui.OWWaypointHeads;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWSpeciesPassivesClient {

    private static final Matrix4f PROJECTION = new Matrix4f();

    private static final int SONAR_SPREAD_TICKS = 26;
    private static final int SONAR_REVEAL_TICKS = 72;
    private static final int SONAR_FADE_TICKS = 18;
    private static final int SONAR_RING_SEGMENTS = 72;

    private static final long DAMAGE_LIFE_MS = 1050L;
    private static final long DAMAGE_MERGE_MS = 320L;
    private static final long DAMAGE_POP_MS = 170L;
    private static final float DAMAGE_RISE_PX = 16f;

    private static final int GIRAFFE_MAX_BADGES = 24;
    private static final int[] HEALTH_STOPS = {0xD93030, 0xF28C28, 0xF2D43C, 0x7CD957, 0x1E8C3A};

    private static final int SCENT_REFRESH_TICKS = 5;
    private static final int SCENT_PARTICLE_TICKS = 6;

    private static final float ABYSSAL_FOG_BONUS = 0.4f;
    private static final float ABYSSAL_LIGHT = 0.16f;

    private record SonarPulse(Vec3 origin, long startTick) {}

    private static final List<SonarPulse> sonarPulses = new ArrayList<>();
    private static final Map<Integer, Long> sonarRevealed = new HashMap<>();
    private static final Set<Integer> orcaChasers = new HashSet<>();
    private static long sonarClock;
    private static long gameTick;
    private static boolean sonarActive;

    private static final class DamageNumber {
        final int entityId;
        float amount;
        final long bornMs;
        long lastHitMs;
        Vec3 lastPos;
        float stackOffset;
        boolean lethal;

        DamageNumber(int entityId, float amount, long now, Vec3 pos) {
            this.entityId = entityId;
            this.amount = amount;
            this.bornMs = now;
            this.lastHitMs = now;
            this.lastPos = pos;
        }
    }

    private static final Map<Integer, Float> trackedHealth = new HashMap<>();
    private static final List<DamageNumber> damageNumbers = new ArrayList<>();

    private static final List<Integer> giraffeAllies = new ArrayList<>();
    private static final Map<Integer, Float> giraffeShownRatio = new HashMap<>();
    private static final Map<Integer, Float> giraffeBadgeShift = new HashMap<>();
    private static long giraffeBadgeNanos;

    private static final Map<Integer, Long> scentItems = new HashMap<>();
    private static final Map<Item, Integer> scentColors = new HashMap<>();

    private static float abyssalVision;
    private static long abyssalLastNanos;

    private OWSpeciesPassivesClient() {}

    public static void receiveOrcaChasers(List<Integer> ids) {
        orcaChasers.clear();
        orcaChasers.addAll(ids);
    }

    public static boolean isSonarRevealed(Entity entity) {
        return sonarActive && sonarRevealed.containsKey(entity.getId());
    }

    public static float abyssalLight() {
        return abyssalVision * ABYSSAL_LIGHT;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        sonarPulses.clear();
        sonarRevealed.clear();
        orcaChasers.clear();
        sonarActive = false;
        trackedHealth.clear();
        damageNumbers.clear();
        giraffeAllies.clear();
        giraffeShownRatio.clear();
        giraffeBadgeShift.clear();
        scentItems.clear();
        abyssalVision = 0f;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null || mc.isPaused()) return;
        gameTick++;

        tickSonar(mc, player);
        tickDamageTracking(mc, player);
        tickGiraffeAllies(mc, player);
        tickScent(mc, player);
    }

    private static <T extends OWEntity> T tamedMount(Player player, Class<T> species) {
        Entity root = player.getRootVehicle();
        if (species.isInstance(root) && ((OWEntity) root).isTame()) return species.cast(root);
        return null;
    }

    private static void tickSonar(Minecraft mc, Player player) {
        OrcaEntity orca = tamedMount(player, OrcaEntity.class);
        sonarActive = orca != null;
        if (orca == null) {
            sonarRevealed.clear();
            orcaChasers.clear();
            sonarClock = 0;
            sonarPulses.removeIf(p -> gameTick - p.startTick() > SONAR_SPREAD_TICKS);
            return;
        }

        if (sonarClock++ % OWSpeciesPassives.ORCA_SONAR_PERIOD_TICKS == 0) {
            Vec3 origin = orca.position().add(0, orca.getBbHeight() * 0.5, 0);
            sonarPulses.add(new SonarPulse(origin, gameTick));
            mc.level.playLocalSound(origin.x, origin.y, origin.z, SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.NEUTRAL,
                    0.22f, 1.55f + mc.level.random.nextFloat() * 0.1f, false);
        }

        double radius = OWSpeciesPassives.ORCA_SONAR_RADIUS;
        for (SonarPulse pulse : sonarPulses) {
            long age = gameTick - pulse.startTick();
            if (age > SONAR_SPREAD_TICKS) continue;
            double inner = radius * sonarEase((age - 1) / (float) SONAR_SPREAD_TICKS);
            double outer = radius * sonarEase(age / (float) SONAR_SPREAD_TICKS);
            AABB box = new AABB(pulse.origin(), pulse.origin()).inflate(outer);
            for (LivingEntity target : mc.level.getEntitiesOfClass(LivingEntity.class, box, e -> isSonarCandidate(e, player, orca))) {
                double distance = target.getBoundingBox().getCenter().distanceTo(pulse.origin());
                if (distance <= outer && distance > inner - 1.0) sonarRevealed.put(target.getId(), gameTick + SONAR_REVEAL_TICKS);
            }
        }
        sonarPulses.removeIf(p -> gameTick - p.startTick() > SONAR_SPREAD_TICKS);
        sonarRevealed.entrySet().removeIf(e -> e.getValue() < gameTick || !(mc.level.getEntity(e.getKey()) instanceof LivingEntity le) || !le.isAlive());
    }

    private static double sonarEase(float t) {
        t = Mth.clamp(t, 0f, 1f);
        return 1.0 - Math.pow(1.0 - t, 2.2);
    }

    private static boolean isSonarCandidate(LivingEntity entity, Player player, OrcaEntity orca) {
        if (entity == player || entity == orca || !entity.isAlive() || entity instanceof ArmorStand) return false;
        if (entity instanceof Player) return false;
        if (OWAllies.areAllies(player, entity)) return false;
        if (orcaChasers.contains(entity.getId())) return true;
        if (entity instanceof Enemy) return true;
        return entity instanceof OWEntity wild && !wild.isTame();
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (!sonarActive) return;
        Long until = sonarRevealed.get(event.getEntity().getId());
        if (until == null) return;
        float fade = Mth.clamp((until - gameTick) / (float) SONAR_FADE_TICKS, 0.25f, 1f);
        boolean chasing = orcaChasers.contains(event.getEntity().getId());
        int r = chasing ? 255 : 90;
        int g = chasing ? 62 : 235;
        int b = chasing ? 52 : 120;
        Minecraft.getInstance().renderBuffers().outlineBufferSource()
                .setColor((int) (r * fade), (int) (g * fade), (int) (b * fade), (int) (255 * fade));
    }

    private static void tickDamageTracking(Minecraft mc, Player player) {
        KomodoDragonEntity komodo = tamedMount(player, KomodoDragonEntity.class);
        if (komodo == null) {
            trackedHealth.clear();
            return;
        }
        double radius = OWSpeciesPassives.KOMODO_RADIUS;
        AABB box = player.getBoundingBox().inflate(radius);
        Set<Integer> seen = new HashSet<>();
        long now = System.currentTimeMillis();
        for (LivingEntity entity : mc.level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e != komodo && !(e instanceof ArmorStand))) {
            if (entity.distanceToSqr(player) > radius * radius) continue;
            int id = entity.getId();
            seen.add(id);
            float health = entity.getHealth();
            Float previous = trackedHealth.put(id, health);
            if (previous == null) continue;
            float lost = previous - health;
            if (lost > 0.05f) addDamage(entity, lost, now, health <= 0f || !entity.isAlive());
        }
        trackedHealth.keySet().retainAll(seen);
    }

    private static void addDamage(LivingEntity entity, float amount, long now, boolean lethal) {
        Vec3 pos = damageAnchor(entity, 1f);
        for (DamageNumber number : damageNumbers) {
            if (number.entityId == entity.getId() && now - number.lastHitMs < DAMAGE_MERGE_MS && now - number.bornMs < DAMAGE_LIFE_MS * 0.6) {
                number.amount += amount;
                number.lastHitMs = now;
                number.lethal |= lethal;
                return;
            }
        }
        DamageNumber number = new DamageNumber(entity.getId(), amount, now, pos);
        number.lethal = lethal;
        damageNumbers.add(number);
        if (damageNumbers.size() > 48) damageNumbers.remove(0);
    }

    private static Vec3 damageAnchor(LivingEntity entity, float partialTick) {
        return entity.getPosition(partialTick).add(0, entity.getBbHeight() + 0.35, 0);
    }

    private static void tickGiraffeAllies(Minecraft mc, Player player) {
        GiraffeEntity giraffe = tamedMount(player, GiraffeEntity.class);
        giraffeAllies.clear();
        if (giraffe == null) {
            giraffeShownRatio.clear();
            giraffeBadgeShift.clear();
            return;
        }
        double radius = OWSpeciesPassives.GIRAFFE_RADIUS;
        AABB box = player.getBoundingBox().inflate(radius);
        List<LivingEntity> allies = mc.level.getEntitiesOfClass(LivingEntity.class, box, e -> isGiraffeAlly(e, player, giraffe));
        allies.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
        for (LivingEntity ally : allies) {
            if (giraffeAllies.size() >= GIRAFFE_MAX_BADGES) break;
            if (ally.distanceToSqr(player) > radius * radius) continue;
            giraffeAllies.add(ally.getId());
        }
        giraffeShownRatio.keySet().retainAll(giraffeAllies);
        giraffeBadgeShift.keySet().retainAll(giraffeAllies);
    }

    private static boolean isGiraffeAlly(LivingEntity entity, Player player, GiraffeEntity giraffe) {
        if (entity == player || entity == giraffe || !entity.isAlive() || entity instanceof ArmorStand) return false;
        if (entity.getVehicle() == player) return false;
        if (entity instanceof OWEntity ow && !ow.isTame()) return false;
        return OWAllies.areAllies(player, entity);
    }

    private static boolean isScentActive(Player player) {
        if (OWRemotePilots.pilotedBy(player) != null) return true;
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof VultureEntity vulture && vulture.isTame()) return true;
        }
        return false;
    }

    private static void tickScent(Minecraft mc, Player player) {
        if (!isScentActive(player)) {
            scentItems.clear();
            return;
        }
        spawnScentWisps(mc);
        if (gameTick % SCENT_REFRESH_TICKS != 0) return;
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        double radius = OWSpeciesPassives.VULTURE_SCENT_RADIUS;
        AABB box = new AABB(eye, eye).inflate(radius);
        Set<Integer> seen = new HashSet<>();
        for (ItemEntity item : mc.level.getEntitiesOfClass(ItemEntity.class, box, i -> isCarrion(i.getItem()))) {
            if (item.position().distanceToSqr(eye) > radius * radius) continue;
            seen.add(item.getId());
            scentItems.putIfAbsent(item.getId(), gameTick);
        }
        scentItems.keySet().retainAll(seen);
    }

    private static void spawnScentWisps(Minecraft mc) {
        for (Map.Entry<Integer, Long> entry : scentItems.entrySet()) {
            if ((gameTick + entry.getKey()) % SCENT_PARTICLE_TICKS != 0) continue;
            if (!(mc.level.getEntity(entry.getKey()) instanceof ItemEntity item) || !item.isAlive()) continue;
            int color = 0xFF000000 | scentColor(item.getItem());
            double ox = (mc.level.random.nextDouble() - 0.5) * 0.3;
            double oz = (mc.level.random.nextDouble() - 0.5) * 0.3;
            mc.level.addParticle(net.minecraft.core.particles.ColorParticleOption.create(
                            net.minecraft.core.particles.ParticleTypes.ENTITY_EFFECT, color),
                    item.getX() + ox, item.getY() + 0.35, item.getZ() + oz, 0.0, 0.0, 0.0);
        }
    }

    private static final net.minecraft.resources.ResourceLocation SCENT_GLOW =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "dynamic/scent_glow");
    private static final int SCENT_GLOW_SIZE = 64;
    private static final int SCENT_GLOW_FADE_TICKS = 10;
    private static boolean scentGlowReady;

    private static void ensureScentGlow(Minecraft mc) {
        if (scentGlowReady) return;
        NativeImage image = new NativeImage(SCENT_GLOW_SIZE, SCENT_GLOW_SIZE, false);
        float half = SCENT_GLOW_SIZE / 2f;
        for (int y = 0; y < SCENT_GLOW_SIZE; y++) {
            for (int x = 0; x < SCENT_GLOW_SIZE; x++) {
                float dx = (x + 0.5f - half) / half, dy = (y + 0.5f - half) / half;
                float r2 = dx * dx + dy * dy;
                float a = r2 >= 1f ? 0f : (float) Math.exp(-r2 * 5.0) * (1f - r2);
                int alpha = Mth.clamp(Math.round(a * 255f), 0, 255);
                image.setPixelRGBA(x, y, (alpha << 24) | 0xFFFFFF);
            }
        }
        mc.getTextureManager().register(SCENT_GLOW, new net.minecraft.client.renderer.texture.DynamicTexture(image));
        scentGlowReady = true;
    }

    private static void renderScentPoints(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (scentItems.isEmpty() || mc.level == null) return;
        ensureScentGlow(mc);
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        Quaternionf rotation = camera.rotation();
        Vector3f right = rotation.transform(new Vector3f(1f, 0f, 0f));
        Vector3f up = rotation.transform(new Vector3f(0f, 1f, 0f));

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f matrix = pose.last().pose();

        List<float[]> points = new ArrayList<>();
        double time = (gameTick + partial) / 20.0;
        for (Map.Entry<Integer, Long> entry : scentItems.entrySet()) {
            if (!(mc.level.getEntity(entry.getKey()) instanceof ItemEntity item) || !item.isAlive()) continue;
            float fade = Mth.clamp((gameTick - entry.getValue() + partial) / SCENT_GLOW_FADE_TICKS, 0f, 1f);
            double phase = time * 3.0 + item.getId() * 0.9;
            float bob = Mth.sin((item.getAge() + partial) / 10f + item.bobOffs) * 0.1f + 0.1f;
            Vec3 at = item.getPosition(partial).add(0, bob + 0.125f, 0);
            float distance = (float) at.distanceTo(cam);
            float pulse = 0.9f + 0.1f * (float) Math.sin(phase);
            float size = Math.max(0.55f, distance * 0.03f) * pulse;
            int color = scentColor(item.getItem());
            points.add(new float[]{(float) at.x, (float) at.y, (float) at.z, size, fade,
                    ((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f, (color & 0xFF) / 255f});
        }
        if (points.isEmpty()) {
            pose.popPose();
            return;
        }

        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, SCENT_GLOW);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();

        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        BufferBuilder halo = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (float[] p : points) {
            addGlowQuad(halo, matrix, p, right, up, p[3], p[5], p[6], p[7], 0.9f * p[4]);
            addGlowQuad(halo, matrix, p, right, up, p[3] * 0.45f,
                    Mth.lerp(0.5f, p[5], 1f), Mth.lerp(0.5f, p[6], 1f), Mth.lerp(0.5f, p[7], 1f), p[4]);
        }
        MeshData haloMesh = halo.build();
        if (haloMesh != null) BufferUploader.drawWithShader(haloMesh);

        BufferBuilder core = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (float[] p : points) {
            addGlowQuad(core, matrix, p, right, up, p[3] * 0.22f,
                    Mth.lerp(0.8f, p[5], 1f), Mth.lerp(0.8f, p[6], 1f), Mth.lerp(0.8f, p[7], 1f), 0.75f * p[4]);
        }
        MeshData coreMesh = core.build();
        if (coreMesh != null) BufferUploader.drawWithShader(coreMesh);

        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        pose.popPose();
    }

    private static void addGlowQuad(BufferBuilder buffer, Matrix4f matrix, float[] p, Vector3f right, Vector3f up,
                                    float size, float r, float g, float b, float alpha) {
        float rx = right.x() * size, ry = right.y() * size, rz = right.z() * size;
        float ux = up.x() * size, uy = up.y() * size, uz = up.z() * size;
        buffer.addVertex(matrix, p[0] - rx - ux, p[1] - ry - uy, p[2] - rz - uz).setUv(0f, 1f).setColor(r, g, b, alpha);
        buffer.addVertex(matrix, p[0] + rx - ux, p[1] + ry - uy, p[2] + rz - uz).setUv(1f, 1f).setColor(r, g, b, alpha);
        buffer.addVertex(matrix, p[0] + rx + ux, p[1] + ry + uy, p[2] + rz + uz).setUv(1f, 0f).setColor(r, g, b, alpha);
        buffer.addVertex(matrix, p[0] - rx + ux, p[1] - ry + uy, p[2] - rz + uz).setUv(0f, 0f).setColor(r, g, b, alpha);
    }

    public static boolean isCarrion(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ItemTags.MEAT) || stack.is(Items.ROTTEN_FLESH));
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            PROJECTION.set(event.getProjectionMatrix());
            return;
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            renderSonarRings(event);
            return;
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            renderScentPoints(event);
        }
    }

    private static void renderSonarRings(RenderLevelStageEvent event) {
        if (sonarPulses.isEmpty()) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f matrix = pose.last().pose();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        boolean any = false;
        double radius = OWSpeciesPassives.ORCA_SONAR_RADIUS;
        for (SonarPulse pulse : sonarPulses) {
            float t = (gameTick - pulse.startTick() + partial) / SONAR_SPREAD_TICKS;
            if (t < 0f || t > 1f) continue;
            float outer = (float) (radius * sonarEase(t));
            float alpha = 0.32f * (float) Math.pow(1f - t, 1.6);
            float width = 0.6f + 2.4f * t;
            addRing(buffer, matrix, pulse.origin(), outer, width, alpha, 0.55f, 0.92f, 1f);
            if (outer > 6f) addRing(buffer, matrix, pulse.origin(), outer * 0.82f, width * 0.6f, alpha * 0.45f, 0.55f, 0.92f, 1f);
            any = true;
        }
        if (any) {
            MeshData mesh = buffer.build();
            if (mesh != null) BufferUploader.drawWithShader(mesh);
        }

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        pose.popPose();
    }

    private static void addRing(BufferBuilder buffer, Matrix4f matrix, Vec3 origin, float outer, float width, float alpha,
                                float r, float g, float b) {
        float inner = Math.max(0f, outer - width);
        float y = (float) origin.y;
        for (int i = 0; i < SONAR_RING_SEGMENTS; i++) {
            double a0 = Math.PI * 2 * i / SONAR_RING_SEGMENTS;
            double a1 = Math.PI * 2 * (i + 1) / SONAR_RING_SEGMENTS;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float x = (float) origin.x, z = (float) origin.z;
            buffer.addVertex(matrix, x + c0 * inner, y, z + s0 * inner).setColor(r, g, b, 0f);
            buffer.addVertex(matrix, x + c1 * inner, y, z + s1 * inner).setColor(r, g, b, 0f);
            buffer.addVertex(matrix, x + c1 * outer, y, z + s1 * outer).setColor(r, g, b, alpha);
            buffer.addVertex(matrix, x + c0 * outer, y, z + s0 * outer).setColor(r, g, b, alpha);
        }
    }

    private static int scentColor(ItemStack stack) {
        return scentColors.computeIfAbsent(stack.getItem(), item -> averageSpriteColor(stack));
    }

    private static int averageSpriteColor(ItemStack stack) {
        try {
            Minecraft mc = Minecraft.getInstance();
            BakedModel model = mc.getItemRenderer().getModel(stack, mc.level, null, 0);
            TextureAtlasSprite sprite = model.getParticleIcon();
            SpriteContents contents = sprite.contents();
            NativeImage image = contents.getOriginalImage();
            double r = 0, g = 0, b = 0, weight = 0;
            for (int y = 0; y < contents.height(); y++) {
                for (int x = 0; x < contents.width(); x++) {
                    int abgr = image.getPixelRGBA(x, y);
                    int a = (abgr >>> 24) & 0xFF;
                    if (a < 128) continue;
                    int pr = abgr & 0xFF, pg = (abgr >>> 8) & 0xFF, pb = (abgr >>> 16) & 0xFF;
                    int max = Math.max(pr, Math.max(pg, pb)), min = Math.min(pr, Math.min(pg, pb));
                    double w = 0.25 + (max - min) / 255.0;
                    r += pr * w;
                    g += pg * w;
                    b += pb * w;
                    weight += w;
                }
            }
            if (weight <= 0) return 0xFFB04A;
            r /= weight;
            g /= weight;
            b /= weight;
            double peak = Math.max(r, Math.max(g, b));
            double lift = peak > 1 ? 235.0 / peak : 1.0;
            return ((int) Mth.clamp(r * lift, 0, 255) << 16) | ((int) Mth.clamp(g * lift, 0, 255) << 8) | (int) Mth.clamp(b * lift, 0, 255);
        } catch (RuntimeException e) {
            return 0xFFB04A;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        if (giraffeAllies.isEmpty() && damageNumbers.isEmpty()) return;

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Camera camera = mc.gameRenderer.getMainCamera();
        Matrix4f projView = new Matrix4f(PROJECTION).rotate(new Quaternionf(camera.rotation()).conjugate());
        GuiGraphics gui = event.getGuiGraphics();

        renderAllyBadges(mc, gui, camera, projView, partial);
        renderDamageNumbers(mc, gui, camera, projView, partial);
    }

    private static float[] project(Matrix4f projView, Camera camera, Vec3 world, int width, int height) {
        Vec3 rel = world.subtract(camera.getPosition());
        Vector4f clip = new Vector4f((float) rel.x, (float) rel.y, (float) rel.z, 1f);
        projView.transform(clip);
        if (clip.w <= 0.05f) return null;
        float x = (clip.x / clip.w * 0.5f + 0.5f) * width;
        float y = (1f - (clip.y / clip.w * 0.5f + 0.5f)) * height;
        if (x < -40 || y < -40 || x > width + 40 || y > height + 40) return null;
        return new float[]{x, y};
    }

    private static final int BADGE_SIZE = 16;
    private static final byte[][] BADGE_MASK = buildBadgeMask();
    private static final float[][] BADGE_ANGLE = buildBadgeAngles();

    private static byte[][] buildBadgeMask() {
        byte[][] mask = new byte[BADGE_SIZE][BADGE_SIZE];
        float half = BADGE_SIZE / 2f;
        for (int y = 0; y < BADGE_SIZE; y++) {
            for (int x = 0; x < BADGE_SIZE; x++) {
                float dx = x + 0.5f - half, dy = y + 0.5f - half;
                float r = Mth.sqrt(dx * dx + dy * dy);
                if (r > half) mask[y][x] = 0;
                else if (r > half - 1f) mask[y][x] = 1;
                else if (r > half - 3f) mask[y][x] = 2;
                else mask[y][x] = 3;
            }
        }
        return mask;
    }

    private static float[][] buildBadgeAngles() {
        float[][] angles = new float[BADGE_SIZE][BADGE_SIZE];
        float half = BADGE_SIZE / 2f;
        for (int y = 0; y < BADGE_SIZE; y++) {
            for (int x = 0; x < BADGE_SIZE; x++) {
                double turn = Math.atan2(x + 0.5f - half, -(y + 0.5f - half)) / (Math.PI * 2);
                angles[y][x] = (float) (turn < 0 ? turn + 1 : turn);
            }
        }
        return angles;
    }

    private static final float BADGE_GAP = BADGE_SIZE + 1f;
    private static final float BADGE_SHIFT_RATE = 14f;
    private static final int BADGE_SPREAD_PASSES = 10;

    private record BadgeSlot(LivingEntity ally, float rawX, float rawY, float alpha, float[] target) {}

    private static void renderAllyBadges(Minecraft mc, GuiGraphics gui, Camera camera, Matrix4f projView, float partial) {
        if (giraffeAllies.isEmpty()) return;
        int width = gui.guiWidth();
        int height = gui.guiHeight();
        Vec3 cam = camera.getPosition();
        gui.flush();

        long now = System.nanoTime();
        float dt = giraffeBadgeNanos == 0L ? 0f : Mth.clamp((now - giraffeBadgeNanos) / 1.0E9f, 0f, 0.1f);
        giraffeBadgeNanos = now;
        float follow = 1f - (float) Math.exp(-BADGE_SHIFT_RATE * dt);

        List<BadgeSlot> slots = new ArrayList<>();
        for (int id : giraffeAllies) {
            if (!(mc.level.getEntity(id) instanceof LivingEntity ally) || !ally.isAlive()) continue;
            Vec3 anchor = ally.getPosition(partial).add(0, ally.getBbHeight() + 0.2, 0);
            float[] screen = project(projView, camera, anchor, width, height);
            if (screen == null) continue;
            float alpha = Mth.clamp((float) (OWSpeciesPassives.GIRAFFE_RADIUS - anchor.distanceTo(cam)) / 8f, 0f, 1f);
            if (alpha <= 0.02f) continue;
            float rawX = screen[0] - BADGE_SIZE / 2f;
            float rawY = screen[1] - BADGE_SIZE;
            slots.add(new BadgeSlot(ally, rawX, rawY, alpha, new float[]{rawX}));
        }
        if (slots.isEmpty()) return;

        slots.sort((a, b) -> a.rawX() != b.rawX() ? Float.compare(a.rawX(), b.rawX()) : Integer.compare(a.ally().getId(), b.ally().getId()));
        for (int pass = 0; pass < BADGE_SPREAD_PASSES; pass++) {
            for (int i = 0; i < slots.size(); i++) {
                BadgeSlot left = slots.get(i);
                for (int j = i + 1; j < slots.size(); j++) {
                    BadgeSlot right = slots.get(j);
                    float vertical = Mth.clamp((BADGE_GAP - Math.abs(right.rawY() - left.rawY())) / 4f, 0f, 1f);
                    if (vertical <= 0f) continue;
                    float overlap = BADGE_GAP - (right.target()[0] - left.target()[0]);
                    if (overlap <= 0f) continue;
                    float push = overlap * vertical * 0.5f;
                    left.target()[0] -= push;
                    right.target()[0] += push;
                }
            }
        }

        slots.sort((a, b) -> Double.compare(b.ally().position().distanceToSqr(cam), a.ally().position().distanceToSqr(cam)));
        for (BadgeSlot slot : slots) {
            LivingEntity ally = slot.ally();
            float wanted = slot.target()[0] - slot.rawX();
            Float previous = giraffeBadgeShift.get(ally.getId());
            float shift = previous == null ? wanted : previous + (wanted - previous) * follow;
            giraffeBadgeShift.put(ally.getId(), shift);

            float ratio = ally.getMaxHealth() > 0 ? Mth.clamp(ally.getHealth() / ally.getMaxHealth(), 0f, 1f) : 0f;
            float shown = giraffeShownRatio.getOrDefault(ally.getId(), ratio);
            shown += (ratio - shown) * Math.min(1f, 10f * dt);
            giraffeShownRatio.put(ally.getId(), shown);

            drawBadge(gui, ally, slot.rawX() + shift, slot.rawY(), shown, ratio, slot.alpha());
        }
    }

    private static int argb(int rgb, float alpha) {
        return (Mth.clamp(Math.round(alpha * 255f), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static int shade(int rgb, float factor) {
        int r = Math.round(((rgb >> 16) & 0xFF) * factor);
        int g = Math.round(((rgb >> 8) & 0xFF) * factor);
        int b = Math.round((rgb & 0xFF) * factor);
        return (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    private static void drawBadge(GuiGraphics gui, LivingEntity ally, float x, float y, float shown, float ratio, float alpha) {
        int color = healthColor(shown);
        boolean blink = ratio < 0.25f && (gameTick / 6) % 2 == 0;
        int lit = blink ? shade(color, 1.35f) : color;
        int litDark = shade(lit, 0.7f);

        RenderSystem.disableDepthTest();
        gui.pose().pushPose();
        gui.pose().translate(x, y, 300);
        Matrix4f matrix = gui.pose().last().pose();
        com.mojang.blaze3d.vertex.BufferBuilder pixels = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(
                com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
        for (int py = 0; py < BADGE_SIZE; py++) {
            for (int px = 0; px < BADGE_SIZE; px++) {
                int cell = BADGE_MASK[py][px];
                if (cell == 0) continue;
                int argb;
                if (cell == 1) {
                    argb = argb(0x1B1B1B, 0.9f * alpha);
                } else if (cell == 2) {
                    boolean filled = BADGE_ANGLE[py][px] <= shown;
                    boolean inner = BADGE_MASK[py][Math.max(0, px - 1)] == 3 || BADGE_MASK[py][Math.min(BADGE_SIZE - 1, px + 1)] == 3
                            || BADGE_MASK[Math.max(0, py - 1)][px] == 3 || BADGE_MASK[Math.min(BADGE_SIZE - 1, py + 1)][px] == 3;
                    argb = filled ? argb(inner ? litDark : lit, alpha) : argb(inner ? 0x2A2A2A : 0x3D3D3D, 0.9f * alpha);
                } else {
                    argb = argb(0x101010, 0.55f * alpha);
                }
                pixels.addVertex(matrix, px, py, 0).setColor(argb);
                pixels.addVertex(matrix, px, py + 1, 0).setColor(argb);
                pixels.addVertex(matrix, px + 1, py + 1, 0).setColor(argb);
                pixels.addVertex(matrix, px + 1, py, 0).setColor(argb);
            }
        }
        com.mojang.blaze3d.vertex.MeshData mesh = pixels.build();
        if (mesh != null) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
        }
        gui.pose().popPose();

        float cx = x + BADGE_SIZE / 2f;
        float cy = y + BADGE_SIZE / 2f;
        int inner = BADGE_SIZE - 6;
        if (ally instanceof OWEntity owEntity) {
            OWEntityHud.EntityIconData icon = OWEntityHud.getEntityIconData(owEntity);
            if (icon != null) {
                float iconScale = inner / (float) Math.max(icon.width, icon.height);
                OWWaypointHeads.draw(gui, icon, cx, cy, iconScale, 1f, alpha);
            }
        } else if (ally instanceof AbstractClientPlayer other) {
            gui.pose().pushPose();
            gui.pose().translate(x, y, 310);
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
            PlayerFaceRenderer.draw(gui, other.getSkin(), 4, 4, 8);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            gui.pose().popPose();
        } else {
            String initial = ally.getName().getString();
            initial = initial.isEmpty() ? "?" : initial.substring(0, 1).toUpperCase();
            drawCentered(gui, Minecraft.getInstance().font, initial, cx + 0.5f, cy - 3.5f, 1f, 0xFFFFFF, alpha);
        }
        RenderSystem.enableDepthTest();
    }

    private static void drawCentered(GuiGraphics gui, Font font, String text, float x, float y, float scale, int rgb, float alpha) {
        int a = Mth.clamp(Math.round(alpha * 255f), 5, 255);
        gui.pose().pushPose();
        gui.pose().translate(x, y, 400);
        gui.pose().scale(scale, scale, 1f);
        gui.drawString(font, text, -font.width(text) / 2, 0, (a << 24) | (rgb & 0xFFFFFF), true);
        gui.pose().popPose();
    }

    public static int healthColor(float ratio) {
        float scaled = Mth.clamp(ratio, 0f, 1f) * (HEALTH_STOPS.length - 1);
        int index = Math.min(HEALTH_STOPS.length - 2, (int) scaled);
        float t = scaled - index;
        int from = HEALTH_STOPS[index];
        int to = HEALTH_STOPS[index + 1];
        int r = Math.round(Mth.lerp(t, (from >> 16) & 0xFF, (to >> 16) & 0xFF));
        int g = Math.round(Mth.lerp(t, (from >> 8) & 0xFF, (to >> 8) & 0xFF));
        int b = Math.round(Mth.lerp(t, from & 0xFF, to & 0xFF));
        return (r << 16) | (g << 8) | b;
    }

    private static void renderDamageNumbers(Minecraft mc, GuiGraphics gui, Camera camera, Matrix4f projView, float partial) {
        if (damageNumbers.isEmpty()) return;
        long now = System.currentTimeMillis();
        damageNumbers.removeIf(n -> now - n.bornMs > DAMAGE_LIFE_MS);
        if (damageNumbers.isEmpty()) return;

        int width = gui.guiWidth();
        int height = gui.guiHeight();
        Font font = mc.font;
        List<float[]> placed = new ArrayList<>();

        for (Iterator<DamageNumber> it = damageNumbers.iterator(); it.hasNext(); ) {
            DamageNumber number = it.next();
            Entity entity = mc.level.getEntity(number.entityId);
            if (entity instanceof LivingEntity living) number.lastPos = damageAnchor(living, partial);
            float[] screen = project(projView, camera, number.lastPos, width, height);
            if (screen == null) continue;

            float life = (now - number.bornMs) / (float) DAMAGE_LIFE_MS;
            float rise = DAMAGE_RISE_PX * (1f - (float) Math.pow(1f - life, 3));
            float fadeIn = Mth.clamp((now - number.bornMs) / 70f, 0f, 1f);
            float fadeOut = life > 0.62f ? 1f - (life - 0.62f) / 0.38f : 1f;
            float alpha = Mth.clamp(fadeIn * fadeOut, 0f, 1f);

            float pop = Mth.clamp((now - number.lastHitMs) / (float) DAMAGE_POP_MS, 0f, 1f);
            float popScale = 1f + 0.55f * (1f - easeOutBack(pop)) * (1f - pop);
            double distance = number.lastPos.distanceTo(camera.getPosition());
            float scale = Mth.clamp(1.2f - (float) distance / 60f, 0.68f, 1.1f) * popScale;

            String text = formatDamage(number.amount);
            float textWidth = font.width(text) * scale;
            float textHeight = 9f * scale;
            float x = screen[0];
            float target = screen[1] - rise;
            for (int pass = 0; pass < 6; pass++) {
                boolean moved = false;
                for (float[] other : placed) {
                    if (Math.abs(other[0] - x) < (other[2] + textWidth) / 2f + 1f && Math.abs(other[1] - target) < (other[3] + textHeight) / 2f) {
                        target = other[1] - (other[3] + textHeight) / 2f - 1f;
                        moved = true;
                    }
                }
                if (!moved) break;
            }
            float wantedOffset = target - (screen[1] - rise);
            number.stackOffset += (wantedOffset - number.stackOffset) * 0.35f;
            float y = screen[1] - rise + number.stackOffset;
            placed.add(new float[]{x, y, textWidth, textHeight});

            int color = number.lethal ? 0xFF3B3B : damageColor(number.amount);
            drawCentered(gui, font, text, x, y - textHeight / 2f, scale, color, alpha);
        }
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1f;
        return 1f + c3 * (float) Math.pow(t - 1f, 3) + c1 * (float) Math.pow(t - 1f, 2);
    }

    private static String formatDamage(float amount) {
        if (amount >= 10f || Math.abs(amount - Math.round(amount)) < 0.05f) return "-" + Math.round(amount);
        return "-" + String.format(java.util.Locale.ROOT, "%.1f", amount);
    }

    private static int damageColor(float amount) {
        if (amount < 3f) return 0xF4F4F4;
        if (amount < 8f) return 0xFFE45C;
        if (amount < 16f) return 0xFF9A3C;
        return 0xFF5A3A;
    }

    private static boolean abyssalContext(Minecraft mc) {
        if (mc.player == null) return false;
        if (!(mc.player.getRootVehicle() instanceof ColossalSquidEntity squid) || !squid.isTame()) return false;
        return mc.gameRenderer.getMainCamera().getFluidInCamera() == FogType.WATER;
    }

    private static void updateAbyssalVision(Minecraft mc) {
        long nanos = System.nanoTime();
        float dt = abyssalLastNanos == 0 ? 0f : Math.min(0.1f, (nanos - abyssalLastNanos) / 1.0e9f);
        abyssalLastNanos = nanos;
        float target = abyssalContext(mc) ? 1f : 0f;
        float speed = target > abyssalVision ? 0.8f : 2.5f;
        abyssalVision = Mth.clamp(abyssalVision + Math.signum(target - abyssalVision) * Math.min(Math.abs(target - abyssalVision), speed * dt), 0f, 1f);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        updateAbyssalVision(mc);
        if (event.getType() != FogType.WATER || abyssalVision <= 0f) return;
        event.scaleFarPlaneDistance(1f + ABYSSAL_FOG_BONUS * abyssalVision);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (abyssalVision <= 0f) return;
        if (event.getCamera().getFluidInCamera() != FogType.WATER) return;
        float lift = 0.2f * abyssalVision;
        event.setRed(Mth.lerp(lift, event.getRed(), Math.min(1f, event.getRed() * 1.35f + 0.02f)));
        event.setGreen(Mth.lerp(lift, event.getGreen(), Math.min(1f, event.getGreen() * 1.35f + 0.06f)));
        event.setBlue(Mth.lerp(lift, event.getBlue(), Math.min(1f, event.getBlue() * 1.35f + 0.08f)));
    }
}
