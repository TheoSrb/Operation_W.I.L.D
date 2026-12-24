package net.tiew.operationWild.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientArenaReward;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.ClaimArenaChestPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class OWArenaChestOpening {

    private enum Opening { NONE, ANTICIPATION, SHAKE, CHARGE, BURST, REVEAL }

    public static final int CHEST_W = 37;
    public static final int CHEST_H = 29;

    private static final long ANTICIPATION_MS = 700;
    private static final long SHAKE_MS = 2000;
    private static final long CHARGE_MS = 550;
    private static final long BURST_MS = 720;
    private static final long REVEAL_STEP_MS = 170;
    private static final long COINS_DELAY_MS = 520;
    private static final long FLIGHT_MS = 280;
    private static final long DISMISS_DELAY_MS = 720;
    private static final long CLAIM_TIMEOUT_MS = 6000;
    private static final ResourceLocation SPRITES =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/ow_teams_sprites.png");

    private final Font font = Minecraft.getInstance().font;
    private final List<float[]> burstParticles = new ArrayList<>();
    private final List<float[]> burstRays = new ArrayList<>();
    private Opening opening = Opening.NONE;
    private OWArena.Chest expected = OWArena.Chest.GOLD_NORMAL;
    private OWClientArenaReward.Reward reward;
    private long openingStart;
    private long openedAt;
    private int shakeTicks;
    private int landedSounds;
    private boolean skipRequested;
    private int width;
    private int height;

    public boolean active() {
        return opening != Opening.NONE;
    }

    public boolean settling() {
        return opening == Opening.ANTICIPATION;
    }

    public void click() {
        boolean shown = opening == Opening.REVEAL && System.currentTimeMillis() - openingStart >= fullRevealMs();
        if (shown) close();
        else if (reward != null) skipToReveal();
        else skipRequested = true;
    }

    private void playUi(SoundEvent sound, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
    }

    public void begin(boolean tribeChest, OWArena.Chest chest) {
        expected = chest;
        opening = Opening.ANTICIPATION;
        skipRequested = false;
        landedSounds = 0;
        OWCinematicState.setChestOpening(true);
        openingStart = System.currentTimeMillis();
        openedAt = openingStart;
        reward = null;
        shakeTicks = 0;
        OWClientArenaReward.clear();
        OWNetworkHandler.sendToServer(new ClaimArenaChestPacket(tribeChest));
        playUi(SoundEvents.CHEST_OPEN, 0.7f);
    }

    public void close() {
        opening = Opening.NONE;
        skipRequested = false;
        OWCinematicState.setChestOpening(false);
        reward = null;
        burstParticles.clear();
    }

    private void playRareChime() {
        playUi(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4f);
        playUi(SoundEvents.PLAYER_LEVELUP, 1.6f);
        playUi(SoundEvents.BEACON_POWER_SELECT, 1.8f);
    }

    private long fullRevealMs() {
        int n = reward != null ? reward.items().size() : 0;
        return Math.max(0, n - 1) * REVEAL_STEP_MS + FLIGHT_MS + COINS_DELAY_MS + DISMISS_DELAY_MS;
    }

    private void skipToReveal() {
        opening = Opening.REVEAL;
        openingStart = System.currentTimeMillis() - fullRevealMs();
        skipRequested = false;
        if (reward != null) spawnBurst(reward.chest().accent());
        boolean anyRare = false;
        if (reward != null) {
            landedSounds = reward.items().size();
            for (int i = 0; i < reward.items().size(); i++) anyRare |= reward.isRare(i);
        }
        if (anyRare) playRareChime();
        else playUi(SoundEvents.PLAYER_LEVELUP, 1.1f);
    }

    private void toPhase(Opening next) {
        opening = next;
        openingStart = System.currentTimeMillis();
    }

    private void advanceOpening() {
        if (opening == Opening.NONE) return;
        if (reward == null) {
            OWClientArenaReward.Reward r = OWClientArenaReward.poll();
            if (r != null) reward = r;
        }
        if (skipRequested && reward != null) { skipToReveal(); return; }
        long elapsed = System.currentTimeMillis() - openingStart;
        switch (opening) {
            case ANTICIPATION -> {
                if (elapsed >= ANTICIPATION_MS) { toPhase(Opening.SHAKE); playUi(SoundEvents.NOTE_BLOCK_BASS.value(), 0.5f); }
            }
            case SHAKE -> {
                if (reward == null && elapsed >= CLAIM_TIMEOUT_MS) { close(); return; }
                float p = Math.min(1f, elapsed / (float) SHAKE_MS);
                int expected = (int) (p * p * 14);
                while (shakeTicks < expected) {
                    shakeTicks++;
                    playUi(SoundEvents.NOTE_BLOCK_BASS.value(), 0.55f + 1.35f * p);
                }
                if (elapsed >= SHAKE_MS && reward != null) {
                    toPhase(Opening.CHARGE);
                    playUi(SoundEvents.BEACON_ACTIVATE, 1.6f);
                }
            }
            case CHARGE -> {
                if (elapsed >= CHARGE_MS) {
                    toPhase(Opening.BURST);
                    spawnBurst(currentChest().accent());
                    playUi(SoundEvents.GENERIC_EXPLODE.value(), 1.2f);
                    playUi(SoundEvents.PLAYER_LEVELUP, 1.1f);
                }
            }
            case BURST -> {
                if (elapsed >= BURST_MS) toPhase(Opening.REVEAL);
            }
            default -> {}
        }
    }

    private void spawnBurst(int accent) {
        burstParticles.clear();
        Random r = new Random();
        for (int i = 0; i < 130; i++) {
            float angle = (float) (-Math.PI / 2 + (r.nextDouble() - 0.5) * Math.PI * 1.45);
            float speed = 70f + r.nextFloat() * 230f;
            float size = 1.4f + r.nextFloat() * 3.6f;
            burstParticles.add(new float[]{ angle, speed, size });
        }
        burstRays.clear();
        for (int i = 0; i < 20; i++) {
            burstRays.add(new float[]{
                    (float) (r.nextDouble() * Math.PI * 2),
                    150f + r.nextFloat() * 300f,
                    2f + r.nextFloat() * 6f });
        }
    }

    private record ChestSprite(int u0, int v, int seam) {}

    private static ChestSprite chestSprite(OWArena.Chest chest) {
        int step = chest.size().ordinal() * CHEST_W;
        return switch (chest.material()) {
            case RUBY  -> new ChestSprite(0 + step, 198, 212 - 198);
            case GOLD  -> new ChestSprite(0 + step, 227, 238 - 227);
            case JADE  -> new ChestSprite(111 + step, 227, 245 - 227);
            case TRIBE -> new ChestSprite(111, 198, 207 - 198);
        };
    }

    private static int chestSeam(OWArena.Chest chest) {
        return chestSprite(chest).seam();
    }

    public static void drawChest(GuiGraphics g, int x, int y, OWArena.Chest chest,
                           boolean active, boolean hovered, float lift, float tint) {
        ChestSprite sprite = chestSprite(chest);
        int u = sprite.u0(), v = sprite.v(), seam = sprite.seam();
        if (!active) RenderSystem.setShaderColor(0.42f * tint, 0.42f * tint, 0.46f * tint, 1f);
        else if (hovered) RenderSystem.setShaderColor(1.18f * tint, 1.18f * tint, 1.18f * tint, 1f);
        else if (tint != 1f) RenderSystem.setShaderColor(tint, tint, tint, 1f);
        if (lift <= 0.001f) {
            g.blit(SPRITES, x, y, u, v, CHEST_W, CHEST_H, 256, 256);
        } else {
            g.blit(SPRITES, x, y + seam, u, v + seam,
                    CHEST_W, CHEST_H - seam, 256, 256);
            float mouth = Math.min(1f, lift * 2.2f);
            int light = chestLightColor(chest);
            final int fadeRows = 8;
            for (int i = -fadeRows; i <= 1; i++) {
                float k = i >= 0 ? 1f : 1f + i / (float) fadeRows;
                int a = (int) (235 * mouth * k * k);
                if (a <= 0) continue;
                int inset = 3 + Math.max(0, -i) / 2;
                g.fill(x + inset, y + seam + i, x + CHEST_W - inset, y + seam + i + 1,
                        (a << 24) | light);
            }
            float e = 1f - (1f - lift) * (1f - lift);
            int rise = Math.round(e * CHEST_H * 2.6f);
            g.pose().pushPose();
            g.pose().translate(x + CHEST_W / 2f, y + seam - rise, 0);
            g.pose().mulPose(Axis.ZP.rotationDegrees(-38f * e));
            g.pose().translate(-CHEST_W / 2f, -seam, 0);
            g.blit(SPRITES, 0, 0, u, v, CHEST_W, seam, 256, 256);
            g.pose().popPose();
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        if (hovered && active && lift == 0f) {
            g.fill(x - 1, y - 1, x + CHEST_W + 1, y, 0x55FFFFFF);
            g.fill(x - 1, y + CHEST_H, x + CHEST_W + 1, y + CHEST_H + 1, 0x55FFFFFF);
            g.fill(x - 1, y, x, y + CHEST_H, 0x55FFFFFF);
            g.fill(x + CHEST_W, y, x + CHEST_W + 1, y + CHEST_H, 0x55FFFFFF);
        }
    }

    public void render(GuiGraphics g, int screenWidth, int screenHeight) {
        width = screenWidth;
        height = screenHeight;
        advanceOpening();
        if (opening == Opening.NONE) return;
        long elapsed = System.currentTimeMillis() - openingStart;
        int cx = width / 2, cy = height / 2;
        int accent = currentChest().accent();
        int veilAlpha = switch (opening) {
            case ANTICIPATION -> (int) (216 * Math.min(1f, elapsed / (float) ANTICIPATION_MS));
            case SHAKE -> 216 + (int) (24 * Math.min(1f, elapsed / (float) SHAKE_MS));
            case CHARGE -> 240 + (int) (15 * Math.min(1f, elapsed / (float) CHARGE_MS));
            default -> 236;
        };
        g.fill(0, 0, width, height, (Math.min(255, veilAlpha) << 24));
        OWCinematicFx.drawVignette(g, width, height, 1f);
        switch (opening) {
            case ANTICIPATION -> {
                float p = OWCinematicFx.easeOut(Math.min(1f, elapsed / (float) ANTICIPATION_MS));
                drawChestGlow(g, cx, cy, accent, 0.25f * p, 0.9f);
                drawBigChest(g, cx, cy, accent, 0f, 0.55f + 0.45f * p);
                drawOpeningCaption(g, cx, cy, "owteams.arena.opening", 0x9A9A9A, p);
            }
            case SHAKE -> {
                float p = Math.min(1f, elapsed / (float) SHAKE_MS);
                float freq = 26.0f - 16.0f * p;
                int amp = Math.round(1f + p * p * 9f);
                int dx = (int) (Math.sin(elapsed / freq) * amp);
                int dy = (int) (Math.cos(elapsed / (freq * 0.72)) * amp * 0.6);
                drawChestGlow(g, cx + dx, cy + dy, accent, 0.25f + 0.75f * p * p,
                        0.9f + 0.35f * (float) Math.sin(elapsed / 90.0) * p);
                drawBigChest(g, cx + dx, cy + dy, accent, 0f, 1f);
                drawSeamCracks(g, cx + dx, cy + dy, p, elapsed);
                drawOpeningCaption(g, cx, cy, "owteams.arena.opening", 0xCCCCCC, 1f);
            }
            case CHARGE -> {
                float p = Math.min(1f, elapsed / (float) CHARGE_MS);
                drawChestGlow(g, cx, cy, accent, 1f + 2.4f * p, 1f);
                drawBigChest(g, cx, cy, accent, 0f, 1f + 0.08f * p);
                drawSeamCracks(g, cx, cy, 1f, elapsed);
                g.fill(0, 0, width, height, ((int) (255 * p * p) << 24) | 0xFFFFFF);
            }
            case BURST -> {
                float p = Math.min(1f, elapsed / (float) BURST_MS);
                float since = elapsed / 1000f;
                OWCinematicFx.drawRays(g, cx, cy, burstRays, since, 1f, accent, 0.8f);
                OWCinematicFx.drawShockwave(g, cx, cy, since, 1f);
                drawChestGlow(g, cx, cy, accent, 2.0f * (1f - p), 1f);
                drawLightColumn(g, cx, chestMouthY(cy), accent, 0.4f + 1.5f * p, chestSpanX());
                drawBigChest(g, cx, cy, accent, p, 1f);
                drawBurstParticles(g, cx, cy - 10, since, accent);
                float flash = 1f - Math.min(1f, elapsed / 260f);
                int a = (int) (255 * flash * flash);
                if (a > 0) g.fill(0, 0, width, height, (a << 24) | 0xFFFFFF);
            }
            case REVEAL -> {
                float since = (BURST_MS + elapsed) / 1000f;
                int lift = reward != null
                        ? (rewardGrid(reward.items().size()).rows() - 1) * 15 : 0;
                int chestHalf = (CHEST_H * bigChestScale()) / 2;
                lift = Math.min(lift, Math.max(0, cy - 46 - chestHalf - 4));
                int chestCy = cy - 46 - lift;
                OWCinematicFx.drawRays(g, cx, chestCy, burstRays, since, 1f, accent, 0.8f);
                drawChestGlow(g, cx, chestCy, accent, 0.5f, 1f);
                float breath = 0.55f + 0.18f * (float) Math.sin(System.currentTimeMillis() / 260.0);
                drawLightColumn(g, cx, chestMouthY(chestCy), accent, breath, chestSpanX());
                drawBigChest(g, cx, chestCy, accent, 1f, 1f);
                drawBurstParticles(g, cx, chestCy - 10, since, accent);
                renderRewardCards(g, cx, cy - 4 - lift, elapsed, accent);
            }
            default -> {}
        }
    }

    private static int chestLightColor(OWArena.Chest chest) {
        return switch (chest.material()) {
            case RUBY -> 0xFFB78C;
            case JADE -> 0xC0D988;
            case GOLD, TRIBE -> 0xFFFFFF;
        };
    }

    private OWArena.Chest currentChest() {
        return reward != null ? reward.chest() : expected;
    }

    private int bigChestScale() { return height < 220 ? 2 : 3; }

    private int chestSpanX() { return Math.round(CHEST_W * bigChestScale() * 0.58f); }

    private int chestMouthY(int cy) {
        int scale = bigChestScale();
        int seam = chestSeam(reward != null ? reward.chest() : expected);
        return cy - (CHEST_H * scale) / 2 + seam * scale;
    }

    private void drawOpeningCaption(GuiGraphics g, int cx, int cy, String key, int color, float alpha) {
        int a = (int) (255 * Math.max(0f, Math.min(1f, alpha)));
        if (a <= 4) return;
        g.drawCenteredString(font, Component.translatable(key), cx, cy + 66, (a << 24) | (color & 0xFFFFFF));
    }

    private void drawChestGlow(GuiGraphics g, int cx, int cy, int accent, float intensity, float pulse) {
        if (intensity <= 0.01f) return;
        int base = accent & 0xFFFFFF;
        int color = intensity > 1f ? blend(base, 0xFFFFFF, Math.min(1f, intensity - 1f)) : base;
        int radius = Math.round(66 * (0.55f + 0.75f * Math.min(2.2f, intensity)) * pulse);
        OWCinematicFx.drawGlow(g, cx, cy, radius, color, Math.min(2.2f, intensity));
    }

    private void drawLightColumn(GuiGraphics g, int cx, int mouthY, int accent,
                                 float intensity, int width) {
        if (intensity <= 0.01f) return;
        final int segments = 56;
        final float segH = 4.5f;
        int light = chestLightColor(currentChest());
        int base = accent & 0xFFFFFF;
        for (int i = 0; i < segments; i++) {
            float t = i / (float) segments;
            float taper = (1f - t) * (1f - t) * 0.75f + 0.12f;
            int halfW = Math.max(1, Math.round(width * 0.5f * taper * Math.min(1.3f, intensity)));
            int a = (int) (105 * intensity * (1f - t) * (1f - t));
            if (a <= 0) continue;
            int color = blend(base, light, Math.min(1f, 0.35f + (1f - t)));
            int y0 = Math.round(mouthY - segH * (i + 1));
            int y1 = Math.round(mouthY - segH * i);
            g.fill(cx - halfW, y0, cx + halfW, y1, (a << 24) | color);
        }
    }

    private void drawSeamCracks(GuiGraphics g, int cx, int cy, float p, long elapsed) {
        if (p <= 0.05f) return;
        float scale = bigChestScale();
        int halfW = (int) (CHEST_W * scale / 2f);
        int seam = chestSeam(reward != null ? reward.chest() : expected);
        int seamY = cy - (int) (CHEST_H * scale / 2f) + (int) (seam * scale);
        float flicker = 0.75f + 0.25f * (float) Math.sin(elapsed / 45.0);
        int thickness = Math.max(1, (int) (p * 6f * flicker));
        int alpha = (int) (255 * Math.min(1f, p * 1.3f) * flicker);
        g.fill(cx - halfW, seamY - thickness / 2, cx + halfW, seamY - thickness / 2 + thickness,
                (alpha << 24) | chestLightColor(currentChest()));
        int beams = 7;
        for (int i = 0; i < beams; i++) {
            int bx = cx - halfW + (int) ((i + 0.5f) * (halfW * 2f / beams));
            int len = (int) (p * p * (26 + (i * 13 % 22)) * flicker);
            if (len <= 0) continue;
            int a = (int) (150 * p * flicker);
            g.fill(bx - 1, seamY - len, bx + 1, seamY, (a << 24) | chestLightColor(currentChest()));
        }
    }

    private static int blend(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return (Math.round(ar + (br - ar) * t) << 16)
                | (Math.round(ag + (bg - ag) * t) << 8)
                | Math.round(ab + (bb - ab) * t);
    }

    private void drawBigChest(GuiGraphics g, int cx, int cy, int accent, float lift, float extraScale) {
        final float scale = bigChestScale() * extraScale;
        OWArena.Chest chest = reward != null ? reward.chest() : expected;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(scale, scale, 1f);
        drawChest(g, -CHEST_W / 2, -CHEST_H / 2, chest, true, false, lift, 1f);
        g.pose().popPose();
    }

    private void drawBurstParticles(GuiGraphics g, int cx, int cy, float t, int accent) {
        int base = accent & 0xFFFFFF;
        for (float[] pt : burstParticles) {
            float ang = pt[0], speed = pt[1], size = pt[2];
            float px = cx + (float) Math.cos(ang) * speed * t;
            float py = cy + (float) Math.sin(ang) * speed * t + 0.5f * 190f * t * t;
            float life = Math.max(0f, 1f - t / 1.6f);
            int a = (int) (255 * life);
            if (a <= 0) continue;
            int s = Math.max(1, (int) (size * (0.5f + 0.5f * life)));
            int ix = (int) px, iy = (int) py;
            g.fill(ix - s, iy - s, ix + s, iy + s, (a << 24) | base);
            g.fill(ix - 1, iy - 1, ix + 1, iy + 1, (Math.min(255, a + 60) << 24) | 0xFFFFFF);
        }
    }

    private void renderRewardCards(GuiGraphics g, int cx, int cy, long elapsed, int accent) {
        if (reward == null) return;
        List<ItemStack> items = reward.items();
        g.drawCenteredString(font, Component.translatable("owteams.arena.reward.title")
                .withStyle(Style.EMPTY.withBold(true).withColor(TextColor.fromRgb(accent))), cx, cy, accent);
        int n = items.size();
        RewardGrid grid = rewardGrid(n);
        int card = grid.card(), gap = grid.gap(), perRow = grid.perRow(), rows = grid.rows();
        int cardY = cy + 14;
        int sourceY = cy - 34;
        int revealed = (int) Math.min(n, elapsed / REVEAL_STEP_MS);
        for (int i = 0; i < revealed; i++) {
            int row = i / perRow, col = i % perRow;
            int inRow = Math.min(perRow, n - row * perRow);
            int rowW = inRow * card + Math.max(0, inRow - 1) * gap;
            int x = cx - rowW / 2 + col * (card + gap);
            int rowY = cardY + row * (card + gap);
            long age = elapsed - i * REVEAL_STEP_MS;
            float flight = easeOut(Math.min(1f, age / (float) FLIGHT_MS));
            int drawX = Math.round(cx + (x - cx) * flight);
            int drawY = Math.round(sourceY + (rowY - sourceY) * flight);
            float pop = age < FLIGHT_MS ? 0.45f + 0.55f * flight
                    : (age < FLIGHT_MS + 130
                        ? 1f + 0.22f * (float) Math.sin((age - FLIGHT_MS) / 130f * Math.PI) : 1f);
            boolean rare = reward.isRare(i);
            int edge = rare ? chestLightColor(reward.chest()) : (accent & 0xFFFFFF);
            if (rare) {
                float pulse = 0.55f + 0.45f * (float) Math.sin((System.currentTimeMillis() - openedAt) / 1000f * 3.6f + i);
                OWCinematicFx.drawGlow(g, drawX + card / 2, drawY + card / 2,
                        Math.round(card * 0.95f), edge, 0.85f + 0.5f * pulse);
            }
            g.pose().pushPose();
            g.pose().translate(drawX + card / 2f, drawY + card / 2f, 0);
            g.pose().scale(pop, pop, 1f);
            g.pose().translate(-card / 2f, -card / 2f, 0);
            g.fill(0, 0, card, card, rare ? 0xF01C1C22 : 0xF0141418);
            if (rare) {
                g.fill(0, 0, card, 1, 0xFF000000 | edge);
                g.fill(0, card - 1, card, card, 0xFF000000 | edge);
                g.fill(0, 0, 1, card, 0xFF000000 | edge);
                g.fill(card - 1, 0, card, card, 0xFF000000 | edge);
            } else {
                g.fill(0, 0, card, 1, 0xFF000000 | edge);
                g.fill(0, card - 1, card, card, 0x33FFFFFF);
            }
            g.pose().popPose();
            if (age >= FLIGHT_MS && i >= landedSounds) {
                landedSounds = i + 1;
                if (rare) playRareChime();
                else playUi(SoundEvents.NOTE_BLOCK_HAT.value(), 1.5f);
            }
            if (flight < 1f) {
                int a = (int) (150 * (1f - flight));
                g.fill(drawX + card / 2 - 2, drawY + card / 2, drawX + card / 2 + 2,
                        sourceY + card / 2, (a << 24) | edge);
            }
            ItemStack stack = items.get(i);
            g.renderItem(stack, drawX + (card - 16) / 2, drawY + (card - 16) / 2);
            g.renderItemDecorations(font, stack, drawX + (card - 16) / 2, drawY + (card - 16) / 2);
        }
        long coinsAt = (n - 1) * REVEAL_STEP_MS + FLIGHT_MS + COINS_DELAY_MS;
        if (revealed >= n && elapsed >= coinsAt) {
            int coinsY = cardY + rows * (card + gap) + 6;
            long coinsAge = elapsed - coinsAt;
            float pop = coinsAge < 200 ? 0.6f + 0.4f * easeOut(coinsAge / 200f)
                    : (coinsAge < 340 ? 1f + 0.14f * (float) Math.sin((coinsAge - 200) / 140f * Math.PI) : 1f);
            String label = "+" + reward.coins();
            int labelW = font.width(label);
            final int icon = 16, gapIcon = 3;
            int totalW = labelW + gapIcon + icon;
            g.pose().pushPose();
            g.pose().translate(cx, coinsY + 6, 0);
            g.pose().scale(pop, pop, 1f);
            g.drawString(font, label, -totalW / 2, -4, 0xFFFFD257, true);
            g.blit(coinTexture(reward.coins()), -totalW / 2 + labelW + gapIcon, -icon / 2,
                    0, 0, icon, icon, icon, icon);
            g.pose().popPose();
            if (elapsed > coinsAt + 700) {
                g.drawCenteredString(font, Component.translatable("owteams.arena.reward.dismiss"),
                        cx, coinsY + 20, 0x8A8A8A);
            }
        }
    }

    private record RewardGrid(int card, int gap, int perRow, int rows) {
        int height() { return rows * (card + gap); }
    }

    private RewardGrid rewardGrid(int n) {
        final int gap = 4;
        boolean cramped = height < 200;
        int maxRows = cramped ? 2 : 3;
        int card = cramped ? 20 : 26;
        int maxRowW = Math.min(width - 40, 360);
        int perRow = Math.max(1, maxRowW / (card + gap));
        if (n > perRow * maxRows) {
            perRow = (n + maxRows - 1) / maxRows;
            card = Math.max(12, maxRowW / perRow - gap);
        }
        return new RewardGrid(card, gap, perRow, Math.max(1, (n + perRow - 1) / perRow));
    }

    private static float easeOut(float t) {
        float c = Math.max(0f, Math.min(1f, t));
        return 1f - (1f - c) * (1f - c);
    }

    private static ResourceLocation coinTexture(int coins) {
        String name = coins >= 33 ? "coin_4"
                : coins >= 17 ? "coin_3"
                : coins >= 7 ? "coin_2"
                : "coin";
        return ResourceLocation.fromNamespaceAndPath(
                OperationWild.MOD_ID, "textures/misc/" + name + ".png");
    }
}
