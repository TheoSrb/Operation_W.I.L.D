package net.tiew.operationWild.client.cinematic;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematicEffect;
import net.tiew.operationWild.cinematic.OWCinematicPath;
import net.tiew.operationWild.cinematic.OWCinematicViews;
import net.tiew.operationWild.cinematic.OWEasing;
import net.tiew.operationWild.cinematic.OWLookTarget;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.PlayCinematicPacket;
import net.tiew.operationWild.networking.packets.to_server.CinematicStatePacket;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWCinematicPlayer {

    public static final int LOCAL = 0;

    private static final double MAX_STEP = 0.1;
    private static final double STEP_SMOOTHING = 0.15;
    private static final double DRIFT_CORRECTION = 0.12;
    private static final double LOAD_TIMEOUT = 6.0;
    private static final double FAR_DISTANCE = 40.0;
    private static final double FAR_MIN_WAIT = 0.6;
    private static final double SKIP_HOLD = 0.9;
    private static final double SKIP_FADE = 0.3;
    private static final double REVEAL = 0.5;
    private static final double TARGET_SMOOTHING = 0.12;
    private static final double FOCUS_SMOOTHING = 0.25;
    private static final double TARGET_EXPIRY = 0.25;
    private static final double AUTO_FOCUS_RANGE = 96.0;
    private static final double BODY_HIDE_DISTANCE = 0.75;
    private static final double WALL_NEAREST = 0.6;
    private static final double WALL_MARGIN = 0.4;
    private static final double WALL_CLOSE = 0.08;
    private static final double WALL_REOPEN = 0.7;

    private static final float ABOVE_HUD = 500f;
    private static final float BELOW_HUD = -500f;

    private enum Phase { LOADING, PLAYING, REVEALING }

    public record View(Vec3 position, float yaw, float pitch, float roll) {
    }

    private static final class Tracked {
        private Vec3 position;
        private double time;

        private Tracked(Vec3 position, double time) {
            this.position = position;
            this.time = time;
        }
    }

    private static @Nullable OWCinematicPlayer current;
    private static @Nullable PlayCinematicPacket waiting;

    private final int id;
    private final OWCinematic cinematic;
    private final OWCinematic.Settings settings;
    private final OWCinematicPath path;
    private final double startAt;
    private final long savedDayTime;
    private final long savedGameTime;
    private final float savedRain;
    private final Set<OWCinematicEffect> fired = new HashSet<>();
    private final List<SoundInstance> sounds = new ArrayList<>();
    private final Map<UUID, Tracked> tracked = new HashMap<>();
    private final @Nullable OWCinematicPostEffect postEffect;

    private Phase phase = Phase.LOADING;
    private long lastNanos = System.nanoTime();
    private double wall;
    private double phaseTime;
    private double realClock;
    private double clock;
    private double smoothStep;
    private double skipHeld;
    private double skipFade = -1.0;
    private double revealStart = -1.0;
    private double focusDistance = -1.0;
    private double clearance = 1.0;
    private int clearedShot = -1;
    private int loops;
    private @Nullable OWCinematicPath.Pose pose;
    private @Nullable Vec3 cameraPosition;

    private OWCinematicPlayer(int id, OWCinematic cinematic, double startAt) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        this.id = id;
        this.cinematic = cinematic;
        this.settings = cinematic.settings();
        this.savedDayTime = level.getDayTime();
        this.savedGameTime = level.getGameTime();
        this.savedRain = level.getRainLevel(1f);
        this.path = cinematic.path(new OWCinematicPath.Defaults(mc.options.fov().get(), Math.floorMod(savedDayTime, 24000L), savedRain));
        this.startAt = Mth.clamp(startAt, 0.0, path.duration());
        for (OWCinematicEffect effect : cinematic.effects()) {
            if (startAt > 0.0 && effect.startTime(path) < startAt) fired.add(effect);
        }
        boolean needsShader = cinematic.keyframes().stream().anyMatch(key -> key.lens().filter().isPresent() || key.lens().blur().isPresent());
        this.postEffect = needsShader ? OWCinematicPostEffect.create() : null;
    }

    public static void request(PlayCinematicPacket packet) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null || screen instanceof ChatScreen) {
            play(packet.cinematic(), packet.id(), 0.0);
        } else {
            stop();
            waiting = packet;
        }
    }

    public static void play(OWCinematic cinematic) {
        play(cinematic, LOCAL, 0.0);
    }

    public static void play(OWCinematic cinematic, int id, double startAt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        stop();
        current = new OWCinematicPlayer(id, cinematic, startAt);
        if (id != LOCAL) OWNetworkHandler.sendToServer(new CinematicStatePacket(id, CinematicStatePacket.LOADING));
        if (current.settings.lockPlayer()) {
            if (mc.screen != null) mc.setScreen(null);
            KeyMapping.releaseAll();
            mc.player.setSprinting(false);
            if (mc.player.isUsingItem() && mc.gameMode != null) mc.gameMode.releaseUsingItem(mc.player);
        }
    }

    public static void stop() {
        waiting = null;
        if (current != null) current.release(true);
    }

    public static boolean isPlaying() {
        return current != null && current.phase != Phase.REVEALING;
    }

    public static boolean isLocked() {
        return isPlaying() && current.settings.lockPlayer();
    }

    public static boolean hidesHud() {
        return isPlaying() && current.settings.hideHud() && (current.phase == Phase.PLAYING || current.settings.flyIn() <= 0f);
    }

    private static boolean keepsHud() {
        return isPlaying() && !current.settings.hideHud();
    }

    public static boolean detachesCamera() {
        return isPlaying() && current.cameraPosition != null;
    }

    public static boolean isActive() {
        return current != null;
    }

    static @Nullable OWCinematicPlayer current() {
        return current;
    }

    public static @Nullable View updateCamera(Camera camera, float partialTick) {
        return current == null ? null : current.frame(camera, partialTick);
    }

    OWCinematic cinematic() {
        return cinematic;
    }

    OWCinematic.Settings settings() {
        return settings;
    }

    OWCinematicPath path() {
        return path;
    }

    double effectTime() {
        if (phase != Phase.PLAYING) return -1.0;
        double time = pathTime();
        return path.isLooping() && path.duration() > 0.0 ? time % path.duration() : time;
    }

    float skipProgress() {
        return settings.skippable() || id == LOCAL ? (float) Mth.clamp(skipHeld / SKIP_HOLD, 0.0, 1.0) : 0f;
    }

    double playedSeconds() {
        return phase == Phase.PLAYING ? clock : 0.0;
    }

    boolean isShowing() {
        return phase == Phase.PLAYING || (phase == Phase.LOADING && settings.flyIn() <= 0f);
    }

    float barsAmount() {
        if (!settings.letterbox() || phase == Phase.REVEALING) return 0f;
        if (phase == Phase.LOADING) return 0f;
        double in = clock / 0.8;
        double out = path.isLooping() ? 1.0 : (totalTime() - clock) / 0.8;
        return (float) OWEasing.smoother(Math.min(in, out));
    }

    float blackness() {
        double black = 0.0;
        if (phase == Phase.LOADING) {
            if (settings.flyIn() <= 0f && phaseTime > 0.05) black = 1.0;
            if (settings.fadeIn() > 0f) black = 1.0;
            return (float) black;
        }
        if (phase == Phase.REVEALING) {
            if (revealStart < 0.0) return 1f;
            return (float) (1.0 - OWEasing.smoother((phaseTime - revealStart) / REVEAL));
        }
        if (settings.fadeIn() > 0f && startAt <= 0.0) black = 1.0 - OWEasing.smoother(clock / settings.fadeIn());
        if (settings.fadeOut() > 0f && !path.isLooping()) black = Math.max(black, 1.0 - OWEasing.smoother((totalTime() - clock) / settings.fadeOut()));
        black = Math.max(black, path.cutBlackness(effectTime()));
        if (skipFade >= 0.0) black = Math.max(black, OWEasing.smoother(skipFade / SKIP_FADE));
        return (float) Mth.clamp(black, 0.0, 1.0);
    }

    private double pathTime() {
        return startAt + Math.max(0.0, clock - flyIn()) * settings.speed();
    }

    private double flyIn() {
        return startAt > 0.0 ? 0.0 : settings.flyIn();
    }

    private double totalTime() {
        return flyIn() + (path.duration() - startAt) / settings.speed() + settings.flyOut();
    }

    private View frame(Camera camera, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        View natural = new View(camera.getPosition(), camera.getYRot(), camera.getXRot(), camera.getRoll());
        long now = System.nanoTime();
        double step = mc.isPaused() ? 0.0 : Math.min(MAX_STEP, (now - lastNanos) / 1.0E9);
        lastNanos = now;
        wall += step;
        phaseTime += step;

        return switch (phase) {
            case LOADING -> load(mc, natural, partialTick);
            case PLAYING -> advance(mc, natural, step, partialTick);
            case REVEALING -> reveal(mc, natural);
        };
    }

    private View load(Minecraft mc, View natural, float partialTick) {
        boolean flying = settings.flyIn() > 0f && startAt <= 0.0;
        pose = path.sample(startAt, target -> targetPosition(mc, target, partialTick));
        Vec3 first = pose.position().add(anchor(mc, partialTick));
        boolean far = first.subtract(mc.player.position()).horizontalDistance() > FAR_DISTANCE;
        boolean ready = far ? phaseTime > FAR_MIN_WAIT && isLoaded(mc, first, !flying) : isLoaded(mc, first, false);
        if (ready || phaseTime > LOAD_TIMEOUT) {
            enter(Phase.PLAYING);
            if (id != LOCAL) OWNetworkHandler.sendToServer(new CinematicStatePacket(id, CinematicStatePacket.PLAYING));
            return advance(mc, natural, 0.0, partialTick);
        }
        if (flying) return natural;
        return publish(new View(first, pose.yaw(), pose.pitch(), pose.roll()));
    }

    private View advance(Minecraft mc, View natural, double step, float partialTick) {
        advanceClock(step);
        updateSkip(mc, step);

        double time = pathTime();
        if (path.isLooping() && path.duration() > 0.0) {
            int turn = (int) (time / path.duration());
            if (turn != loops) {
                loops = turn;
                fired.clear();
            }
        }
        Vec3 anchor = anchor(mc, partialTick);
        fireEffects(mc, effectTime(), anchor);

        boolean over = !path.isLooping() && clock >= totalTime();
        if (over || skipFade > SKIP_FADE) return finish(mc, natural);

        pose = path.sample(time, target -> targetPosition(mc, target, partialTick));
        applySky(mc.level);
        View view = new View(pose.position().add(anchor), pose.yaw(), pose.pitch(), pose.roll());
        if (settings.avoidWalls() && pose.target() != null) view = clearWalls(mc, view, pose.target().add(anchor), path.shotIndex(time), step);
        view = disturb(view);

        double flyIn = flyIn();
        double leftToFly = totalTime() - clock;
        if (clock < flyIn) view = blend(natural, view, (float) OWEasing.smoother(clock / flyIn));
        else if (!path.isLooping() && settings.flyOut() > 0f && leftToFly < settings.flyOut()) {
            view = blend(natural, view, (float) OWEasing.smoother(leftToFly / settings.flyOut()));
        }
        updateFocus(mc, view, step, anchor);
        return publish(view);
    }

    private void advanceClock(double step) {
        if (step <= 0.0) return;
        realClock += step;
        smoothStep = smoothStep <= 0.0 ? step : Mth.lerp(STEP_SMOOTHING, smoothStep, step);
        clock += Math.max(0.0, smoothStep + (realClock - clock - smoothStep) * DRIFT_CORRECTION);
    }

    private void updateSkip(Minecraft mc, double step) {
        if (skipFade >= 0.0) {
            skipFade += step;
            return;
        }
        if (!settings.skippable() && id != LOCAL) return;
        boolean held = mc.screen == null && isPhysicallyDown(mc, mc.options.keyJump);
        skipHeld = held ? skipHeld + step : Math.max(0.0, skipHeld - step * 2.5);
        if (skipHeld >= SKIP_HOLD) skipFade = 0.0;
    }

    private static boolean isPhysicallyDown(Minecraft mc, KeyMapping mapping) {
        InputConstants.Key key = mapping.getKey();
        long window = mc.getWindow().getWindow();
        return switch (key.getType()) {
            case KEYSYM -> key.getValue() > 0 && InputConstants.isKeyDown(window, key.getValue());
            case MOUSE -> GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
            default -> false;
        };
    }

    private View finish(Minecraft mc, View natural) {
        boolean skipped = skipFade >= 0.0;
        boolean dark = skipped || settings.fadeOut() > 0f || !isLoaded(mc, mc.player.position(), false);
        endWorldChanges(mc, skipped);
        if (id != LOCAL) OWNetworkHandler.sendToServer(new CinematicStatePacket(id, CinematicStatePacket.FINISHED));
        OWCinematicViews.setClient(null);
        if (settings.lockPlayer()) KeyMapping.setAll();
        if (!dark) {
            release(false);
            return natural;
        }
        enter(Phase.REVEALING);
        return natural;
    }

    private View reveal(Minecraft mc, View natural) {
        if (revealStart < 0.0) {
            boolean ready = phaseTime > 0.05 && isLoaded(mc, mc.player.position(), false) && mc.levelRenderer.isSectionCompiled(mc.player.blockPosition());
            if (ready || phaseTime > LOAD_TIMEOUT || mc.level.isOutsideBuildHeight(mc.player.blockPosition())) revealStart = phaseTime;
        } else if (phaseTime - revealStart > REVEAL) {
            release(false);
        }
        return natural;
    }

    private void enter(Phase next) {
        phase = next;
        phaseTime = 0.0;
    }

    private void release(boolean interrupted) {
        Minecraft mc = Minecraft.getInstance();
        if (phase != Phase.REVEALING) {
            endWorldChanges(mc, interrupted);
            if (settings.lockPlayer()) KeyMapping.setAll();
            if (interrupted && id != LOCAL && mc.getConnection() != null) OWNetworkHandler.sendToServer(new CinematicStatePacket(id, CinematicStatePacket.FINISHED));
        }
        if (postEffect != null) postEffect.close();
        OWCinematicViews.setClient(null);
        if (current == this) current = null;
    }

    private void endWorldChanges(Minecraft mc, boolean silence) {
        if (silence) sounds.forEach(mc.getSoundManager()::stop);
        sounds.clear();
        ClientLevel level = mc.level;
        if (level == null || pose == null) return;
        if (!Float.isNaN(pose.dayTime())) level.getLevelData().setDayTime(savedDayTime + Math.max(0L, level.getGameTime() - savedGameTime));
        if (!Float.isNaN(pose.rain())) level.setRainLevel(savedRain);
    }

    private View publish(View view) {
        cameraPosition = view.position();
        OWCinematicViews.setClient(view.position());
        return view;
    }

    private static View blend(View natural, View scene, float weight) {
        return new View(natural.position().lerp(scene.position(), weight), Mth.rotLerp(weight, natural.yaw(), scene.yaw()),
                Mth.lerp(weight, natural.pitch(), scene.pitch()), Mth.lerp(weight, natural.roll(), scene.roll()));
    }

    private View clearWalls(Minecraft mc, View view, Vec3 target, int shot, double step) {
        Vec3 offset = view.position().subtract(target);
        double length = offset.length();
        double free = 1.0;
        if (length > WALL_NEAREST) {
            BlockHitResult hit = mc.level.clip(new ClipContext(target, view.position(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
            double reach = hit.getLocation().distanceTo(target);
            if (hit.getType() != HitResult.Type.MISS && !hit.isInside()) free = Math.min(1.0, Math.max(WALL_NEAREST, reach - WALL_MARGIN) / length);
        }
        if (shot != clearedShot) {
            clearedShot = shot;
            clearance = free;
        } else {
            clearance = Mth.lerp(1.0 - Math.exp(-step / (free < clearance ? WALL_CLOSE : WALL_REOPEN)), clearance, free);
            clearance = Math.min(clearance, free + WALL_MARGIN * 0.7 / length);
        }
        return new View(target.add(offset.scale(clearance)), view.yaw(), view.pitch(), view.roll());
    }

    private float sceneWeight() {
        double flyIn = flyIn();
        if (clock < flyIn) return (float) OWEasing.smoother(clock / flyIn);
        double left = totalTime() - clock;
        if (!path.isLooping() && settings.flyOut() > 0f && left < settings.flyOut()) return (float) OWEasing.smoother(left / settings.flyOut());
        return 1f;
    }

    private View disturb(View view) {
        double yaw = 0.0;
        double pitch = 0.0;
        double roll = 0.0;
        Vec3 position = view.position();
        double t = wall;

        float handheld = settings.handheld();
        if (handheld > 0f) {
            yaw += handheld * (0.55 * Math.sin(t * 0.73) + 0.28 * Math.sin(t * 1.69 + 1.3) + 0.12 * Math.sin(t * 3.07 + 0.4));
            pitch += handheld * (0.42 * Math.sin(t * 0.91 + 2.1) + 0.22 * Math.sin(t * 1.93 + 0.7) + 0.1 * Math.sin(t * 3.41));
            roll += handheld * (0.35 * Math.sin(t * 0.61 + 0.9) + 0.12 * Math.sin(t * 1.37));
            position = position.add(handheld * 0.03 * Math.sin(t * 0.83), handheld * 0.035 * Math.sin(t * 1.21 + 0.5), handheld * 0.03 * Math.sin(t * 0.97 + 1.9));
        }

        double shake = pose.shake();
        double time = effectTime();
        for (OWCinematicEffect effect : cinematic.effects()) {
            if (effect.type() != OWCinematicEffect.Type.SHAKE) continue;
            double elapsed = time - effect.startTime(path);
            if (elapsed < 0.0 || elapsed >= effect.duration()) continue;
            double fade = 1.0 - elapsed / effect.duration();
            shake += effect.strength() * fade * fade;
        }
        shake *= ClientConfig.SPEC.isLoaded() ? ClientConfig.CAMERA_SHAKE_INTENSITY.get() : 1.0;
        if (shake > 0.0) {
            yaw += shake * (0.9 * Math.sin(t * 41.0) + 0.6 * Math.sin(t * 27.3 + 1.1));
            pitch += shake * (0.9 * Math.sin(t * 37.0 + 2.0) + 0.6 * Math.sin(t * 23.9));
            roll += shake * (1.1 * Math.sin(t * 31.0 + 0.6) + 0.5 * Math.sin(t * 19.7));
            position = position.add(shake * 0.05 * Math.sin(t * 34.1), shake * 0.06 * Math.sin(t * 39.7 + 0.8), shake * 0.05 * Math.sin(t * 29.3 + 1.7));
        }
        return new View(position, view.yaw() + (float) yaw, Mth.clamp(view.pitch() + (float) pitch, -90f, 90f), view.roll() + (float) roll);
    }

    private @Nullable Vec3 targetPosition(Minecraft mc, OWLookTarget target, float partialTick) {
        return switch (target.kind()) {
            case POINT -> target.point();
            case VIEWER -> follow(mc.player, mc.player.getEyeHeight() * 0.9, partialTick).subtract(anchor(mc, partialTick));
            case ENTITY -> {
                Entity entity = target.entity().map(uuid -> find(mc.level, uuid)).orElse(null);
                if (entity == null) {
                    Tracked last = target.entity().map(tracked::get).orElse(null);
                    yield last == null ? null : last.position.subtract(anchor(mc, partialTick));
                }
                yield follow(entity, entity.getBbHeight() * 0.6, partialTick).subtract(anchor(mc, partialTick));
            }
        };
    }

    private Vec3 anchor(Minecraft mc, float partialTick) {
        if (cinematic.attachedTo().isEmpty()) return Vec3.ZERO;
        UUID uuid = cinematic.attachedTo().get();
        Entity entity = find(mc.level, uuid);
        UUID key = new UUID(uuid.getMostSignificantBits(), ~uuid.getLeastSignificantBits());
        if (entity == null) {
            Tracked last = tracked.get(key);
            return last == null ? mc.player.getPosition(partialTick) : last.position;
        }
        return follow(key, entity, 0.0, partialTick);
    }

    private Vec3 follow(Entity entity, double height, float partialTick) {
        return follow(entity.getUUID(), entity, height, partialTick);
    }

    private Vec3 follow(UUID key, Entity entity, double height, float partialTick) {
        float partial = entity.level().tickRateManager().isEntityFrozen(entity) ? 1f : partialTick;
        Vec3 wanted = entity.getPosition(partial).add(0, height, 0);
        Tracked state = tracked.get(key);
        if (state == null || wall - state.time > TARGET_EXPIRY || state.position.distanceTo(wanted) > 16.0) {
            tracked.put(key, new Tracked(wanted, wall));
            return wanted;
        }
        double elapsed = wall - state.time;
        if (elapsed > 0.0) {
            state.position = state.position.lerp(wanted, 1.0 - Math.exp(-elapsed / TARGET_SMOOTHING));
            state.time = wall;
        }
        return state.position;
    }

    private static @Nullable Entity find(ClientLevel level, UUID uuid) {
        for (Entity entity : level.entitiesForRendering()) {
            if (entity.getUUID().equals(uuid)) return entity;
        }
        return null;
    }

    private void updateFocus(Minecraft mc, View view, double step, Vec3 anchor) {
        if (postEffect == null || pose.blur() <= 0f) return;
        double wanted = pose.focus();
        if (wanted <= 0.0) {
            if (pose.target() != null) {
                wanted = pose.target().add(anchor).distanceTo(view.position());
            } else {
                Vec3 to = view.position().add(Vec3.directionFromRotation(view.pitch(), view.yaw()).scale(AUTO_FOCUS_RANGE));
                HitResult hit = mc.level.clip(new ClipContext(view.position(), to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
                wanted = hit.getLocation().distanceTo(view.position());
            }
        }
        focusDistance = focusDistance < 0.0 ? wanted : Mth.lerp(1.0 - Math.exp(-step / FOCUS_SMOOTHING), focusDistance, wanted);
    }

    private void applySky(ClientLevel level) {
        if (!Float.isNaN(pose.dayTime())) {
            long day = Math.floorDiv(savedDayTime, 24000L) * 24000L;
            level.getLevelData().setDayTime(day + Math.round(pose.dayTime()));
        }
        if (!Float.isNaN(pose.rain())) level.setRainLevel(pose.rain());
    }

    private void fireEffects(Minecraft mc, double time, Vec3 anchor) {
        for (OWCinematicEffect effect : cinematic.effects()) {
            if (clock < flyIn() && effect.startTime(path) <= 0.0) continue;
            if (fired.contains(effect) || effect.startTime(path) > time) continue;
            fired.add(effect);
            switch (effect.type()) {
                case SOUND -> effect.id().ifPresent(sound -> playSound(mc, sound, effect.strength(), effect.extra()));
                case PARTICLES -> effect.id().ifPresent(particle -> spawnParticles(mc.level, particle, effect.position().add(anchor), Math.round(effect.strength()), effect.extra()));
                case LIGHTNING -> strike(mc.level, effect.position().add(anchor));
                default -> {
                }
            }
        }
    }

    private void playSound(Minecraft mc, ResourceLocation id, float volume, float pitch) {
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getOptional(id).orElseGet(() -> SoundEvent.createVariableRangeEvent(id));
        SoundInstance instance = SimpleSoundInstance.forUI(sound, pitch, volume);
        sounds.add(instance);
        mc.getSoundManager().play(instance);
    }

    private static void spawnParticles(ClientLevel level, ResourceLocation id, Vec3 position, int count, float spread) {
        ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(id);
        if (!(type instanceof ParticleOptions options)) return;
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            level.addParticle(options, true, position.x + random.nextGaussian() * spread, position.y + random.nextGaussian() * spread * 0.6,
                    position.z + random.nextGaussian() * spread, random.nextGaussian() * 0.03, random.nextGaussian() * 0.03, random.nextGaussian() * 0.03);
        }
    }

    private static void strike(ClientLevel level, Vec3 position) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(position);
        bolt.setVisualOnly(true);
        level.addEntity(bolt);
    }

    private static boolean isLoaded(Minecraft mc, Vec3 position, boolean compiled) {
        ChunkPos center = new ChunkPos(BlockPos.containing(position));
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (!mc.level.getChunkSource().hasChunk(center.x + x, center.z + z)) return false;
            }
        }
        BlockPos block = BlockPos.containing(position);
        return !compiled || mc.level.isOutsideBuildHeight(block) || mc.levelRenderer.isSectionCompiled(block);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (waiting != null && mc.screen == null && mc.level != null && mc.player != null) request(waiting);
        if (current == null) return;
        if (mc.level == null || mc.player == null || !mc.player.isAlive()) {
            stop();
            return;
        }
        if (isLocked()) KeyMapping.releaseAll();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!isLocked()) return;
        Input input = event.getInput();
        input.forwardImpulse = 0f;
        input.leftImpulse = 0f;
        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
        event.getEntity().setSprinting(false);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (!isLocked()) return;
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (isLocked() && Minecraft.getInstance().screen == null && event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (isLocked() && Minecraft.getInstance().screen == null) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderHand(RenderHandEvent event) {
        if (isPlaying()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event) {
        if (isPlaying()) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onNameTag(RenderNameTagEvent event) {
        if (hidesHud()) event.setCanRender(TriState.FALSE);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!isPlaying() || event.getEntity() != mc.player) return;
        boolean inHead = current.cameraPosition != null
                && current.cameraPosition.distanceTo(mc.player.getEyePosition(event.getPartialTick())) < BODY_HIDE_DISTANCE;
        if (inHead || (current.settings.hidePlayer() && current.sceneWeight() > 0.02f)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (!isPlaying() || current.pose == null || !event.usedConfiguredFov()) return;
        if (current.phase == Phase.LOADING && current.settings.flyIn() > 0f) return;
        float weight = current.phase == Phase.PLAYING ? current.sceneWeight() : 1f;
        event.setFOV(Mth.lerp(weight, event.getFOV(), current.pose.fov()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !isPlaying() || current.postEffect == null || current.pose == null) return;
        if (!current.isShowing()) return;
        float weight = current.phase == Phase.PLAYING ? current.sceneWeight() : 1f;
        current.postEffect.render(current.pose.look(), weight, current.pose.blur() * weight, (float) current.focusDistance, (float) current.wall);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGuiPre(RenderGuiEvent.Pre event) {
        if (hidesHud()) {
            OWCinematicOverlay.render(event.getGuiGraphics(), current, ABOVE_HUD);
            event.setCanceled(true);
        } else if (keepsHud()) {
            OWCinematicOverlay.render(event.getGuiGraphics(), current, BELOW_HUD);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGuiPost(RenderGuiEvent.Post event) {
        if (current != null && !hidesHud() && !keepsHud()) OWCinematicOverlay.render(event.getGuiGraphics(), current, ABOVE_HUD);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        stop();
    }

    @SubscribeEvent
    public static void onClone(ClientPlayerNetworkEvent.Clone event) {
        stop();
    }
}
