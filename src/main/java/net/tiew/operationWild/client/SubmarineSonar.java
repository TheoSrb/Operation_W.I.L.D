package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.Submarine;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SubmarineSonar {

    private static final double SPREAD_PER_TICK = 2.0;
    private static final double HULL_MARGIN = 2.0;
    private static final int ECHO_RED = 255;
    private static final int ECHO_GREEN = 184;
    private static final int ECHO_BLUE = 64;
    private static final int HOLD_TICKS = 90;
    private static final int FADE_TICKS = 30;

    private static final Map<Integer, Integer> ECHOES = new HashMap<>();
    private static Submarine source;
    private static Vec3 origin = Vec3.ZERO;
    private static double range;
    private static int age = -1;

    private SubmarineSonar() {
    }

    public static void ping(Submarine submarine, double reach) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getVehicle() != submarine) return;
        clear();
        source = submarine;
        origin = submarine.getBoundingBox().getCenter();
        range = reach;
        age = 0;
    }

    public static boolean isActive() {
        return age >= 0;
    }

    public static Vec3 getOrigin() {
        return origin;
    }

    public static double getRange() {
        return range;
    }

    public static double getWaveRadius(float partialTick) {
        return (age + partialTick) * SPREAD_PER_TICK;
    }

    public static float getStrength(float partialTick) {
        return Mth.clamp((lifeTicks() - age - partialTick) / FADE_TICKS, 0.0f, 1.0f);
    }

    public static boolean isRevealed(Entity entity) {
        Integer seen = ECHOES.get(entity.getId());
        return seen != null && age >= seen;
    }

    public static int getEchoColor() {
        float fade = Math.max(0.25f, getStrength(0.0f));
        return FastColor.ARGB32.color((int) (ECHO_RED * fade), (int) (ECHO_GREEN * fade), (int) (ECHO_BLUE * fade));
    }

    public static Vec3 getHullCenter(float partialTick) {
        return source.getPosition(partialTick).add(0, source.getBbHeight() * 0.5, 0);
    }

    public static float getHullRadius() {
        return (float) (Math.max(source.getBbWidth(), source.getBbHeight()) * 0.5 + HULL_MARGIN);
    }

    private static int lifeTicks() {
        return Mth.ceil(range / SPREAD_PER_TICK) + HOLD_TICKS + FADE_TICKS;
    }

    private static void clear() {
        ECHOES.clear();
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
        if (!isActive() || mc.isPaused()) return;
        if (mc.level == null || mc.player == null || mc.player.getVehicle() != source || age >= lifeTicks()) {
            clear();
            return;
        }
        findEchoes(mc);
        age++;
    }

    private static void findEchoes(Minecraft mc) {
        double reach = age * SPREAD_PER_TICK;
        if (reach > range + SPREAD_PER_TICK) return;
        for (Entity entity : mc.level.getEntitiesOfClass(Entity.class, new AABB(origin, origin).inflate(reach), SubmarineSonar::isEcho)) {
            double distance = entity.getBoundingBox().getCenter().distanceTo(origin);
            if (distance <= Math.min(reach, range)) ECHOES.putIfAbsent(entity.getId(), Mth.ceil(distance / SPREAD_PER_TICK));
        }
    }

    private static boolean isEcho(Entity entity) {
        if (!entity.isAlive() || entity == source || entity.getRootVehicle() == source || entity.isSpectator() || entity instanceof ArmorStand) return false;
        return entity instanceof LivingEntity || entity instanceof ItemEntity || entity instanceof VehicleEntity;
    }
}
