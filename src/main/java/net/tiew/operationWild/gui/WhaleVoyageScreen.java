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
    private static final int TEXTURE_SIZE = WhaleVoyageChart.SIZE * PIXELS_PER_CELL;
    private static final double WORLD_SIZE = WhaleVoyageChart.SIZE * WhaleVoyageChart.CELL;
    private static final double MAX_ZOOM = 1.6;
    private static final double DEFAULT_VIEW_BLOCKS = 640.0;
    private static final int LABEL = 0xFF404040;
    private static final int BAD = 0xFFB02020;
    private static final int GOOD = 0xFF1F6F2A;
    private static final int[] TERRAIN_COLORS = {
            0x7FB238, 0x2F7A1E, 0x3F6E2A, 0xE8D99A, 0x8A8A8A, 0xF4F8FF, 0x7FA8F0, 0x3F5FE0, 0x2A3DA8, 0x9FB8F0, 0xD6E8FF, 0xA9C8EC
    };

    private final WhaleEntity whale;
    private boolean sounding;
    private WhaleVoyageChart chart;
    private boolean voyaging;
    private int voyageTargetX;
    private int voyageTargetZ;
    private List<WhaleVoyageChart.Point> activeRoute = List.of();
    private DynamicTexture texture;
    private ResourceLocation textureLocation;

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

    public WhaleVoyageScreen(WhaleEntity whale, WhaleChartPacket packet) {
        super(Component.translatable("ow.whale.voyage.title"));
        this.whale = whale;
        apply(packet);
        this.centerX = whale.getX();
        this.centerZ = whale.getZ();
        this.zoom = -1;
    }

    public WhaleEntity whale() {
        return this.whale;
    }

    public void refresh(WhaleChartPacket packet) {
        boolean wasSounding = this.sounding;
        apply(packet);
        if (this.hasSelection && !this.voyaging) select(this.selectedX, this.selectedZ, wasSounding && !this.sounding);
    }

    private void apply(WhaleChartPacket packet) {
        this.chart = new WhaleVoyageChart(packet.originX(), packet.originZ(), packet.cells());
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
        rebuildTexture();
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
        int packed = WhaleEntity.packVoyageTarget(Mth.floor(this.selectedX) - this.chart.originX, Mth.floor(this.selectedZ) - this.chart.originZ);
        if (OWAttackLogic.launchWhaleVoyage(this.whale, packed)) this.onClose();
    }

    private void rebuildTexture() {
        Minecraft mc = Minecraft.getInstance();
        NativeImage image = new NativeImage(TEXTURE_SIZE, TEXTURE_SIZE, false);
        byte[] types = new byte[TEXTURE_SIZE * TEXTURE_SIZE];
        for (int py = 0; py < TEXTURE_SIZE; py++) {
            for (int px = 0; px < TEXTURE_SIZE; px++) {
                double jitterX = (hash(px, py, 17) - 0.5) * 0.9;
                double jitterZ = (hash(px, py, 53) - 0.5) * 0.9;
                int i = Mth.floor((px + 0.5) / PIXELS_PER_CELL + jitterX);
                int j = Mth.floor((py + 0.5) / PIXELS_PER_CELL + jitterZ);
                i = Mth.clamp(i, 0, WhaleVoyageChart.SIZE - 1);
                j = Mth.clamp(j, 0, WhaleVoyageChart.SIZE - 1);
                types[py * TEXTURE_SIZE + px] = this.chart.type(i, j);
            }
        }
        for (int py = 0; py < TEXTURE_SIZE; py++) {
            for (int px = 0; px < TEXTURE_SIZE; px++) {
                byte type = types[py * TEXTURE_SIZE + px];
                boolean water = WhaleVoyageChart.isWater(type);
                boolean edge = false;
                for (int k = 0; k < 4 && !edge; k++) {
                    int nx = px + (k == 0 ? 1 : k == 1 ? -1 : 0);
                    int ny = py + (k == 2 ? 1 : k == 3 ? -1 : 0);
                    if (nx < 0 || ny < 0 || nx >= TEXTURE_SIZE || ny >= TEXTURE_SIZE) continue;
                    edge = WhaleVoyageChart.isWater(types[ny * TEXTURE_SIZE + nx]) != water;
                }
                int rgb = TERRAIN_COLORS[Mth.clamp(type, 0, TERRAIN_COLORS.length - 1)];
                float shade;
                if (water) {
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
                image.setPixelRGBA(px, py, 0xFF000000 | (b << 16) | (g << 8) | r);
            }
        }
        if (this.textureLocation != null) mc.getTextureManager().release(this.textureLocation);
        this.texture = new DynamicTexture(image);
        this.textureLocation = mc.getTextureManager().register("ow_whale_chart", this.texture);
    }

    private static double hash(int x, int y, int salt) {
        int h = x * 374761393 + y * 668265263 + salt * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFF) / 65535.0;
    }

    @Override
    public void removed() {
        if (this.textureLocation != null && this.minecraft != null) {
            this.minecraft.getTextureManager().release(this.textureLocation);
            this.textureLocation = null;
        }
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
        if (this.textureLocation != null) {
            float texScale = (float) (this.zoom * WhaleVoyageChart.CELL / PIXELS_PER_CELL);
            g.pose().pushPose();
            g.pose().translate((float) worldToScreenX(this.chart.originX), (float) worldToScreenZ(this.chart.originZ), 0f);
            g.pose().scale(texScale, texScale, 1f);
            g.blit(this.textureLocation, 0, 0, 0f, 0f, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
            g.pose().popPose();
        }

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

    private void drawScaleBar(GuiGraphics g) {
        int[] options = {25, 50, 100, 200, 500};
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
