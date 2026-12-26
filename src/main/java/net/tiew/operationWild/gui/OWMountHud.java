package net.tiew.operationWild.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OWMountHud {

    public static final int PAW_COUNT = 10;
    private static final int PAW_SPACING = 8;
    private static final int MEDALLION_RISE = 52;
    private static final int MEDALLION_RADIUS = 13;
    private static final float PAW_MIN_LUMA = 118f;

    private static final long LAG_HOLD_MS = 650L;
    private static final float LAG_CATCH_UP = 5f;
    private static final long ENERGY_LACK_FLASH_MS = 1200L;

    private static final int OUTLINE = 0xFF000000;
    private static final int[] EMPTY_RAMP = {0xA8332D29, 0xA8292522, 0xA8211D1B, 0xA81A1715};
    private static final int[] FLASH_RAMP = {0xFFFFFFFF, 0xFFF4ECEC, 0xFFDCCFCF, 0xFFC4B4B4};
    private static final int[] HEAL_RAMP = {0xFFDCFFB4, 0xFF9EE35C, 0xFF6CB83C, 0xFF4A8A2A};
    private static final long HEAL_FLASH_MS = 650L;
    private static final int[] FALLBACK_RAMP = {0xFFC9A27E, 0xFF9C7556, 0xFF73513A, 0xFF4E3526};

    private static final int ENERGY_LIGHT = 0xFFB7A4E0;
    private static final int ENERGY_DARK = 0xFF8B7EC1;
    private static final int ENERGY_EMPTY_LIGHT = 0xFF636363;
    private static final int ENERGY_EMPTY_DARK = 0xFF535353;
    private static final int ENERGY_LACK_LIGHT = 0xFFE0524E;
    private static final int ENERGY_LACK_DARK = 0xFFB2413F;
    private static final int ENERGY_SPEND_LIGHT = 0xFFDCE2F0;
    private static final int ENERGY_SPEND_DARK = 0xFFB0B8CC;
    private static final int ENERGY_WARM_LIGHT = 0xFFF4C766;
    private static final int ENERGY_WARM_DARK = 0xFFC88A2E;
    private static final int ENERGY_WARM_GLINT = 0xFFFFEDB0;
    private static final long ENERGY_WARM_SWEEP_MS = 2600L;
    private static final float ENERGY_WARM_GLINT_WIDTH = 0.05f;

    private static final String[] PAW_SHAPE = {
            ".........",
            "..##.##..",
            "..##.##..",
            ".........",
            ".#.###.#.",
            "..#####..",
            "..#####..",
            "...###...",
            "........."
    };
    private static final int[][] PAW_PIXELS = buildPaw();
    private static final int[][] MEDALLION_PIXELS = buildMedallion();

    private static final Map<Integer, int[]> RAMPS = new HashMap<>();
    private static final Map<Integer, int[]> PAW_RAMPS = new HashMap<>();
    private static boolean rampsLoaded;

    private static int trackedEntityId = -1;
    private static float lastHealth;
    private static float lagHealth;
    private static long lastHurtMs;
    private static float healFrom;
    private static long lastHealMs = -100000L;
    private static long lastFrameMs;

    private static int energyLackEntityId = -1;
    private static long energyLackUntilMs;

    private OWMountHud() {
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            RAMPS.clear();
            PAW_RAMPS.clear();
            rampsLoaded = false;
        });
    }

    public static int medallionCenterX(int screenWidth) {
        return screenWidth / 2;
    }

    public static int medallionCenterY(int screenHeight) {
        return screenHeight - MEDALLION_RISE;
    }

    public static boolean isEnergyLackFlashing(int entityId) {
        return energyLackEntityId == entityId && Util.getMillis() < energyLackUntilMs;
    }

    public static void render(GuiGraphics g, OWEntity entity, int screenWidth, int screenHeight) {
        long now = Util.getMillis();
        float dt = lastFrameMs == 0L ? 0f : Math.min(0.1f, (now - lastFrameMs) / 1000f);
        lastFrameMs = now;

        float health = Math.max(0f, entity.getHealth());
        float maxHealth = Math.max(1f, entity.getMaxHealth());
        if (entity.getId() != trackedEntityId) {
            trackedEntityId = entity.getId();
            lastHealth = health;
            lagHealth = health;
            healFrom = health;
            lastHealMs = -100000L;
        }
        if (health < lastHealth - 0.01f) lastHurtMs = now;
        if (health > lastHealth + 0.01f) {
            if (now - lastHealMs > HEAL_FLASH_MS) healFrom = lastHealth;
            lastHealMs = now;
        }
        lastHealth = health;
        if (lagHealth < health || now - lastHurtMs > LAG_HOLD_MS) {
            lagHealth = lagHealth < health ? health : Mth.lerp(Math.min(1f, dt * LAG_CATCH_UP), lagHealth, health);
            if (Math.abs(lagHealth - health) < 0.05f) lagHealth = health;
        }

        if (entity.canShowVitalEnergyLack) {
            entity.canShowVitalEnergyLack = false;
            energyLackEntityId = entity.getId();
            energyLackUntilMs = now + ENERGY_LACK_FLASH_MS;
        }

        int space = OWEntityHud.getEntitySpace(entity);
        int[] ramp = rampFor(space);
        int[] pawRamp = pawRampFor(space);
        int mx = medallionCenterX(screenWidth);
        int my = medallionCenterY(screenHeight);

        float fraction = health / maxHealth;
        float lagFraction = lagHealth / maxHealth;
        float healFraction = now - lastHealMs <= HEAL_FLASH_MS ? Math.min(healFrom, health) / maxHealth : fraction;
        RenderSystem.enableBlend();
        g.drawManaged(() -> {
            drawPaws(g, entity, pawRamp, screenWidth / 2, screenHeight - 39, fraction, lagFraction, healFraction, now);
            drawMedallion(g, entity, ramp, mx, my, now);
        });
        RenderSystem.disableDepthTest();
        drawHead(g, entity, mx, my);
        RenderSystem.enableDepthTest();
        g.drawManaged(() -> OWNoticeBadges.renderSeals(g, entity, mx + 10, my - 16));
        RenderSystem.disableBlend();
    }

    private static void drawPaws(GuiGraphics g, OWEntity entity, int[] ramp, int cx, int y, float fraction, float lagFraction, float healFraction, long now) {
        int units = fraction <= 0f ? 0 : Mth.ceil(fraction * PAW_COUNT * 2);
        int lagUnits = lagFraction <= 0f ? 0 : Mth.ceil(lagFraction * PAW_COUNT * 2);
        int healUnits = healFraction <= 0f ? 0 : Mth.ceil(healFraction * PAW_COUNT * 2);
        boolean critical = fraction <= 0.25f;
        boolean flashOn = (now / 110L) % 2 == 0;
        int tick = entity.tickCount;
        int outline = critical && (tick / 5) % 2 == 0 ? 0xFF6E1414 : OUTLINE;

        for (int i = 0; i < PAW_COUNT; i++) {
            int px = cx + 82 - i * PAW_SPACING;
            int py = y;
            if (critical && units > 0) py += ((tick * 31 + i * 17) * 1103515245 >>> 16) & 1;

            int full = units - i * 2;
            int lag = lagUnits - i * 2;
            int healed = healUnits - i * 2;
            int[] litRamp = ramp;
            int litAmount = Mth.clamp(full, 0, 2);
            int baseAmount = Mth.clamp(full, 0, 2);
            if (lag > full && flashOn) {
                litRamp = FLASH_RAMP;
                litAmount = Mth.clamp(lag, 0, 2);
            } else if (full > healed && flashOn) {
                litRamp = HEAL_RAMP;
                baseAmount = Mth.clamp(healed, 0, 2);
            }
            drawPaw(g, px, py, litRamp, litAmount, ramp, baseAmount, outline);
        }
    }

    private static void drawPaw(GuiGraphics g, int x, int y, int[] litRamp, int litAmount, int[] baseRamp, int baseAmount, int outline) {
        for (int[] p : PAW_PIXELS) {
            int color;
            if (p[2] < 0) {
                color = outline;
            } else if (baseAmount == 2 || (baseAmount == 1 && p[0] >= 4)) {
                color = baseRamp[p[2]];
            } else if (litAmount == 2 || (litAmount == 1 && p[0] >= 4)) {
                color = litRamp[p[2]];
            } else {
                color = EMPTY_RAMP[p[2]];
            }
            g.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, color);
        }
    }

    private static void drawMedallion(GuiGraphics g, OWEntity entity, int[] ramp, int mx, int my, long now) {
        float used = (float) Mth.clamp(entity.getVitalEnergy() / Math.max(0.0001, entity.getVitalEnergyCapacity()), 0.0, 1.0);
        float energy = 1f - used;
        boolean lack = isEnergyLackFlashing(entity.getId()) && (now / 90L) % 2 == 0;
        boolean spending = entity.isCombo()
                || (entity.isRunning() && entity.isVehicle() && entity.isTame()
                && entity.getDeltaMovement().horizontalDistanceSqr() > 0.00005);
        boolean spendBlink = spending && used < 0.75f && (entity.tickCount / 5) % 2 == 0;
        boolean warm = entity.isEnergyRecoveryBoosted();
        float glint = (now % ENERGY_WARM_SWEEP_MS) / (float) ENERGY_WARM_SWEEP_MS;

        int backTop = shade(ramp[2], 0.52f);
        int backBottom = shade(ramp[3], 0.48f);
        int rimLight = shade(ramp[1], 0.62f);
        int rimDark = shade(ramp[3], 0.30f);

        for (int[] p : MEDALLION_PIXELS) {
            int color;
            switch (p[2]) {
                case 0 -> color = p[1] < 0 ? backTop : backBottom;
                case 3 -> color = rimLight;
                case 4 -> color = rimDark;
                case 1 -> {
                    boolean lit = p[3] / 1000f >= 1f - energy;
                    boolean inner = p[4] == 0;
                    if (lack) color = inner ? ENERGY_LACK_LIGHT : ENERGY_LACK_DARK;
                    else if (!lit) color = inner ? ENERGY_EMPTY_LIGHT : ENERGY_EMPTY_DARK;
                    else if (spendBlink) color = inner ? ENERGY_SPEND_LIGHT : ENERGY_SPEND_DARK;
                    else if (warm) color = Math.abs(p[3] / 1000f - glint) < ENERGY_WARM_GLINT_WIDTH
                            ? ENERGY_WARM_GLINT : (inner ? ENERGY_WARM_LIGHT : ENERGY_WARM_DARK);
                    else color = inner ? ENERGY_LIGHT : ENERGY_DARK;
                }
                default -> color = OUTLINE;
            }
            g.fill(mx + p[0], my + p[1], mx + p[0] + 1, my + p[1] + 1, color);
        }
    }

    private static void drawHead(GuiGraphics g, OWEntity entity, int mx, int my) {
        OWEntityHud.EntityIconData icon = OWEntityHud.getEntityIconData(entity);
        if (icon == null) return;
        int x = mx - icon.width / 2;
        int y = my - icon.height / 2;
        g.blit(OWEntityHud.HEADS, x, y, icon.textureX, icon.textureY, icon.width, icon.height);
    }

    private static int[][] buildPaw() {
        int size = PAW_SHAPE.length;
        boolean[][] fill = new boolean[size][size];
        for (int y = 0; y < size; y++)
            for (int x = 0; x < size; x++)
                fill[y][x] = PAW_SHAPE[y].charAt(x) == '#';
        List<int[]> pixels = new ArrayList<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (fill[y][x]) {
                    boolean up = !at(fill, x, y - 1);
                    boolean down = !at(fill, x, y + 1);
                    boolean left = !at(fill, x - 1, y);
                    boolean right = !at(fill, x + 1, y);
                    int tone = 1;
                    if (up) tone = 0;
                    if (down || right) tone = 2;
                    if (down && right) tone = 3;
                    if (left && !up && !down) tone = 1;
                    pixels.add(new int[]{x, y, tone});
                } else if (at(fill, x + 1, y) || at(fill, x - 1, y) || at(fill, x, y + 1) || at(fill, x, y - 1)) {
                    pixels.add(new int[]{x, y, -1});
                }
            }
        }
        return pixels.toArray(new int[0][]);
    }

    private static boolean at(boolean[][] fill, int x, int y) {
        return y >= 0 && y < fill.length && x >= 0 && x < fill[y].length && fill[y][x];
    }

    private static int[][] buildMedallion() {
        List<int[]> pixels = new ArrayList<>();
        int r = MEDALLION_RADIUS;
        for (int y = -r; y < r; y++) {
            for (int x = -r; x < r; x++) {
                double dx = x + 0.5;
                double dy = y + 0.5;
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d > r + 0.2) continue;
                double angle = Math.atan2(dx, -dy);
                if (angle < 0) angle += Math.PI * 2;
                int permille = (int) Math.round(angle / (Math.PI * 2) * 1000);
                int kind;
                if (d <= r - 2.9) {
                    if (d > r - 3.9 && dx + dy < -4) kind = 3;
                    else if (d > r - 3.9 && dx + dy > 4) kind = 4;
                    else kind = 0;
                } else if (d <= r - 0.8) kind = 1;
                else kind = 2;
                pixels.add(new int[]{x, y, kind, permille, d <= r - 1.85 ? 0 : 1});
            }
        }
        return pixels.toArray(new int[0][]);
    }

    private static int[] rampFor(int space) {
        if (!rampsLoaded) loadRamps();
        int[] ramp = RAMPS.get(space);
        return ramp != null ? ramp : FALLBACK_RAMP;
    }

    private static int[] pawRampFor(int space) {
        int[] cached = PAW_RAMPS.get(space);
        if (cached != null) return cached;
        int[] base = rampFor(space);
        int mid = base[1];
        float luma = 0.2126f * ((mid >> 16) & 0xFF) + 0.7152f * ((mid >> 8) & 0xFF) + 0.0722f * (mid & 0xFF);
        float lift = luma >= PAW_MIN_LUMA ? 1f : Math.min(1.9f, PAW_MIN_LUMA / Math.max(1f, luma));
        int[] ramp = new int[4];
        for (int k = 0; k < 4; k++) ramp[k] = shade(base[k], lift);
        PAW_RAMPS.put(space, ramp);
        return ramp;
    }

    private static final int FIRST_EXTRA_SPACE = 35;
    private static final int EXTRA_BAR_ROWS = 20;
    private static final int EXTRA_BAR_U = 160;
    private static final int EXTRA_BAR_V = 110;

    private static void loadRamps() {
        rampsLoaded = true;
        Minecraft mc = Minecraft.getInstance();
        try (InputStream in = mc.getResourceManager().open(OWEntityHud.HEALTH_BARS)) {
            NativeImage img = NativeImage.read(in);
            int rows = (img.getHeight() - 10) / 7;
            for (int space = 0; space < rows + EXTRA_BAR_ROWS; space++) {
                int extra = space - FIRST_EXTRA_SPACE;
                int u = extra >= 0 ? EXTRA_BAR_U : 0;
                int v = extra >= 0 ? EXTRA_BAR_V + 7 * extra : 10 + 7 * space;
                List<int[]> colors = new ArrayList<>();
                for (int x = u + 1; x < u + 80; x++) {
                    for (int y = v; y < v + 7 && y < img.getHeight(); y++) {
                        int abgr = img.getPixelRGBA(x, y);
                        if (((abgr >>> 24) & 0xFF) < 200) continue;
                        int r = abgr & 0xFF;
                        int gr = (abgr >>> 8) & 0xFF;
                        int b = (abgr >>> 16) & 0xFF;
                        if (r + gr + b < 12) continue;
                        colors.add(new int[]{r, gr, b});
                    }
                }
                if (colors.size() < 40) continue;
                colors.sort((a, c) -> Float.compare(luma(a), luma(c)));
                int[] ramp = new int[4];
                float[] picks = {0.86f, 0.60f, 0.34f, 0.10f};
                for (int k = 0; k < 4; k++) {
                    int[] c = colors.get(Math.min(colors.size() - 1, (int) (picks[k] * colors.size())));
                    ramp[k] = 0xFF000000 | (c[0] << 16) | (c[1] << 8) | c[2];
                }
                RAMPS.put(space, ramp);
            }
            img.close();
        } catch (Exception ignored) {
        }
    }

    private static float luma(int[] c) {
        return 0.2126f * c[0] + 0.7152f * c[1] + 0.0722f * c[2];
    }

    private static int shade(int argb, float factor) {
        int r = Math.min(255, (int) (((argb >> 16) & 0xFF) * factor));
        int gr = Math.min(255, (int) (((argb >> 8) & 0xFF) * factor));
        int b = Math.min(255, (int) ((argb & 0xFF) * factor));
        return 0xFF000000 | (r << 16) | (gr << 8) | b;
    }
}
