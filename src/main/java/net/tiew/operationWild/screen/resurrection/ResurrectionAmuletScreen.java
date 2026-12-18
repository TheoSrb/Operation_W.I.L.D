package net.tiew.operationWild.screen.resurrection;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.component.SoulData;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.client.model.BoaModel;
import net.tiew.operationWild.entity.client.model.CrocodileModel;
import net.tiew.operationWild.entity.client.render.OWEntityRenderer;
import net.tiew.operationWild.entity.resurrection.OWRitualRules;
import net.tiew.operationWild.entity.resurrection.OWRitualWavePlanner;
import net.tiew.operationWild.gui.ClientRitualState;
import net.tiew.operationWild.gui.OWEntityHud;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.ResurrectionAmuletItem;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.AbandonRitualPacket;
import net.tiew.operationWild.networking.packets.to_server.StartRitualPacket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class ResurrectionAmuletScreen extends Screen {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/resurrection_amulet.png");

    private static final int PANEL_W = 248;
    private static final int PANEL_H = 222;
    private static final int LIST_X = 8;
    private static final int LIST_Y = 18;
    private static final int ROW_W = 78;
    private static final int ROW_H = 20;
    private static final int VISIBLE_ROWS = 8;
    private static final int TRACK_X = 89;
    private static final int TRACK_Y = 18;
    private static final int TRACK_H = 160;
    private static final int SCROLLER_W = 12;
    private static final int SCROLLER_H = 15;
    private static final int PREVIEW_X = 108;
    private static final int PREVIEW_Y = 18;
    private static final int PREVIEW_W = 52;
    private static final int PREVIEW_H = 70;
    private static final int INFO_X = 165;
    private static final int INFO_W = 76;
    private static final int PLATE_X = 108;
    private static final int PLATE_W = 132;
    private static final int TRIAL_Y = 93;
    private static final int COST_Y = 120;
    private static final int COND_Y = 147;
    private static final int COND_H = 45;
    private static final int ICON_V = 245;

    private static final int ICON_CHECK = 0;
    private static final int ICON_CROSS = 1;
    private static final int ICON_SKULL = 2;
    private static final int ICON_SKULL_OFF = 3;
    private static final int ICON_XP = 4;
    private static final int ICON_AMULET = 5;
    private static final int ICON_SOUL = 6;
    private static final int ICON_HEART = 7;
    private static final int ICON_SWORD = 8;
    private static final int ICON_SPEED = 9;
    private static final int ICON_CROWN = 10;

    private static final int DARK_TEXT = 0x404040;
    private static final int GOOD = 0x80FF20;
    private static final int BAD = 0xFF5555;
    private static final int WARN = 0xFFAA00;
    private static final int PLAIN = 0xFFFFFF;
    private static final int MUTED = 0xE0E0E0;

    private record SoulEntry(SoulData data, boolean owned) {}

    private final List<SoulEntry> entries = new ArrayList<>();
    private UUID selectedId;
    private int scrollOffset;
    private boolean draggingScroller;
    private OWEntity preview;
    private UUID previewId;

    private Button primaryButton;
    private boolean awaitingServer;
    private int awaitTimer;
    private boolean confirmAbandon;
    private int confirmTimer;
    private Component serverError;
    private int serverErrorTimer;

    private boolean condOwner;
    private boolean condAmulet;
    private boolean condXp;
    private boolean condSpace;

    private List<Component> pendingTooltip;
    private int left;
    private int top;

    public ResurrectionAmuletScreen(UUID preselected) {
        super(Component.translatable("screen.ow.amulet.title"));
        this.selectedId = preselected;
    }

    @Override
    protected void init() {
        left = (this.width - PANEL_W) / 2;
        top = (this.height - PANEL_H) / 2;
        refreshEntries();
        if (selectedEntry() == null) {
            selectedId = entries.stream().filter(SoulEntry::owned).findFirst()
                    .or(() -> entries.stream().findFirst())
                    .map(e -> e.data().originalUuid()).orElse(null);
        }
        ensureSelectedVisible();

        this.addRenderableWidget(Button.builder(Component.translatable("screen.ow.amulet.close"), b -> this.onClose())
                .bounds(left + 7, top + 197, 95, 20).build());
        primaryButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.ow.amulet.start"), b -> onPrimary())
                .bounds(left + 107, top + 197, 134, 20).build());
        refreshState();
    }

    private void refreshEntries() {
        entries.clear();
        Player player = this.minecraft == null ? null : this.minecraft.player;
        if (player == null) return;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(OWItems.ANIMAL_SOUL.get())) continue;
            SoulData data = stack.get(OWDataComponentTypes.SOUL_DATA.get());
            if (data == null || data.isEmpty()) continue;
            if (entries.stream().anyMatch(e -> e.data().originalUuid().equals(data.originalUuid()))) continue;
            entries.add(new SoulEntry(data, OWRitualRules.isOwner(player, data)));
        }
        entries.sort(Comparator.comparing((SoulEntry e) -> !e.owned())
                .thenComparing(e -> -e.data().level())
                .thenComparing(e -> displayName(e.data()).getString()));
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll());
    }

    private SoulEntry selectedEntry() {
        if (selectedId == null) return null;
        for (SoulEntry e : entries) if (e.data().originalUuid().equals(selectedId)) return e;
        return null;
    }

    private int maxScroll() {
        return Math.max(0, entries.size() - VISIBLE_ROWS);
    }

    private void ensureSelectedVisible() {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).data().originalUuid().equals(selectedId)) {
                if (i < scrollOffset) scrollOffset = i;
                if (i >= scrollOffset + VISIBLE_ROWS) scrollOffset = i - VISIBLE_ROWS + 1;
            }
        }
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll());
    }

    @Override
    public void tick() {
        super.tick();
        refreshEntries();
        if (awaitingServer && --awaitTimer <= 0) awaitingServer = false;
        if (confirmAbandon && --confirmTimer <= 0) confirmAbandon = false;
        if (serverErrorTimer > 0 && --serverErrorTimer <= 0) serverError = null;
        refreshState();
    }

    private void refreshState() {
        Player player = this.minecraft == null ? null : this.minecraft.player;
        SoulEntry entry = selectedEntry();
        if (player != null && entry != null) {
            condOwner = entry.owned();
            condAmulet = !OWRitualRules.wornAmulet(player).isEmpty();
            condXp = OWRitualRules.hasXp(player, entry.data());
            condSpace = OWRitualRules.hasSpace(player.level(), OWRitualRules.anchorFor(player.level(), player));
        } else {
            condOwner = condAmulet = condXp = condSpace = false;
        }
        if (primaryButton == null) return;

        if (ClientRitualState.active) {
            primaryButton.setMessage(Component.translatable(confirmAbandon ? "screen.ow.amulet.abandon_confirm" : "screen.ow.amulet.abandon")
                    .withStyle(confirmAbandon ? ChatFormatting.RED : ChatFormatting.WHITE));
            primaryButton.active = true;
            primaryButton.setTooltip(Tooltip.create(Component.translatable("screen.ow.amulet.abandon_tooltip")));
            return;
        }
        primaryButton.setMessage(Component.translatable(awaitingServer ? "screen.ow.amulet.starting" : "screen.ow.amulet.start"));
        Component denial = currentDenial(player, entry);
        primaryButton.active = denial == null && !awaitingServer;
        primaryButton.setTooltip(denial == null ? null : Tooltip.create(denial.copy().withStyle(ChatFormatting.RED)));
    }

    private Component currentDenial(Player player, SoulEntry entry) {
        if (entry == null) return Component.translatable("ritual.ow.deny.select");
        if (!condOwner) return Component.translatable("ritual.ow.deny.not_owner");
        if (!condAmulet) return Component.translatable("ritual.ow.deny.no_amulet");
        if (!condXp) return Component.translatable("ritual.ow.deny.no_xp_missing",
                OWRitualRules.xpCost(entry.data()) - (player == null ? 0 : player.experienceLevel));
        if (!condSpace) return Component.translatable("ritual.ow.deny.no_space");
        return null;
    }

    private void onPrimary() {
        if (ClientRitualState.active) {
            if (!confirmAbandon) {
                confirmAbandon = true;
                confirmTimer = 60;
            } else {
                OWNetworkHandler.sendToServer(new AbandonRitualPacket());
                this.onClose();
            }
            refreshState();
            return;
        }
        SoulEntry entry = selectedEntry();
        if (entry == null || awaitingServer) return;
        awaitingServer = true;
        awaitTimer = 60;
        OWNetworkHandler.sendToServer(new StartRitualPacket(entry.data().originalUuid()));
        refreshState();
    }

    public void onServerResult(boolean success, String denialKey) {
        awaitingServer = false;
        if (success) {
            this.onClose();
            return;
        }
        serverError = Component.translatable(denialKey.isEmpty() ? "ritual.ow.deny.unknown" : denialKey);
        serverErrorTimer = 120;
        refreshState();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(g);
        renderContents(g, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        pendingTooltip = null;
        super.render(g, mouseX, mouseY, partialTick);
        renderRowTooltip(g, mouseX, mouseY);
        if (pendingTooltip != null) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            for (Component c : pendingTooltip) lines.addAll(this.font.split(c, 200));
            g.renderTooltip(this.font, lines, mouseX, mouseY);
            pendingTooltip = null;
        }
    }

    private void renderContents(GuiGraphics g, int mouseX, int mouseY) {
        g.blit(TEXTURE, left, top, 0, 0, PANEL_W, PANEL_H);
        g.drawString(this.font, this.title, left + 8, top + 6, DARK_TEXT, false);
        g.drawString(this.font, Component.translatable("screen.ow.amulet.souls", entries.size()), left + 8, top + 183, DARK_TEXT, false);

        renderList(g, mouseX, mouseY);
        renderScroller(g);

        SoulEntry entry = selectedEntry();
        if (entry != null) {
            renderPreview(g, entry.data(), mouseX, mouseY);
            renderIdentity(g, entry.data(), mouseX, mouseY);
        }
        if (ClientRitualState.active) {
            renderRunning(g);
        } else if (entry != null) {
            renderTrial(g, entry.data(), mouseX, mouseY);
            renderCost(g, entry.data(), mouseX, mouseY);
            renderConditions(g, entry.data(), mouseX, mouseY);
        } else {
            drawWrapped(g, Component.translatable("ritual.ow.deny.select"), left + PLATE_X + 3, top + TRIAL_Y + 3, PLATE_W - 6, MUTED, 2);
        }
    }

    private void renderList(GuiGraphics g, int mouseX, int mouseY) {
        if (entries.isEmpty()) {
            int y = top + LIST_Y + 6;
            y = drawWrapped(g, Component.translatable("screen.ow.amulet.no_soul"), left + LIST_X + 3, y, ROW_W - 6, PLAIN, 6);
            drawWrapped(g, Component.translatable("screen.ow.amulet.no_soul_hint"), left + LIST_X + 3, y + 4, ROW_W - 6, MUTED, 10);
            return;
        }
        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int index = scrollOffset + i;
            if (index >= entries.size()) break;
            SoulEntry e = entries.get(index);
            int x = left + LIST_X;
            int y = top + LIST_Y + i * ROW_H;
            boolean selected = e.data().originalUuid().equals(selectedId);
            boolean hovered = isInside(mouseX, mouseY, x, y, ROW_W, ROW_H);
            int u = selected ? 156 : hovered ? 78 : 0;
            g.blit(TEXTURE, x, y, u, 224, ROW_W, ROW_H);

            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(e.data().entityType()).orElse(null);
            OWEntityHud.EntityIconData icon = type == null ? null : OWEntityHud.getEntityIconData(type);
            if (icon != null) {
                float s = Math.min(16f / icon.width, 16f / icon.height);
                int dw = Math.max(1, Math.round(icon.width * s));
                int dh = Math.max(1, Math.round(icon.height * s));
                g.blit(OWEntityHud.HEADS, x + 2 + (16 - dw) / 2, y + 2 + (16 - dh) / 2, dw, dh,
                        (float) icon.textureX, (float) icon.textureY, icon.width, icon.height, 256, 256);
            } else {
                drawIcon(g, ICON_SOUL, x + 5, y + 5);
            }
            int textColor = e.owned() ? PLAIN : 0xA0A0A0;
            String name = fit(displayName(e.data()).getString(), ROW_W - 22);
            g.drawString(this.font, name, x + 20, y + 2, textColor, true);
            int levelColor = !e.owned() ? 0x909090 : e.data().level() >= 50 ? 0xDD9847 : 0xC8E8F0;
            g.drawString(this.font, Component.translatable("screen.ow.amulet.level", e.data().level()), x + 20, y + 11, levelColor, true);
            if (!e.owned()) g.fill(x + 1, y + 1, x + ROW_W - 1, y + ROW_H - 1, 0x50000000);
        }
    }

    private void renderScroller(GuiGraphics g) {
        boolean enabled = maxScroll() > 0;
        int y = top + TRACK_Y + (enabled ? (int) ((TRACK_H - SCROLLER_H) * (scrollOffset / (float) maxScroll())) : 0);
        g.blit(TEXTURE, left + TRACK_X, y, 236, enabled ? 224 : 240, SCROLLER_W, SCROLLER_H);
    }

    private void renderPreview(GuiGraphics g, SoulData data, int mouseX, int mouseY) {
        OWEntity entity = previewFor(data);
        if (entity == null) {
            drawIcon(g, ICON_SOUL, left + PREVIEW_X + PREVIEW_W / 2 - 4, top + PREVIEW_Y + PREVIEW_H / 2 - 4);
            return;
        }
        int x1 = left + PREVIEW_X, y1 = top + PREVIEW_Y, x2 = x1 + PREVIEW_W, y2 = y1 + PREVIEW_H;
        boolean isBoa = "BoaEntity".equals(entity.getClass().getSimpleName());
        float dim = Math.max(entity.getBbHeight(), entity.getBbWidth() * 0.85f);
        int scale = Mth.clamp(Math.round(46f / Math.max(0.3f, dim)), 6, 40);
        if (isBoa) scale = Math.round(scale * 0.85f);
        int lift = isBoa ? 10 : 0;
        boolean prev = OWEntityRenderer.SUPPRESS_INFO_IN_GUI;
        OWEntityRenderer.SUPPRESS_INFO_IN_GUI = true;
        BoaModel.RENDER_FULL_BODY = true;
        CrocodileModel.RENDER_FULL_BODY = true;
        g.enableScissor(x1, y1, x2, y2);
        try {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x1, y1 - lift, x2, y2 - lift, scale, 0.0625f, mouseX, mouseY, entity);
        } finally {
            g.disableScissor();
            BoaModel.RENDER_FULL_BODY = false;
            CrocodileModel.RENDER_FULL_BODY = false;
            OWEntityRenderer.SUPPRESS_INFO_IN_GUI = prev;
        }
    }

    private OWEntity previewFor(SoulData data) {
        if (data.originalUuid().equals(previewId)) return preview;
        previewId = data.originalUuid();
        preview = null;
        if (this.minecraft == null || this.minecraft.level == null) return null;
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(data.entityType()).orElse(null);
        if (type != null && type.create(this.minecraft.level) instanceof OWEntity ow) {
            try {
                ow.setVariant(ow, data.variant());
                if (data.skinIndex() != 0) ow.changeSkinSilent(data.skinIndex());
            } catch (Exception ignored) {
            }
            ow.setScale(data.scale());
            preview = ow;
        }
        return preview;
    }

    private void renderIdentity(GuiGraphics g, SoulData data, int mouseX, int mouseY) {
        int x = left + INFO_X;
        int y = top + 20;
        String name = fit(displayName(data).getString(), INFO_W);
        g.drawString(this.font, name, x, y, 0x202020, false);
        if (isInside(mouseX, mouseY, x, y - 1, INFO_W, 10)) {
            pendingTooltip = List.of(displayName(data),
                    Component.translatable("screen.ow.amulet.owner", data.ownerName()).withStyle(ChatFormatting.GRAY));
        }
        if (!data.nickname().isEmpty()) {
            g.drawString(this.font, fit(speciesName(data).getString(), INFO_W), x, y + 11, 0x606060, false);
        }
        int levelColor = data.level() >= 50 ? 0x9A5E10 : DARK_TEXT;
        g.drawString(this.font, Component.translatable("screen.ow.amulet.level", data.level()), x, y + 22, levelColor, false);
        drawIcon(g, ICON_HEART, x, y + 33);
        g.drawString(this.font, String.valueOf(Math.round(data.maxHealth() * 2) / 2.0), x + 12, y + 34, DARK_TEXT, false);
        drawIcon(g, ICON_SWORD, x, y + 44);
        g.drawString(this.font, String.valueOf(Math.round(data.damage() * 10) / 10.0), x + 12, y + 45, DARK_TEXT, false);
        drawIcon(g, ICON_SPEED, x, y + 55);
        g.drawString(this.font, String.valueOf(Math.round(data.speed() * 100) / 100.0), x + 12, y + 56, DARK_TEXT, false);
        if (isInside(mouseX, mouseY, x, y + 32, INFO_W, 11)) pendingTooltip = List.of(Component.translatable("screen.ow.amulet.stat_hp"));
        if (isInside(mouseX, mouseY, x, y + 43, INFO_W, 11)) pendingTooltip = List.of(Component.translatable("screen.ow.amulet.stat_damage"));
        if (isInside(mouseX, mouseY, x, y + 54, INFO_W, 11)) pendingTooltip = List.of(Component.translatable("screen.ow.amulet.stat_speed"));
    }

    private void renderTrial(GuiGraphics g, SoulData data, int mouseX, int mouseY) {
        int x = left + PLATE_X + 3;
        int y = top + TRIAL_Y + 2;
        int waves = OWRitualRules.waveCount(data);
        int tier = OWRitualRules.powerTier(data.entityType());
        int threat = OWRitualWavePlanner.displayedThreat(tier, waves);
        g.drawString(this.font, Component.translatable("screen.ow.amulet.trial", waves), x, y + 1, PLAIN, true);
        int sx = left + PLATE_X + PLATE_W - 3 - 5 * 10 + 1;
        for (int i = 0; i < 5; i++) drawIcon(g, i < threat ? ICON_SKULL : ICON_SKULL_OFF, sx + i * 10, y);
        if (isInside(mouseX, mouseY, sx, y, 50, 9)) {
            pendingTooltip = List.of(Component.translatable("screen.ow.amulet.threat", threat));
        }
        drawIcon(g, ICON_CROWN, x, y + 10);
        Component guardian = OWRitualRules.hasGuardian(data)
                ? Component.translatable("screen.ow.amulet.guardian")
                : Component.translatable("screen.ow.amulet.no_guardian");
        g.drawString(this.font, fit(guardian.getString(), PLATE_W - 18), x + 12, y + 11,
                OWRitualRules.hasGuardian(data) ? 0xF0A0FF : MUTED, true);
        if (isInside(mouseX, mouseY, x, y + 10, PLATE_W - 6, 10)) {
            pendingTooltip = List.of(guardian,
                    Component.translatable(OWRitualRules.hasGuardian(data) ? "screen.ow.amulet.guardian_tooltip" : "screen.ow.amulet.no_guardian_tooltip",
                            OWRitualRules.GUARDIAN_MIN_WAVES).withStyle(ChatFormatting.GRAY));
        }
    }

    private void renderCost(GuiGraphics g, SoulData data, int mouseX, int mouseY) {
        Player player = this.minecraft.player;
        int x = left + PLATE_X + 3;
        int y = top + COST_Y + 2;
        boolean free = player != null && OWRitualRules.isFree(player);
        int xp = OWRitualRules.xpCost(data);
        drawIcon(g, ICON_XP, x, y);
        Component xpText = free ? Component.translatable("screen.ow.amulet.cost_free") : Component.translatable("screen.ow.amulet.cost_xp", xp);
        g.drawString(this.font, xpText, x + 12, y + 1, free || condXp ? GOOD : BAD, true);
        if (isInside(mouseX, mouseY, x, y, 70, 10)) {
            pendingTooltip = List.of(xpText, Component.translatable("screen.ow.amulet.cost_xp_tooltip").withStyle(ChatFormatting.GRAY));
        }

        ItemStack amulet = player == null ? ItemStack.EMPTY : OWRitualRules.wornAmulet(player);
        int ax = left + PLATE_X + PLATE_W - 3 - 48;
        drawIcon(g, ICON_AMULET, ax, y);
        int usesLeft = amulet.isEmpty() ? -1 : ResurrectionAmuletItem.ritualsLeft(amulet);
        int wearColor = amulet.isEmpty() ? 0xA0A0A0 : usesLeft <= 1 ? WARN : PLAIN;
        g.drawString(this.font, "-" + OWRitualRules.AMULET_WEAR, ax + 12, y + 1, wearColor, true);
        if (isInside(mouseX, mouseY, ax, y, 48, 10)) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("screen.ow.amulet.cost_wear", OWRitualRules.AMULET_WEAR));
            if (!amulet.isEmpty() && amulet.isDamageableItem()) {
                lines.add(Component.translatable("screen.ow.amulet.cost_wear_durability",
                        amulet.getMaxDamage() - amulet.getDamageValue(), amulet.getMaxDamage()).withStyle(ChatFormatting.GRAY));
                if (usesLeft <= 1) lines.add(Component.translatable("screen.ow.amulet.cost_wear_break").withStyle(ChatFormatting.GOLD));
            }
            pendingTooltip = lines;
        }

        drawIcon(g, ICON_SOUL, x, y + 10);
        g.drawString(this.font, Component.translatable("screen.ow.amulet.cost_soul"), x + 12, y + 11, MUTED, true);
        if (isInside(mouseX, mouseY, x, y + 10, PLATE_W - 6, 10)) {
            pendingTooltip = List.of(Component.translatable("screen.ow.amulet.cost_soul"),
                    Component.translatable("screen.ow.amulet.cost_soul_tooltip").withStyle(ChatFormatting.GRAY));
        }
    }

    private void renderConditions(GuiGraphics g, SoulData data, int mouseX, int mouseY) {
        int x = left + PLATE_X + 3;
        int y = top + COND_Y + 2;
        if (serverError != null) {
            drawWrapped(g, serverError, x, y + 1, PLATE_W - 6, BAD, 4);
            return;
        }
        Player player = this.minecraft.player;
        int level = player == null ? 0 : player.experienceLevel;
        boolean free = player != null && OWRitualRules.isFree(player);
        Component[] labels = {
                Component.translatable("screen.ow.amulet.cond.owner"),
                Component.translatable("screen.ow.amulet.cond.amulet"),
                free ? Component.translatable("screen.ow.amulet.cond.xp_free")
                        : Component.translatable("screen.ow.amulet.cond.xp", Math.min(level, OWRitualRules.xpCost(data)), OWRitualRules.xpCost(data)),
                Component.translatable("screen.ow.amulet.cond.space")
        };
        boolean[] states = {condOwner, condAmulet, condXp, condSpace};
        String[] denials = {"ritual.ow.deny.not_owner", "ritual.ow.deny.no_amulet", "ritual.ow.deny.no_xp", "ritual.ow.deny.no_space"};
        for (int i = 0; i < 4; i++) {
            int ly = y + i * 11;
            drawIcon(g, states[i] ? ICON_CHECK : ICON_CROSS, x, ly);
            g.drawString(this.font, fit(labels[i].getString(), PLATE_W - 18), x + 12, ly + 1, states[i] ? PLAIN : BAD, true);
            if (!states[i] && isInside(mouseX, mouseY, x, ly, PLATE_W - 6, 10)) {
                pendingTooltip = List.of(Component.translatable(denials[i]).withStyle(ChatFormatting.RED));
            }
        }
    }

    private void renderRunning(GuiGraphics g) {
        int x = left + PLATE_X + 3;
        g.drawString(this.font, Component.translatable("screen.ow.amulet.running").withStyle(ChatFormatting.BOLD), x, top + TRIAL_Y + 3, 0x86DBFF, true);
        Component progress = ClientRitualState.phase == 0 || ClientRitualState.wave <= 0
                ? Component.translatable("screen.ow.amulet.running_anchoring")
                : ClientRitualState.phase == 2
                ? Component.translatable("screen.ow.amulet.running_done")
                : Component.translatable("screen.ow.amulet.running_wave", ClientRitualState.wave, ClientRitualState.totalWaves);
        g.drawString(this.font, progress, x, top + TRIAL_Y + 13, PLAIN, true);
        if (ClientRitualState.phase == 1 && ClientRitualState.remaining > 0) {
            drawIcon(g, ICON_SKULL, x, top + COST_Y + 2);
            g.drawString(this.font, Component.translatable("screen.ow.amulet.running_remaining", ClientRitualState.remaining),
                    x + 12, top + COST_Y + 3, PLAIN, true);
        } else {
            drawIcon(g, ICON_SOUL, x, top + COST_Y + 2);
            g.drawString(this.font, Component.translatable("screen.ow.amulet.running_calm"), x + 12, top + COST_Y + 3, MUTED, true);
        }
        drawWrapped(g, Component.translatable("screen.ow.amulet.running_hint"), x, top + COND_Y + 3, PLATE_W - 6, MUTED, 4);
    }

    private String fit(String text, int width) {
        if (this.font.width(text) <= width) return text;
        return this.font.plainSubstrByWidth(text, width - this.font.width("…")).stripTrailing() + "…";
    }

    private void renderRowTooltip(GuiGraphics g, int mouseX, int mouseY) {
        int index = rowAt(mouseX, mouseY);
        if (index < 0) return;
        SoulEntry e = entries.get(index);
        List<Component> lines = new ArrayList<>();
        lines.add(displayName(e.data()));
        if (!e.data().nickname().isEmpty()) lines.add(speciesName(e.data()).copy().withStyle(ChatFormatting.GRAY));
        if (!e.owned()) lines.add(Component.translatable("screen.ow.amulet.foreign", e.data().ownerName()).withStyle(ChatFormatting.RED));
        pendingTooltip = lines;
    }

    private int rowAt(double mouseX, double mouseY) {
        int x = left + LIST_X;
        int y = top + LIST_Y;
        if (!isInside(mouseX, mouseY, x, y, ROW_W, VISIBLE_ROWS * ROW_H)) return -1;
        int index = scrollOffset + (int) ((mouseY - y) / ROW_H);
        return index < entries.size() ? index : -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int index = rowAt(mouseX, mouseY);
            if (index >= 0) {
                UUID id = entries.get(index).data().originalUuid();
                if (!id.equals(selectedId)) {
                    selectedId = id;
                    serverError = null;
                    confirmAbandon = false;
                    refreshState();
                }
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                return true;
            }
            if (maxScroll() > 0 && isInside(mouseX, mouseY, left + TRACK_X, top + TRACK_Y, SCROLLER_W, TRACK_H)) {
                draggingScroller = true;
                scrollTo(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScroller) {
            scrollTo(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScroller = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll() > 0) {
            scrollOffset = Mth.clamp(scrollOffset - (int) Math.signum(scrollY), 0, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!entries.isEmpty() && (keyCode == 264 || keyCode == 265)) {
            int current = 0;
            for (int i = 0; i < entries.size(); i++) {
                if (entries.get(i).data().originalUuid().equals(selectedId)) current = i;
            }
            int next = Mth.clamp(current + (keyCode == 264 ? 1 : -1), 0, entries.size() - 1);
            selectedId = entries.get(next).data().originalUuid();
            serverError = null;
            ensureSelectedVisible();
            refreshState();
            return true;
        }
        if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void scrollTo(double mouseY) {
        float f = (float) ((mouseY - top - TRACK_Y - SCROLLER_H / 2.0) / (TRACK_H - SCROLLER_H));
        scrollOffset = Mth.clamp(Math.round(f * maxScroll()), 0, maxScroll());
    }

    private void drawIcon(GuiGraphics g, int index, int x, int y) {
        g.blit(TEXTURE, x, y, index * 10, ICON_V, 9, 9);
    }

    private int drawWrapped(GuiGraphics g, Component text, int x, int y, int width, int color, int maxLines) {
        List<FormattedCharSequence> lines = this.font.split(FormattedText.of(text.getString()), width);
        int count = 0;
        for (FormattedCharSequence line : lines) {
            if (count++ >= maxLines) break;
            g.drawString(this.font, line, x, y, color, true);
            y += 10;
        }
        return y;
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static Component speciesName(SoulData data) {
        return Component.translatable("entity.ow." + data.entityType().getPath());
    }

    private static Component displayName(SoulData data) {
        return data.nickname().isEmpty() ? speciesName(data) : Component.literal(data.nickname());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
