package net.tiew.operationWild.gui;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import net.tiew.operationWild.entity.misc.WhaleVoyageChart;
import net.tiew.operationWild.networking.packets.to_client.WhaleChartPacket;
import net.tiew.operationWild.networking.packets.to_server.WhaleVoyagePacket;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class WhaleVoyageScreen extends Screen {

    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 214;
    private static final int SIDE_WIDTH = 110;
    private static final int PIXELS_PER_CELL = 4;
    private static final int BLOCK = 64;
    private static final int BLOCKS = (WhaleVoyageChart.SIZE + BLOCK - 1) / BLOCK;
    private static final int HIGH_LIMIT = 40;
    private static final int HIGH_BUDGET = 3;
    private static final int LOW_BUDGET = 24;
    private static final double HIGH_CELL_PIXELS = 3.0;
    private static final double WORLD_SIZE = WhaleVoyageChart.SIZE * WhaleVoyageChart.CELL;
    private static final double MAX_ZOOM = 1.6;
    private static final double DEFAULT_VIEW_BLOCKS = 640.0;
    private static final int LABEL = 0xFF404040;
    private static final int BAD = 0xFFB02020;
    private static final int GOOD = 0xFF1F6F2A;
    private static final int[] TERRAIN_COLORS = {
            0x7FB238, 0x2F7A1E, 0x3F6E2A, 0xE8D99A, 0x8A8A8A, 0xF4F8FF, 0x7FA8F0, 0x3F5FE0, 0x2A3DA8, 0x9FB8F0, 0xD6E8FF, 0xA9C8EC, 0x3A4458
    };

    private static final class MapTile {
        DynamicTexture low;
        DynamicTexture high;
        ResourceLocation lowId;
        ResourceLocation highId;
        boolean lowDirty = true;
        boolean highDirty = true;
        long used;
    }

    private final WhaleEntity whale;
    private boolean sounding;
    private WhaleVoyageChart chart;
    private boolean voyaging;
    private int voyageTargetX;
    private int voyageTargetZ;
    private List<WhaleVoyageChart.Point> activeRoute = List.of();
    private final MapTile[] tiles = new MapTile[BLOCKS * BLOCKS];
    private int highCount;
    private long frame;

    private double centerX;
    private double centerZ;
    private double zoom;
    private boolean dragging;
    private double dragTravel;

    private WhaleVoyageChart.Plan plan;
    private double selectedX;
    private double selectedZ;
    private boolean hasSelection;

    private Button actionButton;
    private int left;
    private int top;
    private int mapX;
    private int mapY;
    private int mapWidth;
    private int mapHeight;

    public WhaleVoyageScreen(WhaleEntity whale, WhaleChartPacket packet, WhaleVoyageChart chart) {
        super(Component.translatable("ow.whale.voyage.title"));
        this.whale = whale;
        apply(packet, chart);
        this.centerX = whale.getX();
        this.centerZ = whale.getZ();
        this.zoom = -1;
    }

    public WhaleEntity whale() {
        return this.whale;
    }

    public void refresh(WhaleChartPacket packet, WhaleVoyageChart chart) {
        boolean wasSounding = this.sounding;
        apply(packet, chart);
        if (this.hasSelection && !this.voyaging) select(this.selectedX, this.selectedZ, wasSounding && !this.sounding);
    }

    public void regionChanged(int x0, int z0, int width, int height) {
        int fromX = Math.max(0, (x0 - 1) / BLOCK);
        int fromZ = Math.max(0, (z0 - 1) / BLOCK);
        int toX = Math.min(BLOCKS - 1, (x0 + width) / BLOCK);
        int toZ = Math.min(BLOCKS - 1, (z0 + height) / BLOCK);
        for (int bz = fromZ; bz <= toZ; bz++) {
            for (int bx = fromX; bx <= toX; bx++) {
                MapTile tile = this.tiles[bz * BLOCKS + bx];
                if (tile == null) continue;
                tile.lowDirty = true;
                tile.highDirty = true;
            }
        }
    }

    private void apply(WhaleChartPacket packet, WhaleVoyageChart chart) {
        if (this.chart != chart) releaseTiles();
        this.chart = chart;
        this.voyaging = packet.voyaging();
        this.sounding = packet.sounding();
        this.voyageTargetX = packet.targetX();
        this.voyageTargetZ = packet.targetZ();
        List<WhaleVoyageChart.Point> route = new ArrayList<>();
        int[] raw = packet.route();
        for (int k = 0; k + 1 < raw.length; k += 2) route.add(new WhaleVoyageChart.Point(raw[k] + 0.5, raw[k + 1] + 0.5));
        this.activeRoute = route;
        if (this.voyaging) {
            this.hasSelection = false;
            this.plan = null;
        }
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;
        this.mapX = this.left + SIDE_WIDTH + 14;
        this.mapY = this.top + 19;
        this.mapWidth = PANEL_WIDTH - SIDE_WIDTH - 22;
        this.mapHeight = PANEL_HEIGHT - 27;
        if (this.zoom < 0) this.zoom = Math.min(this.mapWidth, this.mapHeight) / DEFAULT_VIEW_BLOCKS;
        clampView();

        this.actionButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> onAction())
                .bounds(this.left + 8, this.top + PANEL_HEIGHT - 54, SIDE_WIDTH, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("ow.whale.voyage.recenter"), button -> {
            this.centerX = this.whale.getX();
            this.centerZ = this.whale.getZ();
            clampView();
        }).bounds(this.left + 8, this.top + PANEL_HEIGHT - 30, SIDE_WIDTH, 20).build());
        updateButton();
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f));
        }
    }

    @Override
    public void tick() {
        if (!this.whale.isAlive() || this.minecraft == null || this.minecraft.player == null
                || this.minecraft.player.getVehicle() != this.whale) {
            this.onClose();
            return;
        }
        if (this.voyaging && !this.whale.isVoyaging()) {
            this.voyaging = false;
            this.activeRoute = List.of();
        }
        updateButton();
    }

    private void updateButton() {
        if (this.actionButton == null) return;
        if (this.voyaging) {
            this.actionButton.setMessage(Component.translatable("ow.whale.voyage.stop"));
            this.actionButton.active = true;
            return;
        }
        this.actionButton.setMessage(Component.translatable("ow.whale.voyage.depart"));
        this.actionButton.active = this.hasSelection && this.plan != null && this.plan.ok()
                && OWAttackLogic.whaleVoyageCooldownMs(this.whale) <= 0L && this.whale.canUseUltimate();
    }

    private void onAction() {
        if (this.voyaging) {
            PacketDistributor.sendToServer(new WhaleVoyagePacket(this.whale.getId(), WhaleVoyagePacket.ACTION_CANCEL));
            this.onClose();
            return;
        }
        if (!this.hasSelection || this.plan == null || !this.plan.ok()) return;
        if (OWAttackLogic.launchWhaleVoyage(this.whale, Mth.floor(this.selectedX), Mth.floor(this.selectedZ))) this.onClose();
    }

    private ResourceLocation tileTexture(int bx, int bz, boolean wantHigh, int[] budget) {
        MapTile tile = this.tiles[bz * BLOCKS + bx];
        if (tile == null) {
            tile = new MapTile();
            this.tiles[bz * BLOCKS + bx] = tile;
        }
        tile.used = this.frame;
        if (wantHigh) {
            if (tile.high != null && !tile.highDirty) return tile.highId;
            if (budget[0] > 0) {
                budget[0]--;
                if (tile.high == null) {
                    evictHigh();
                    tile.high = new DynamicTexture(BLOCK * PIXELS_PER_CELL, BLOCK * PIXELS_PER_CELL, false);
                    tile.highId = Minecraft.getInstance().getTextureManager().register("ow_whale_chart_high", tile.high);
                    this.highCount++;
                }
                paintHigh(tile.high.getPixels(), bx, bz);
                tile.high.upload();
                tile.highDirty = false;
                return tile.highId;
            }
            if (tile.high != null) return tile.highId;
        }
        if (tile.low != null && !tile.lowDirty) return tile.lowId;
        if (budget[1] > 0 || tile.low == null) {
            budget[1]--;
            if (tile.low == null) {
                tile.low = new DynamicTexture(BLOCK, BLOCK, false);
                tile.lowId = Minecraft.getInstance().getTextureManager().register("ow_whale_chart_low", tile.low);
            }
            paintLow(tile.low.getPixels(), bx, bz);
            tile.low.upload();
            tile.lowDirty = false;
        }
        return tile.lowId;
    }

    private void evictHigh() {
        if (this.highCount < HIGH_LIMIT) return;
        MapTile oldest = null;
        for (MapTile tile : this.tiles) {
            if (tile != null && tile.high != null && tile.used < this.frame && (oldest == null || tile.used < oldest.used)) oldest = tile;
        }
        if (oldest == null) return;
        Minecraft.getInstance().getTextureManager().release(oldest.highId);
        oldest.high = null;
        oldest.highId = null;
        oldest.highDirty = true;
        this.highCount--;
    }

    private void releaseTiles() {
        Minecraft mc = Minecraft.getInstance();
        for (int k = 0; k < this.tiles.length; k++) {
            MapTile tile = this.tiles[k];
            if (tile == null) continue;
            if (tile.lowId != null) mc.getTextureManager().release(tile.lowId);
            if (tile.highId != null) mc.getTextureManager().release(tile.highId);
            this.tiles[k] = null;
        }
        this.highCount = 0;
    }

    private void paintHigh(NativeImage image, int bx, int bz) {
        int size = BLOCK * PIXELS_PER_CELL;
        int span = size + 2;
        int baseX = bx * size - 1;
        int baseY = bz * size - 1;
        byte[] types = new byte[span * span];
        int last = WhaleVoyageChart.SIZE - 1;
        for (int y = 0; y < span; y++) {
            for (int x = 0; x < span; x++) {
                int px = baseX + x;
                int py = baseY + y;
                double jitterX = (hash(px, py, 17) - 0.5) * 0.9;
                double jitterZ = (hash(px, py, 53) - 0.5) * 0.9;
                int i = Mth.clamp(Mth.floor((px + 0.5) / PIXELS_PER_CELL + jitterX), 0, last);
                int j = Mth.clamp(Mth.floor((py + 0.5) / PIXELS_PER_CELL + jitterZ), 0, last);
                types[y * span + x] = this.chart.type(i, j);
            }
        }
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int index = (y + 1) * span + x + 1;
                byte type = types[index];
                boolean water = WhaleVoyageChart.isWater(type);
                boolean edge = type != WhaleVoyageChart.UNKNOWN
                        && (differs(types[index + 1], water) || differs(types[index - 1], water)
                        || differs(types[index + span], water) || differs(types[index - span], water));
                image.setPixelRGBA(x, y, shade(type, water, edge, baseX + 1 + x, baseY + 1 + y));
            }
        }
    }

    private void paintLow(NativeImage image, int bx, int bz) {
        for (int y = 0; y < BLOCK; y++) {
            for (int x = 0; x < BLOCK; x++) {
                int i = bx * BLOCK + x;
                int j = bz * BLOCK + y;
                byte type = this.chart.type(Math.min(i, WhaleVoyageChart.SIZE - 1), Math.min(j, WhaleVoyageChart.SIZE - 1));
                boolean water = WhaleVoyageChart.isWater(type);
                boolean edge = type != WhaleVoyageChart.UNKNOWN
                        && (differs(this.chart.type(i + 1, j), water) || differs(this.chart.type(i - 1, j), water)
                        || differs(this.chart.type(i, j + 1), water) || differs(this.chart.type(i, j - 1), water));
                image.setPixelRGBA(x, y, shade(type, water, edge, i * 2, j * 2));
            }
        }
    }

    private static boolean differs(byte type, boolean water) {
        return type != WhaleVoyageChart.UNKNOWN && WhaleVoyageChart.isWater(type) != water;
    }

    private static int shade(byte type, boolean water, boolean edge, int px, int py) {
        int rgb = TERRAIN_COLORS[Mth.clamp(type, 0, TERRAIN_COLORS.length - 1)];
        float shade;
        if (type == WhaleVoyageChart.UNKNOWN) {
            shade = ((px / 2 + py / 2) & 1) == 0 ? 0.92f : 1f;
        } else if (water) {
            shade = ((px / 2 + py / 2) & 1) == 0 ? 0.9f : 0.97f;
            if (edge) {
                rgb = 0xC8DEFF;
                shade = 1f;
            }
        } else {
            shade = 0.84f + 0.16f * (float) hash(px / 2, py / 2, 91);
            if (edge) shade = 0.58f;
        }
        int r = Mth.clamp((int) (((rgb >> 16) & 255) * shade), 0, 255);
        int g = Mth.clamp((int) (((rgb >> 8) & 255) * shade), 0, 255);
        int b = Mth.clamp((int) ((rgb & 255) * shade), 0, 255);
        return 0xFF000000 | (b << 16) | (g << 8) | r;
    }

    private static double hash(int x, int y, int salt) {
        int h = x * 374761393 + y * 668265263 + salt * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFF) / 65535.0;
    }

    @Override
    public void removed() {
        releaseTiles();
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        drawPanel(g, this.left, this.top, PANEL_WIDTH, PANEL_HEIGHT);
        g.drawString(this.font, this.title, this.left + 8, this.top + 7, LABEL, false);

        int portraitX = this.left + 8;
        int portraitY = this.top + 19;
        drawInset(g, portraitX, portraitY, SIDE_WIDTH, 74, 0xFF2B3F66);
        g.fillGradient(portraitX, portraitY + 40, portraitX + SIDE_WIDTH, portraitY + 74, 0x00000000, 0x80102850);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, portraitX, portraitY, portraitX + SIDE_WIDTH, portraitY + 74,
                9, 0.0625f, mouseX, mouseY, this.whale);

        drawInfo(g, this.left + 8, this.top + 98);

        drawInset(g, this.mapX - 1, this.mapY - 1, this.mapWidth + 2, this.mapHeight + 2, 0xFF1B2433);
        drawMap(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (insideMap(mouseX, mouseY) && !this.dragging) {
            double wx = screenToWorldX(mouseX);
            double wz = screenToWorldZ(mouseY);
            byte type = this.chart.typeAt(wx, wz);
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("ow.whale.terrain." + type).withStyle(
                    WhaleVoyageChart.isNavigable(type) ? ChatFormatting.AQUA : ChatFormatting.GRAY));
            lines.add(Component.literal("X " + Mth.floor(wx) + "   Z " + Mth.floor(wz)).withStyle(ChatFormatting.DARK_GRAY));
            g.renderComponentTooltip(this.font, lines, mouseX, mouseY);
        }
    }

    private void drawInfo(GuiGraphics g, int x, int y) {
        List<Component> lines = new ArrayList<>();
        int statusColor = LABEL;
        Component status = null;
        if (this.voyaging) {
            lines.add(Component.translatable("ow.whale.voyage.underway", (int) Math.round(this.whale.voyageRemaining())));
            lines.add(Component.literal("X " + this.voyageTargetX + "  Z " + this.voyageTargetZ));
            if (this.whale.isVoyageDanger()) {
                status = Component.translatable("ow.whale.voyage.danger");
                statusColor = BAD;
            }
        } else if (this.hasSelection && this.plan != null && this.plan.ok()) {
            lines.add(Component.literal("X " + Mth.floor(this.selectedX) + "  Z " + Mth.floor(this.selectedZ)));
            lines.add(Component.translatable("ow.whale.voyage.distance", (int) Math.round(this.plan.length())));
            long cooldown = OWAttackLogic.whaleVoyageCooldownMs(this.whale);
            if (cooldown > 0L) {
                status = Component.translatable("ow.whale.voyage.cooldown", (cooldown + 999L) / 1000L);
                statusColor = BAD;
            } else if (!this.whale.isInWater()) {
                status = Component.translatable("ow.whale.voyage.fail.dry");
                statusColor = BAD;
            } else {
                status = Component.translatable("ow.whale.voyage.ready");
                statusColor = GOOD;
            }
        } else if (this.hasSelection && this.plan != null && this.sounding) {
            lines.add(Component.literal("X " + Mth.floor(this.selectedX) + "  Z " + Mth.floor(this.selectedZ)));
        } else if (this.hasSelection && this.plan != null) {
            status = Component.translatable(failureKey(this.plan.failure()));
            statusColor = BAD;
        } else {
            status = Component.translatable("ow.whale.voyage.hint");
        }
        if (this.sounding && !this.voyaging) {
            String dots = ".".repeat(1 + (int) (Util.getMillis() / 400L % 3L));
            lines.add(0, Component.translatable("ow.whale.voyage.sounding", dots).withStyle(ChatFormatting.DARK_AQUA));
            if (lines.size() == 1) lines.add(Component.empty());
        }
        int lineY = y;
        for (Component line : lines) {
            g.drawString(this.font, line, x, lineY, LABEL, false);
            lineY += 10;
        }
        if (this.voyaging) {
            int barY = lineY + 1;
            g.fill(x, barY, x + SIDE_WIDTH, barY + 4, 0xFF373737);
            g.fill(x + 1, barY + 1, x + 1 + (int) ((SIDE_WIDTH - 2) * this.whale.voyageProgress()), barY + 3, 0xFF4FC3F7);
            lineY += 7;
        }
        if (status != null) {
            for (FormattedCharSequence part : this.font.split(status, SIDE_WIDTH)) {
                if (lineY > this.top + PANEL_HEIGHT - 64) break;
                g.drawString(this.font, part, x, lineY, statusColor, false);
                lineY += 9;
            }
        }
    }

    private static String failureKey(WhaleVoyageChart.Failure failure) {
        return switch (failure) {
            case LAND -> "ow.whale.voyage.fail.land";
            case TOO_CLOSE -> "ow.whale.voyage.fail.close";
            case OUT_OF_RANGE -> "ow.whale.voyage.fail.range";
            default -> "ow.whale.voyage.fail.route";
        };
    }

    private void drawMap(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.enableScissor(this.mapX, this.mapY, this.mapX + this.mapWidth, this.mapY + this.mapHeight);
        drawTiles(g);

        if (insideMap(mouseX, mouseY) && this.zoom * WhaleVoyageChart.CELL >= 6) {
            int i = this.chart.cellOf(screenToWorldX(mouseX), true);
            int j = this.chart.cellOf(screenToWorldZ(mouseY), false);
            int x0 = (int) Math.round(worldToScreenX(this.chart.originX + i * WhaleVoyageChart.CELL));
            int y0 = (int) Math.round(worldToScreenZ(this.chart.originZ + j * WhaleVoyageChart.CELL));
            int size = (int) Math.round(this.zoom * WhaleVoyageChart.CELL);
            g.renderOutline(x0, y0, size, size, 0x90FFFFFF);
        }

        double whaleX = Mth.lerp(partialTick, this.whale.xo, this.whale.getX());
        double whaleZ = Mth.lerp(partialTick, this.whale.zo, this.whale.getZ());
        long time = System.currentTimeMillis();

        if (this.voyaging) {
            drawRoute(g, whaleX, whaleZ, this.activeRoute, 0xFF7FFFE0, time);
            drawCross(g, worldToScreenX(this.voyageTargetX + 0.5), worldToScreenZ(this.voyageTargetZ + 0.5), time);
        } else if (this.hasSelection) {
            if (this.plan != null && this.plan.ok()) drawRoute(g, whaleX, whaleZ, this.plan.points(), 0xFFFFE08A, time);
            drawCross(g, worldToScreenX(this.selectedX), worldToScreenZ(this.selectedZ), time);
        }

        int headX = (int) Math.round(worldToScreenX(whaleX));
        int headY = (int) Math.round(worldToScreenZ(whaleZ));
        float yaw = this.whale.getViewYRot(partialTick) * Mth.DEG_TO_RAD;
        for (int k = 1; k <= 3; k++) {
            int ax = headX + Math.round(-Mth.sin(yaw) * (6 + k * 2));
            int ay = headY + Math.round(Mth.cos(yaw) * (6 + k * 2));
            int dot = 4 - k;
            g.fill(ax - dot / 2 - 1, ay - dot / 2 - 1, ax + (dot + 1) / 2 + 1, ay + (dot + 1) / 2 + 1, 0xFF1A1A1A);
            g.fill(ax - dot / 2, ay - dot / 2, ax + (dot + 1) / 2, ay + (dot + 1) / 2, 0xFFFFFFFF);
        }
        g.fill(headX - 6, headY - 6, headX + 6, headY + 6, 0xFF1A1A1A);
        g.fill(headX - 5, headY - 5, headX + 5, headY + 5, 0xFFFFFFFF);
        if (this.minecraft != null && this.minecraft.player != null) {
            PlayerFaceRenderer.draw(g, this.minecraft.player.getSkin(), headX - 4, headY - 4, 8);
        }

        int compassX = this.mapX + this.mapWidth - 12;
        int compassY = this.mapY + 6;
        g.fill(compassX - 6, compassY - 3, compassX + 7, compassY + 12, 0xA0000000);
        g.drawCenteredString(this.font, "N", compassX + 1, compassY + 2, 0xFFFF5555);
        g.fill(compassX, compassY - 2, compassX + 2, compassY, 0xFFFF5555);

        drawScaleBar(g);
        g.disableScissor();
    }

    private void drawTiles(GuiGraphics g) {
        this.frame++;
        double cellPixels = this.zoom * WhaleVoyageChart.CELL;
        double blockWorld = BLOCK * WhaleVoyageChart.CELL;
        int fromX = Mth.clamp(Mth.floor((screenToWorldX(this.mapX) - this.chart.originX) / blockWorld), 0, BLOCKS - 1);
        int toX = Mth.clamp(Mth.floor((screenToWorldX(this.mapX + this.mapWidth) - this.chart.originX) / blockWorld), 0, BLOCKS - 1);
        int fromZ = Mth.clamp(Mth.floor((screenToWorldZ(this.mapY) - this.chart.originZ) / blockWorld), 0, BLOCKS - 1);
        int toZ = Mth.clamp(Mth.floor((screenToWorldZ(this.mapY + this.mapHeight) - this.chart.originZ) / blockWorld), 0, BLOCKS - 1);
        boolean wantHigh = cellPixels >= HIGH_CELL_PIXELS;
        int[] budget = {HIGH_BUDGET, LOW_BUDGET};
        double focusX = (fromX + toX) / 2.0;
        double focusZ = (fromZ + toZ) / 2.0;
        List<int[]> order = new ArrayList<>();
        for (int bz = fromZ; bz <= toZ; bz++) for (int bx = fromX; bx <= toX; bx++) order.add(new int[]{bx, bz});
        order.sort((a, b) -> Double.compare(Math.hypot(a[0] - focusX, a[1] - focusZ), Math.hypot(b[0] - focusX, b[1] - focusZ)));
        for (int[] block : order) {
            int bx = block[0];
            int bz = block[1];
            ResourceLocation texture = tileTexture(bx, bz, wantHigh, budget);
            if (texture == null) continue;
            MapTile tile = this.tiles[bz * BLOCKS + bx];
            boolean high = texture.equals(tile.highId);
            int ppc = high ? PIXELS_PER_CELL : 1;
            int cellsX = Math.min(BLOCK, WhaleVoyageChart.SIZE - bx * BLOCK);
            int cellsZ = Math.min(BLOCK, WhaleVoyageChart.SIZE - bz * BLOCK);
            float scale = (float) (cellPixels / ppc);
            g.pose().pushPose();
            g.pose().translate((float) worldToScreenX(this.chart.originX + bx * blockWorld), (float) worldToScreenZ(this.chart.originZ + bz * blockWorld), 0f);
            g.pose().scale(scale, scale, 1f);
            g.blit(texture, 0, 0, 0f, 0f, cellsX * ppc, cellsZ * ppc, BLOCK * ppc, BLOCK * ppc);
            g.pose().popPose();
        }
    }

    private void drawScaleBar(GuiGraphics g) {
        int[] options = {25, 50, 100, 200, 500, 1000, 2000, 5000};
        int blocks = options[options.length - 1];
        for (int option : options) {
            if (option * this.zoom >= 28) {
                blocks = option;
                break;
            }
        }
        int length = (int) Math.round(blocks * this.zoom);
        int x = this.mapX + 6;
        int y = this.mapY + this.mapHeight - 8;
        g.fill(x - 2, y - 11, x + Math.max(length, this.font.width(blocks + " m")) + 3, y + 4, 0xA0000000);
        g.fill(x, y, x + length, y + 2, 0xFFFFFFFF);
        g.fill(x, y - 3, x + 1, y + 2, 0xFFFFFFFF);
        g.fill(x + length - 1, y - 3, x + length, y + 2, 0xFFFFFFFF);
        g.drawString(this.font, Component.translatable("ow.whale.voyage.scale", blocks), x, y - 10, 0xFFFFFFFF, false);
    }

    private void drawRoute(GuiGraphics g, double fromX, double fromZ, List<WhaleVoyageChart.Point> points, int color, long time) {
        double spacing = 7.0;
        double phase = (time % 700L) / 700.0 * spacing;
        double carried = phase;
        double ax = worldToScreenX(fromX);
        double ay = worldToScreenZ(fromZ);
        for (WhaleVoyageChart.Point point : points) {
            double bx = worldToScreenX(point.x());
            double by = worldToScreenZ(point.z());
            double length = Math.hypot(bx - ax, by - ay);
            double t = carried;
            while (t < length) {
                int x = (int) Math.round(ax + (bx - ax) * t / length);
                int y = (int) Math.round(ay + (by - ay) * t / length);
                g.fill(x - 2, y - 2, x + 2, y + 2, 0xFF1A1A1A);
                g.fill(x - 1, y - 1, x + 1, y + 1, color);
                t += spacing;
            }
            carried = t - length;
            ax = bx;
            ay = by;
        }
    }

    private void drawCross(GuiGraphics g, double sx, double sy, long time) {
        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        int pulse = (int) (2 + 2 * Math.sin(time / 180.0));
        g.renderOutline(x - 7 - pulse, y - 7 - pulse, 15 + pulse * 2, 15 + pulse * 2, 0x80FF4040);
        for (int k = -3; k <= 3; k++) {
            g.fill(x + k * 2 - 2, y + k * 2 - 2, x + k * 2 + 2, y + k * 2 + 2, 0xFF2A0A0A);
            g.fill(x + k * 2 - 2, y - k * 2 - 2, x + k * 2 + 2, y - k * 2 + 2, 0xFF2A0A0A);
        }
        for (int k = -3; k <= 3; k++) {
            g.fill(x + k * 2 - 1, y + k * 2 - 1, x + k * 2 + 1, y + k * 2 + 1, 0xFFE02828);
            g.fill(x + k * 2 - 1, y - k * 2 - 1, x + k * 2 + 1, y - k * 2 + 1, 0xFFE02828);
        }
    }

    private static void drawPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 1, y, x + w - 1, y + h, 0xFF000000);
        g.fill(x, y + 1, x + w, y + h - 1, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
        g.fill(x + 1, y + 1, x + w - 3, y + 3, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 3, y + h - 3, 0xFFFFFFFF);
        g.fill(x + 3, y + h - 3, x + w - 1, y + h - 1, 0xFF555555);
        g.fill(x + w - 3, y + 3, x + w - 1, y + h - 1, 0xFF555555);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0xFFC6C6C6);
    }

    private static void drawInset(GuiGraphics g, int x, int y, int w, int h, int inside) {
        g.fill(x - 1, y - 1, x + w, y, 0xFF373737);
        g.fill(x - 1, y - 1, x, y + h, 0xFF373737);
        g.fill(x, y + h, x + w + 1, y + h + 1, 0xFFFFFFFF);
        g.fill(x + w, y, x + w + 1, y + h + 1, 0xFFFFFFFF);
        g.fill(x, y, x + w, y + h, inside);
    }

    private boolean insideMap(double mouseX, double mouseY) {
        return mouseX >= this.mapX && mouseY >= this.mapY && mouseX < this.mapX + this.mapWidth && mouseY < this.mapY + this.mapHeight;
    }

    private double worldToScreenX(double x) {
        return this.mapX + this.mapWidth / 2.0 + (x - this.centerX) * this.zoom;
    }

    private double worldToScreenZ(double z) {
        return this.mapY + this.mapHeight / 2.0 + (z - this.centerZ) * this.zoom;
    }

    private double screenToWorldX(double x) {
        return this.centerX + (x - this.mapX - this.mapWidth / 2.0) / this.zoom;
    }

    private double screenToWorldZ(double y) {
        return this.centerZ + (y - this.mapY - this.mapHeight / 2.0) / this.zoom;
    }

    private void clampView() {
        double minZoom = Math.min(this.mapWidth, this.mapHeight) / WORLD_SIZE;
        if (this.mapWidth > 0) this.zoom = Mth.clamp(this.zoom, minZoom, MAX_ZOOM);
        double halfW = this.mapWidth / 2.0 / this.zoom;
        double halfH = this.mapHeight / 2.0 / this.zoom;
        double minX = this.chart.originX;
        double minZ = this.chart.originZ;
        this.centerX = halfW * 2 >= WORLD_SIZE ? minX + WORLD_SIZE / 2 : Mth.clamp(this.centerX, minX + halfW, minX + WORLD_SIZE - halfW);
        this.centerZ = halfH * 2 >= WORLD_SIZE ? minZ + WORLD_SIZE / 2 : Mth.clamp(this.centerZ, minZ + halfH, minZ + WORLD_SIZE - halfH);
    }

    private void select(double x, double z, boolean feedback) {
        this.selectedX = Mth.clamp(x, this.chart.originX + 0.5, this.chart.originX + WORLD_SIZE - 0.5);
        this.selectedZ = Mth.clamp(z, this.chart.originZ + 0.5, this.chart.originZ + WORLD_SIZE - 0.5);
        this.hasSelection = true;
        this.plan = this.chart.planOn(this.whale.level(), this.whale.getX(), this.whale.getZ(), this.selectedX, this.selectedZ);
        updateButton();
        if (feedback && this.minecraft != null && (this.plan.ok() || !this.sounding)) {
            this.minecraft.getSoundManager().play(this.plan.ok()
                    ? SimpleSoundInstance.forUI(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0f)
                    : SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS, 0.6f));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (insideMap(mouseX, mouseY)) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.dragging = true;
                this.dragTravel = 0;
                return true;
            }
            if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && !this.voyaging) {
                this.hasSelection = false;
                this.plan = null;
                updateButton();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.centerX -= dragX / this.zoom;
            this.centerZ -= dragY / this.zoom;
            this.dragTravel += Math.abs(dragX) + Math.abs(dragY);
            clampView();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.dragging && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.dragging = false;
            if (this.dragTravel < 4 && insideMap(mouseX, mouseY) && !this.voyaging) {
                select(screenToWorldX(mouseX), screenToWorldZ(mouseY), true);
            }
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (insideMap(mouseX, mouseY) && scrollY != 0) {
            double anchorX = screenToWorldX(mouseX);
            double anchorZ = screenToWorldZ(mouseY);
            this.zoom *= scrollY > 0 ? 1.25 : 0.8;
            clampView();
            this.centerX = anchorX - (mouseX - this.mapX - this.mapWidth / 2.0) / this.zoom;
            this.centerZ = anchorZ - (mouseY - this.mapY - this.mapHeight / 2.0) / this.zoom;
            clampView();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (OWAttacksHandler.OW_ATTACK_1.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && this.actionButton != null && this.actionButton.active) {
            onAction();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
