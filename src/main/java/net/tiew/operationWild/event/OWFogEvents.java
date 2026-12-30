package net.tiew.operationWild.event;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.custom.AbyssalLavaBlock;
import net.tiew.operationWild.worldgen.biome.OWAbyssClimate;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class OWFogEvents {

    private static final float ARENA_RED   = 52f / 255f;
    private static final float ARENA_GREEN = 92f / 255f;
    private static final float ARENA_BLUE  = 48f / 255f;
    private static final float ARENA_NEAR  = 24f;
    private static final float ARENA_FAR   = 168f;

    private static final float AQUA_RED   = 12f / 255f;
    private static final float AQUA_GREEN = 40f / 255f;
    private static final float AQUA_BLUE  = 56f / 255f;
    private static final float AQUA_NEAR  = -6f;
    private static final float AQUA_FAR   = 62f;

    private static final float[][] ABYSS_COLORS = {
            {6f / 255f, 19f / 255f, 21f / 255f},
            {5f / 255f, 20f / 255f, 12f / 255f},
            {3f / 255f, 4f / 255f, 14f / 255f},
            {13f / 255f, 7f / 255f, 11f / 255f}
    };
    private static final float ABYSS_TINT_RATE = 1.2f;
    private static final float[] abyssColor = ABYSS_COLORS[0].clone();
    private static final float ABYSS_NEAR  = -6f;
    private static final float[] ABYSS_FARS = {44f, 44f, 46f, 80f};
    private static float abyssFar = ABYSS_FARS[0];

    private static final float[] MIST_COLOR = {17f / 255f, 56f / 255f, 23f / 255f};
    private static final float[] VAPOR_COLOR = {11f / 255f, 11f / 255f, 32f / 255f};
    private static float[] mistColor = MIST_COLOR;
    private static final float MIST_NEAR = -3f;
    private static final float MIST_FAR = 15f;
    private static final float MIST_RATE = 5f;
    private static final float LAVA_RATE = 40f;
    private static final float OIL_LIGHT = 0.14f;
    private static final float MIDNIGHT_LIGHT = 0.03f;
    private static final float INCANDESCENT_LIGHT = 0.035f;
    private static final float[] LAVA_COLOR = {168f / 255f, 40f / 255f, 4f / 255f};
    private static final float LAVA_FAR = 2.5f;
    private static float mistFar = 15f;

    private static final float SCARLET_RED   = 40f / 255f;
    private static final float SCARLET_GREEN = 104f / 255f;
    private static final float SCARLET_BLUE  = 130f / 255f;
    private static final float SCARLET_NEAR  = -4f;
    private static final float SCARLET_FAR   = 96f;
    private static final float SCARLET_DEPTH = 64f;
    private static final float SCARLET_LIGHT = 0.26f;


    private static final float AQUA_AIR_NEAR = 12f;
    private static final float AQUA_AIR_FAR  = 96f;

    private static final float BLEND_DURATION = 2.0f; // secondes pour transition complète

    private static float arenaBlend  = 0f;
    private static float aquaBlend   = 0f;
    private static float abyssBlend  = 0f;
    private static float mistBlend = 0f;
    private static float oilBlend = 0f;
    private static float midnightBlend = 0f;
    private static float incandescentBlend = 0f;
    private static float scarletBlend = 0f;
    private static float scarletDaylight = 1f;
    private static float glacialCold = 0f;
    private static boolean glacialWater = false;
    private static long  lastNanos   = 0L;

    private static float deltaSeconds() {
        long now = System.nanoTime();
        float dt = lastNanos == 0L ? 0f : (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        return dt;
    }

    private static float advance(float current, boolean targetActive, float dt) {
        float step = dt / BLEND_DURATION;
        return Math.clamp(current + (targetActive ? step : -step), 0f, 1f);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static boolean isInScarletWater() {
        return scarletBlend > 0f;
    }

    public static boolean isInIncandescentWater() {
        return incandescentBlend > 0.5f;
    }

    public static boolean isInAbyssalLava() {
        return mistBlend > 0.5f && mistColor == LAVA_COLOR;
    }

    public static boolean isInAbyssWater() {
        return abyssBlend > 0.5f;
    }

    public static float scarletLight() {
        return SCARLET_LIGHT * scarletBlend * scarletDaylight;
    }

    public static boolean isInGlacialWater() {
        return glacialWater;
    }

    public static float glacialCold() {
        return glacialCold;
    }

    private static float daylight(ClientLevel level) {
        return Math.clamp(lerp(0.12f, 1f, (level.getSkyDarken(1f) - 0.2f) / 0.8f), 0.12f, 1f);
    }

    public static float abyssLight() {
        return Math.max(OIL_LIGHT * oilBlend, Math.max(MIDNIGHT_LIGHT * midnightBlend, INCANDESCENT_LIGHT * incandescentBlend));
    }

    private static boolean inArena(Entity entity) {
        return entity != null && entity.level().dimension().equals(OWDimensions.ARENA);
    }

    /** Aire engloutie de la dimension d'arène : reconnue au biome, pas à la position. */
    private static boolean inAquaticArena(Entity entity) {
        return inArena(entity)
                && entity.level().getBiome(entity.blockPosition()).is(OWBiomes.ARENA_AQUATIC_BIOME);
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        boolean underwater = event.getCamera().getFluidInCamera() == FogType.WATER;
        Entity entity = event.getCamera().getEntity();
        boolean inAqua = inAquaticArena(entity);

        float dt = deltaSeconds();
        // La teinte verte est celle du colisée terrestre : l'aire engloutie a la sienne, en bleu.
        arenaBlend = advance(arenaBlend, !underwater && inArena(entity) && !inAqua, dt);
        aquaBlend = advance(aquaBlend, inAqua, dt);
        Holder<Biome> cameraBiome = entity == null ? null : entity.level().getBiome(event.getCamera().getBlockPosition());
        boolean inAbyss = cameraBiome != null && OWBiomes.isAbyss(cameraBiome);
        if (inAbyss) {
            int kind = OWAbyssClimate.kindOf(cameraBiome).ordinal();
            float[] target = ABYSS_COLORS[kind];
            float step = abyssBlend <= 0f ? 1f : Math.min(1f, dt * ABYSS_TINT_RATE);
            for (int i = 0; i < 3; i++) abyssColor[i] = lerp(abyssColor[i], target[i], step);
            abyssFar = lerp(abyssFar, ABYSS_FARS[kind], step);
        }
        abyssBlend = advance(abyssBlend, underwater && inAbyss, dt);

        boolean inMist = entity != null && OWOilAbyssHazards.isInMist(entity.level(), event.getCamera().getPosition());
        oilBlend = advance(oilBlend, underwater && inAbyss && OWAbyssClimate.kindOf(cameraBiome) == OWAbyssClimate.Kind.OIL, dt);
        midnightBlend = advance(midnightBlend, underwater && inAbyss && OWAbyssClimate.kindOf(cameraBiome) == OWAbyssClimate.Kind.MIDNIGHT, dt);
        incandescentBlend = advance(incandescentBlend, underwater && inAbyss && OWAbyssClimate.kindOf(cameraBiome) == OWAbyssClimate.Kind.INCANDESCENT, dt);
        boolean inLava = entity != null && AbyssalLavaBlock.contains(entity.level(), event.getCamera().getPosition());
        boolean inVapor = entity != null && OWOilAbyssHazards.isInVapor(entity.level(), event.getCamera().getPosition());
        if (inLava) mistColor = LAVA_COLOR;
        else if (inMist) mistColor = MIST_COLOR;
        else if (inVapor) mistColor = VAPOR_COLOR;
        if (inLava || inMist || inVapor) mistFar = inLava ? LAVA_FAR : MIST_FAR;
        mistBlend = advance(mistBlend, inLava || underwater && (inMist || inVapor), dt * (inLava ? LAVA_RATE : MIST_RATE));

        scarletBlend = advance(scarletBlend, underwater && cameraBiome != null && cameraBiome.is(OWBiomes.SCARLET_OCEAN_BIOME), dt);
        if (scarletBlend > 0f && underwater && entity != null && entity.level() instanceof ClientLevel level) {
            scarletDaylight = daylight(level);
            float depth = Math.clamp((float) (level.getSeaLevel() - event.getCamera().getPosition().y) / SCARLET_DEPTH, 0f, 1f);
            float shade = scarletDaylight * lerp(1.2f, 0.72f, depth);
            event.setRed(lerp(event.getRed(), SCARLET_RED * shade, scarletBlend));
            event.setGreen(lerp(event.getGreen(), SCARLET_GREEN * shade, scarletBlend));
            event.setBlue(lerp(event.getBlue(), SCARLET_BLUE * shade, scarletBlend));
        }

        boolean inIcebergSea = cameraBiome != null && cameraBiome.is(OWBiomes.ICEBERG_SEA_BIOME);
        glacialCold = advance(glacialCold, inIcebergSea, dt);
        glacialWater = underwater && inIcebergSea;

        if (abyssBlend > 0f && underwater && entity != null) {
            event.setRed(lerp(event.getRed(), abyssColor[0], abyssBlend));
            event.setGreen(lerp(event.getGreen(), abyssColor[1], abyssBlend));
            event.setBlue(lerp(event.getBlue(), abyssColor[2], abyssBlend));
        }
        if (mistBlend > 0f && (underwater || mistColor == LAVA_COLOR)) {
            event.setRed(lerp(event.getRed(), mistColor[0], mistBlend));
            event.setGreen(lerp(event.getGreen(), mistColor[1], mistBlend));
            event.setBlue(lerp(event.getBlue(), mistColor[2], mistBlend));
        }
        if (abyssBlend > 0f && underwater && entity != null) return;

        if (arenaBlend > 0f && !underwater) {
            event.setRed(lerp(event.getRed(), ARENA_RED, arenaBlend));
            event.setGreen(lerp(event.getGreen(), ARENA_GREEN, arenaBlend));
            event.setBlue(lerp(event.getBlue(), ARENA_BLUE, arenaBlend));
        }

        if (aquaBlend > 0f) {
            event.setRed(lerp(event.getRed(), AQUA_RED, aquaBlend));
            event.setGreen(lerp(event.getGreen(), AQUA_GREEN, aquaBlend));
            event.setBlue(lerp(event.getBlue(), AQUA_BLUE, aquaBlend));
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        FogType fluid = event.getCamera().getFluidInCamera();

        if (isInAbyssalLava() && fluid == FogType.NONE) {
            event.setNearPlaneDistance(MIST_NEAR);
            event.setFarPlaneDistance(LAVA_FAR);
            event.setCanceled(true);
            return;
        }

        if ((abyssBlend > 0f || mistBlend > 0f) && fluid == FogType.WATER) {
            float near = lerp(event.getNearPlaneDistance(), ABYSS_NEAR, abyssBlend);
            float far = lerp(event.getFarPlaneDistance(), abyssFar, abyssBlend);
            event.setNearPlaneDistance(lerp(near, MIST_NEAR, mistBlend));
            event.setFarPlaneDistance(lerp(far, mistFar, mistBlend));
            event.setCanceled(true);
            return;
        }

        if (scarletBlend > 0f && fluid == FogType.WATER) {
            float far = Math.min(SCARLET_FAR, event.getRenderer().getRenderDistance());
            event.setNearPlaneDistance(lerp(event.getNearPlaneDistance(), SCARLET_NEAR, scarletBlend));
            event.setFarPlaneDistance(lerp(event.getFarPlaneDistance(), far, scarletBlend));
            event.setCanceled(true);
            return;
        }

        if (aquaBlend > 0f) {
            if (fluid == FogType.WATER) {
                event.setNearPlaneDistance(lerp(event.getNearPlaneDistance(), AQUA_NEAR, aquaBlend));
                event.setFarPlaneDistance(lerp(event.getFarPlaneDistance(), AQUA_FAR, aquaBlend));
                event.setCanceled(true);
            } else if (event.getMode() == FogRenderer.FogMode.FOG_TERRAIN) {
                event.setNearPlaneDistance(lerp(event.getNearPlaneDistance(), AQUA_AIR_NEAR, aquaBlend));
                event.setFarPlaneDistance(lerp(event.getFarPlaneDistance(), AQUA_AIR_FAR, aquaBlend));
                event.setCanceled(true);
            }
            return;
        }

        if (arenaBlend <= 0f || fluid != FogType.NONE) return;
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;

        event.setNearPlaneDistance(lerp(event.getNearPlaneDistance(), ARENA_NEAR, arenaBlend));
        event.setFarPlaneDistance(lerp(event.getFarPlaneDistance(), ARENA_FAR, arenaBlend));
        event.setCanceled(true);
    }
}
