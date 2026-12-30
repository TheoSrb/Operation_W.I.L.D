package net.tiew.operationWild.screen.manuscript;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWReputation;
import net.tiew.operationWild.entity.client.model.BoaModel;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.client.model.CrocodileModel;
import net.tiew.operationWild.entity.client.render.OWEntityRenderer;
import net.tiew.operationWild.gui.OWEntityHud;
import net.tiew.operationWild.networking.ClientCoinData;
import net.tiew.operationWild.screen.quests.OWPreviewFrame;
import net.tiew.operationWild.screen.tribe.OWBannerRenderer;
import net.tiew.operationWild.team.OWBannerLook;
import net.tiew.operationWild.team.OWTeamBannerShape;
import net.tiew.operationWild.team.OWTeamMosaicPattern;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public final class OWManuscriptCanvas {

    public static final int WIDTH = 480;
    public static final int HEIGHT = 270;
    public static final int MARGIN_TOP = 10;

    static final int VIEW_W = 168;
    static final int VIEW_H = 93;
    private static final int VIEW_COLUMNS = 4;
    private static final int VIEW_ROWS = 4;
    static final int THUMB_W = 56;
    private static final int THUMB_H = 31;
    private static final int THUMB_COLUMNS = 12;
    private static final int VEILED = 0xFF17120E;
    private static final ResourceLocation BIOMES = texture("gui/manuscript/biomes.png");

    public static final int INK = 0xFF3C1109;
    public static final int INK_SOFT = 0xFF7A5236;
    public static final int INK_FADED = 0xFFA2946C;
    public static final int INK_GREEN = 0xFF337F37;
    public static final int INK_RED = 0xFF9C2F1C;

    private static final int PAPER_EDGE = 0xFFC7AC82;
    private static final int PAPER_FILL = 0xFFD9C9A1;
    private static final int HOVER_EDGE = 0xFFEDD497;
    private static final int HOVER_FILL = 0xFFD1A565;
    private static final int BEVEL_LIGHT = 0x50FFF6DC;
    private static final int BEVEL_DARK = 0x307A5A30;
    private static final int CELL_EDGE = 0xFFDACAA2;
    private static final int CELL_FILL = 0xFFF6F2D8;

    private static final int SHEET = 128;
    private static final int CROSS = 7;
    private static final float HEAD_NATIVE = 24.0F;
    private static final int BAR_W = 71;
    private static final int BAR_H = 5;
    private static final int BAR_FULL_V = 40;
    private static final int BAR_EMPTY_V = 46;
    private static final int BAR_CAP = 1;
    private static final int BAR_SEGMENT = 10;
    private static final float SILHOUETTE = 0.05F;
    private static final float TILT = 8.0F;
    private static final float FIGURE_DEPTH = 120.0F;
    private static final float OVERLAY_DEPTH = 360.0F;

    private static final ResourceLocation SPRITES = texture("gui/manuscript/sprites.png");
    private static final ResourceLocation MOB_ICONS = texture("gui/mob_types.png");
    private static final ResourceLocation JOURNAL_BUTTONS = texture("gui/mob_page/misc/ow_entity_journal_button.png");
    private static final ResourceLocation TAMING_ICON = texture("gui/mob_page/misc/ow_entity_journal_interface_taming_experience_gui.png");
    private static final ResourceLocation INVENTORY_ICONS = texture("gui/ow_inventory_gui.png");
    private static final ResourceLocation STORY_ICONS = texture("gui/story_quests/icons.png");
    private static final ResourceLocation TEAM_SPRITES = texture("gui/ow_teams_sprites.png");
    private static final ResourceLocation TEAM_INTERFACE = texture("gui/ow_teams_interface.png");
    private static final ResourceLocation COIN = texture("misc/coin_4.png");
    private static final float PARAGRAPH_LINE = 10.5F;
    private static final float DIMMED = 0.45F;

    private final GuiGraphics graphics;
    private final Font font;
    private final float small;
    private final float pixels;
    public final double mouseX;
    public final double mouseY;
    private @Nullable List<Component> tooltip;
    private ItemStack tooltipStack = ItemStack.EMPTY;

    OWManuscriptCanvas(GuiGraphics graphics, Font font, float pixels, double mouseX, double mouseY) {
        this.graphics = graphics;
        this.font = font;
        this.pixels = pixels;
        this.small = pixels >= 3.0F ? Mth.floor(0.75F * pixels) / pixels : 0.75F;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/" + path);
    }

    public GuiGraphics graphics() {
        return graphics;
    }

    public boolean over(double x, double y, double w, double h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    public void tooltip(Component... lines) {
        tooltip = List.of(lines);
    }

    public void tooltip(List<Component> lines) {
        tooltip = lines;
    }

    public void tooltip(ItemStack stack, List<Component> extra) {
        List<Component> lines = new java.util.ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), stack).subList(0, 1));
        lines.addAll(extra);
        tooltip = lines;
        tooltipStack = stack;
    }

    void renderTooltip(int x, int y) {
        if (tooltip == null) return;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, OVERLAY_DEPTH);
        graphics.renderComponentTooltip(font, tooltip, x, y, tooltipStack);
        graphics.pose().popPose();
    }

    private void text(Component text, float x, float y, float scale, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    public void title(Component text, float centerX, float y, float maxWidth, int color) {
        float scale = Math.min(1.0F, maxWidth / Math.max(1, font.width(text)));
        text(text, centerX - font.width(text) * scale / 2.0F, y + (1.0F - scale) * 4.0F, scale, color);
    }

    public void label(Component text, float x, float y, float maxWidth, int color) {
        float scale = Math.min(small, maxWidth / Math.max(1, font.width(text)));
        text(text, x, y + (small - scale) * 4.0F, scale, color);
    }

    public void labelCentered(Component text, float centerX, float y, float maxWidth, int color) {
        float scale = Math.min(small, maxWidth / Math.max(1, font.width(text)));
        text(text, centerX - font.width(text) * scale / 2.0F, y + (small - scale) * 4.0F, scale, color);
    }

    public void labelRight(Component text, float right, float y, int color) {
        text(text, right - labelWidth(text), y, small, color);
    }

    public float labelWidth(Component text) {
        return font.width(text) * small;
    }

    public void button(int x, int y, int w, int h, boolean highlighted) {
        graphics.fill(x, y, x + w, y + h, highlighted ? HOVER_EDGE : PAPER_EDGE);
        graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, highlighted ? HOVER_FILL : PAPER_FILL);
        graphics.fill(x + 2, y + 2, x + w - 2, y + 4, BEVEL_LIGHT);
        graphics.fill(x + 2, y + h - 4, x + w - 2, y + h - 2, BEVEL_DARK);
    }

    public void press(Component text, int x, int y, int w, int h, boolean active, boolean hovered) {
        button(x, y, w, h, hovered);
        labelCentered(text, x + w / 2.0F, y + (h - 6) / 2.0F, w - 8, active ? INK : INK_FADED);
    }

    public int paragraph(Component text, float x, float y, float width, int color, boolean centered) {
        List<FormattedCharSequence> lines = font.split(text, (int) (width / small));
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(small, small, 1.0F);
        for (int i = 0; i < lines.size(); i++) {
            float indent = centered ? (width / small - font.width(lines.get(i))) / 2.0F : 0.0F;
            graphics.drawString(font, lines.get(i), indent, i * PARAGRAPH_LINE, color, false);
        }
        graphics.pose().popPose();
        return Mth.ceil(lines.size() * PARAGRAPH_LINE * small);
    }

    public List<FormattedCharSequence> lines(Component text, float width) {
        return font.split(text, (int) (width / small));
    }

    public void line(FormattedCharSequence line, float x, float y, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(small, small, 1.0F);
        graphics.drawString(font, line, 0, 0, color, false);
        graphics.pose().popPose();
    }

    public int paragraphHeight(Component text, float width) {
        return Mth.ceil(font.split(text, (int) (width / small)).size() * PARAGRAPH_LINE * small);
    }

    public boolean affords(int price) {
        return ClientCoinData.wildCoins >= price;
    }

    public void price(int price, float centerX, float y) {
        coins(price, centerX, y, affords(price) ? INK_GREEN : INK_RED);
    }

    public void coins(int amount, float centerX, float y, int color) {
        Component text = Component.literal(Integer.toString(amount));
        float x = centerX - (labelWidth(text) + 12.0F) / 2.0F;
        label(text, x, y + 2, 60, color);
        sheet(COIN, 0, 0, 16, 16, 16, x + labelWidth(text) + 7.0F, y + 5, 0.625F);
    }

    public void teamSprite(int u, int v, int w, int h, float centerX, float centerY, float scale) {
        sheet(TEAM_SPRITES, u, v, w, h, 256, centerX, centerY, scale);
    }

    public void teamButton(int u, int v, float centerX, float centerY, float scale) {
        sheet(TEAM_INTERFACE, u, v, 16, 16, 256, centerX, centerY, scale);
    }

    private void sheet(ResourceLocation texture, int u, int v, int w, int h, int size, float centerX, float centerY, float scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(centerX - w * scale / 2.0F, centerY - h * scale / 2.0F, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.blit(texture, 0, 0, u, v, w, h, size, size);
        graphics.pose().popPose();
    }

    public void badge(OWReputation.Badge badge, float centerX, float centerY, float scale, boolean earned) {
        if (!badge.hasSprite()) return;
        if (!earned) graphics.setColor(DIMMED, DIMMED, DIMMED, 1.0F);
        teamSprite(badge.u(), badge.v(), OWReputation.Badge.SPRITE_SIZE, OWReputation.Badge.SPRITE_SIZE, centerX, centerY, scale);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void banner(OWBannerLook look, float centerX, float y, float scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(snap(centerX - OWBannerRenderer.W * scale / 2.0F), snap(y), 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        OWBannerRenderer.render(graphics, 0, 0, OWTeamBannerShape.byId(look.shapeId()), look.primary(), look.secondary(), look.tertiary(),
                look.useTertiary(), OWTeamMosaicPattern.byId(look.patternId()), look.paintOrNull());
        graphics.pose().popPose();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private float snap(float position) {
        return Math.round(position * pixels) / pixels;
    }

    public void face(UUID player, float x, float y, int size) {
        Minecraft minecraft = Minecraft.getInstance();
        PlayerInfo info = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(player);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        PlayerFaceRenderer.draw(graphics, info == null ? DefaultPlayerSkin.get(player) : info.getSkin(), 0, 0, size);
        graphics.pose().popPose();
    }

    public void checkbox(int x, int y, boolean on, boolean hovered) {
        cell(x, y, 12, 12, hovered, false);
        if (on) tick(x + 1, y);
    }

    public void image(ResourceLocation texture, int x, int y, int w, int h, float light) {
        graphics.setColor(light, light, light, 1.0F);
        graphics.blit(texture, x, y, w, h, 0.0F, 0.0F, 1, 1, 1, 1);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void cell(int x, int y, int w, int h, boolean hovered, boolean selected) {
        graphics.fill(x, y, x + w, y + h, selected ? HOVER_FILL : hovered ? PAPER_EDGE : CELL_EDGE);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, selected ? HOVER_EDGE : CELL_FILL);
    }

    public void outline(int x, int y, int w, int h, int color) {
        graphics.renderOutline(x, y, w, h, color);
    }

    public void frame(int x, int y, int w, int h) {
        int c = 10;
        int s = 32;
        sprite(x, y, c, c, 0, 0, c, c);
        sprite(x + w - c, y, c, c, s - c, 0, c, c);
        sprite(x, y + h - c, c, c, 0, s - c, c, c);
        sprite(x + w - c, y + h - c, c, c, s - c, s - c, c, c);
        sprite(x + c, y, w - c * 2, 2, c, 0, s - c * 2, 2);
        sprite(x, y + c, 2, h - c * 2, 0, c, 2, s - c * 2);
        sprite(x + c, y + h - 2, w - c * 2, 2, c, s - 2, s - c * 2, 2);
        sprite(x + w - 2, y + c, 2, h - c * 2, s - 2, c, 2, s - c * 2);
    }

    private void sprite(int x, int y, int w, int h, int u, int v, int uw, int vh) {
        graphics.blit(SPRITES, x, y, w, h, u, v, uw, vh, SHEET, SHEET);
    }

    public void emblem(float centerX, float centerY, int factor) {
        graphics.pose().pushPose();
        graphics.pose().translate(centerX - 8.5F * factor, centerY - 8.0F * factor, 0.0F);
        sprite(0, 0, 17 * factor, 16 * factor, 40, 0, 17, 16);
        graphics.pose().popPose();
    }

    public void question(float centerX, float centerY, float scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(centerX - 5.5F * scale, centerY - 6.5F * scale, OVERLAY_DEPTH);
        graphics.pose().scale(scale, scale, 1.0F);
        sprite(0, 0, 11, 13, 64, 0, 11, 13);
        graphics.pose().popPose();
    }

    public void archetype(OWEntityConfig.Archetypes archetype, int x, int y) {
        int row = archetype == OWEntityConfig.Archetypes.NORMAL ? 3 : archetype.ordinal() % 3;
        graphics.blit(MOB_ICONS, x, y, archetype.ordinal() < 3 ? 0 : 12, row * 12, 12, 12);
    }

    public void lock(int x, int y, int rarityRow) {
        overlay(() -> graphics.blit(MOB_ICONS, x, y, 0, 74 + rarityRow * 14, 12, 14));
    }

    public void tick(int x, int y) {
        overlay(() -> graphics.blit(STORY_ICONS, x, y, 16, 0, 12, 11, 64, 32));
    }

    public void cross(int x, int y) {
        overlay(() -> {
            for (int i = 0; i < CROSS; i++) {
                graphics.fill(x + i, y + i, x + i + 2, y + i + 1, INK_RED);
                graphics.fill(x + CROSS - 1 - i, y + i, x + CROSS + 1 - i, y + i + 1, INK_RED);
            }
        });
    }

    public void tamingIcon(float x, float y) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.blit(TAMING_ICON, 0, 0, 110, 12, 11, 11);
        graphics.pose().popPose();
    }

    public void alert(int x, int y) {
        overlay(() -> graphics.blit(JOURNAL_BUTTONS, x, y, 0, 26, 3, 11));
    }

    public void overlay(Runnable drawing) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, OVERLAY_DEPTH);
        drawing.run();
        graphics.pose().popPose();
    }

    public void bar(int x, int y, int segments, float progress) {
        int width = segments * BAR_SEGMENT + BAR_CAP;
        strip(x, y, width, width, BAR_EMPTY_V);
        int filled = progress <= 0.0F ? 0 : Mth.clamp(Math.round(width * progress), 2, width);
        strip(x, y, width, filled, BAR_FULL_V);
    }

    private void strip(int x, int y, int width, int visible, int v) {
        int drawn = 0;
        while (drawn < visible) {
            int from = drawn == 0 ? 0 : BAR_SEGMENT;
            int part = Math.min(BAR_W - BAR_CAP - from, visible - drawn);
            sprite(x + drawn, y, part, BAR_H, from, v, part, BAR_H);
            drawn += part;
        }
        if (visible == width) sprite(x + width - BAR_CAP, y, BAR_CAP, BAR_H, BAR_W - BAR_CAP, v, BAR_CAP, BAR_H);
    }

    public void item(ItemStack stack, float x, float y, float scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, scale);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
    }

    public void sheetIcon(int u, int v, int iconW, int iconH, float centerX, float centerY, float size) {
        float scale = size / Math.max(iconW, iconH);
        graphics.pose().pushPose();
        graphics.pose().translate(centerX - iconW * scale / 2.0F, centerY - iconH * scale / 2.0F, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.blit(INVENTORY_ICONS, 0, 0, u, v, iconW, iconH);
        graphics.pose().popPose();
    }

    public void itemCentered(ItemStack stack, float centerX, float centerY, float size) {
        item(stack, centerX - size / 2.0F, centerY - size / 2.0F, size / 16.0F);
    }

    public void relic(ItemStack stack, float centerX, float centerY, float size, boolean known) {
        float scale = size / 16.0F;
        graphics.pose().pushPose();
        graphics.pose().translate(centerX - size / 2.0F, centerY - size / 2.0F, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        if (!known) graphics.setColor(SILHOUETTE, SILHOUETTE, SILHOUETTE, 1.0F);
        graphics.renderItem(stack, 0, 0);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.pose().popPose();
        if (!known) question(centerX, centerY, Math.max(1, Math.round(size / 22.0F)));
    }

    public void head(EntityType<?> type, float centerX, float centerY, float box, boolean known) {
        OWEntityHud.EntityIconData icon = OWEntityHud.getEntityIconData(type);
        if (icon == null) return;
        float scale = box / Math.max(icon.width, icon.height);
        if (box <= HEAD_NATIVE) scale = Math.min(1.0F, scale);
        graphics.pose().pushPose();
        graphics.pose().translate(centerX - icon.width * scale / 2.0F, centerY - icon.height * scale / 2.0F, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        if (!known) graphics.setColor(SILHOUETTE, SILHOUETTE, SILHOUETTE, 1.0F);
        graphics.blit(OWEntityHud.HEADS, 0, 0, icon.textureX, icon.textureY, icon.width, icon.height);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.pose().popPose();
    }

    static <T> T fullBodied(Supplier<T> drawing) {
        boolean boa = BoaModel.RENDER_FULL_BODY;
        boolean crocodile = CrocodileModel.RENDER_FULL_BODY;
        BoaModel.RENDER_FULL_BODY = true;
        CrocodileModel.RENDER_FULL_BODY = true;
        try {
            return drawing.get();
        } finally {
            BoaModel.RENDER_FULL_BODY = boa;
            CrocodileModel.RENDER_FULL_BODY = crocodile;
        }
    }

    public void view(int index, int x, int y, boolean known) {
        picture(x, y, VIEW_W, VIEW_H, index % VIEW_COLUMNS * VIEW_W, index / VIEW_COLUMNS * VIEW_H, known);
    }

    public void thumbnail(int index, int x, int y, boolean known) {
        picture(x, y, THUMB_W, THUMB_H, index % THUMB_COLUMNS * THUMB_W, VIEW_ROWS * VIEW_H + index / THUMB_COLUMNS * THUMB_H, known);
    }

    private void picture(int x, int y, int w, int h, int u, int v, boolean known) {
        if (known) graphics.blit(BIOMES, x, y, w, h, u, v, w, h, VIEW_COLUMNS * VIEW_W, VIEW_ROWS * VIEW_H + 2 * THUMB_H);
        else graphics.fill(x, y, x + w, y + h, VEILED);
    }

    public void figure(OWManuscriptFigures.Figure figure, float centerX, float centerY, float w, float h, float yaw, boolean spinning, boolean known) {
        LivingEntity entity = figure.entity();
        OWPreviewFrame frame = figure.frame();
        float scale = Math.min(w / Math.max(0.1F, spinning ? frame.reach() : frame.across(yaw)), h / Math.max(0.1F, frame.height()));
        entity.yBodyRot = 180.0F + yaw;
        entity.yBodyRotO = entity.yBodyRot;
        entity.setYRot(entity.yBodyRot);
        entity.yRotO = entity.yBodyRot;
        entity.yHeadRot = entity.yBodyRot;
        entity.yHeadRotO = entity.yBodyRot;
        entity.setXRot(0.0F);
        entity.xRotO = 0.0F;
        Quaternionf tilt = Axis.XP.rotationDegrees(-TILT);
        Quaternionf pose = new Quaternionf().rotateZ(Mth.PI).mul(tilt);
        Vector3f center = pose.transform(new Vector3f(frame.center()).rotateY((float) Math.toRadians(-entity.yBodyRot))).negate();
        boolean suppressed = OWEntityRenderer.SUPPRESS_INFO_IN_GUI;
        OWEntityRenderer.SUPPRESS_INFO_IN_GUI = true;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, FIGURE_DEPTH);
        if (!known) graphics.setColor(SILHOUETTE, SILHOUETTE, SILHOUETTE, 1.0F);
        try {
            fullBodied(() -> {
                InventoryScreen.renderEntityInInventory(graphics, centerX, centerY, scale, center, pose, tilt, entity);
                return null;
            });
        } finally {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.pose().popPose();
            OWEntityRenderer.SUPPRESS_INFO_IN_GUI = suppressed;
        }
    }
}
