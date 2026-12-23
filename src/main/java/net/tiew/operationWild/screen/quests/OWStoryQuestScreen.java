package net.tiew.operationWild.screen.quests;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.client.OWClientStoryQuests.State;
import net.tiew.operationWild.client.OWClientTribeData;
import net.tiew.operationWild.networking.ClientTamingData;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket.Action;
import net.tiew.operationWild.quests.story.OWStoryChapter;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Objects;

public class OWStoryQuestScreen extends Screen {

    public static final ResourceLocation ICONS =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/story_quests/icons.png");
    private static final ResourceLocation TAMING_ICON = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
            "textures/gui/mob_page/misc/ow_entity_journal_interface_taming_experience_gui.png");
    private static final ResourceLocation PANEL =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/ow_options_screen.png");

    static final int PANEL_W = 304;
    static final int PANEL_H = 182;
    private static final int SOURCE_W = 176;
    private static final int SOURCE_H = 166;
    private static final int BORDER = 6;

    private static final int CARD_W = 64;
    private static final int CARD_H = 84;
    private static final int CARD_GAP = 8;
    private static final int CARDS_Y = 11;
    private static final int DETAILS_Y = CARDS_Y + CARD_H + 7;
    private static final int MARGIN = 10;
    private static final int BUTTON_H = 20;
    private static final int ACTION_W = 120;

    private static final int INK = 0x404040;
    private static final int INK_SOFT = 0x606060;
    private static final int INK_CHAPTER = 0x8A5A10;
    private static final int INK_OK = 0x2F7A1E;
    private static final int INK_KO = 0xA02020;

    private int left;
    private int top;
    private OWStoryQuest selected;
    private @Nullable State shownState;
    private @Nullable SyncStoryQuestsPacket.Active shownActive;
    private double shownXp;
    private boolean shownTribe;

    public OWStoryQuestScreen() {
        super(Component.translatable("key.ow.story_quests"));
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        this.selected = active != null ? active.quest() : firstOpenQuest();
        send(Action.OPEN);
    }

    private static OWStoryQuest firstOpenQuest() {
        for (OWStoryQuest quest : OWStoryQuest.values()) {
            State state = OWClientStoryQuests.state(quest);
            if (state == State.AVAILABLE || state == State.UNLOCKED) return quest;
        }
        return OWStoryQuest.values()[0];
    }

    private void send(Action action) {
        OWNetworkHandler.sendToServer(new StoryQuestActionPacket(action, selected));
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        shownState = OWClientStoryQuests.state(selected);
        shownActive = OWClientStoryQuests.active();
        shownXp = ClientTamingData.tamingXp;
        shownTribe = OWClientTribeData.hasTribe();
        int y = top + PANEL_H - BUTTON_H - 8;
        int full = PANEL_W - MARGIN * 2;
        if (shownState == State.ACTIVE && shownActive != null) {
            if (shownActive.inside()) {
                int w = (full - 8) / 3;
                addAction(Action.CHECKPOINT, "checkpoint", left + MARGIN, y, w);
                addAction(Action.LEAVE, "leave", left + MARGIN + w + 4, y, w);
                addAbandon(left + MARGIN + (w + 4) * 2, y, w);
            } else {
                int w = (full - 4) / 2;
                Button resume = addDeparture(shownActive.preparing() ? "preparing" : "resume", left + MARGIN, y, w);
                resume.active = !shownActive.preparing() && shownTribe;
                if (!shownTribe) resume.setTooltip(Tooltip.create(Component.translatable("owquests.message.need_tribe")));
                addAbandon(left + MARGIN + w + 4, y, w);
            }
            return;
        }
        int w = ACTION_W;
        String key = switch (shownState) {
            case LOCKED -> "locked";
            case AVAILABLE -> "unlock";
            case COMPLETED -> "replay";
            default -> "start";
        };
        Button start = addDeparture(key, left + (PANEL_W - w) / 2, y, w);
        Component reason = blockedReason();
        start.active = reason == null;
        if (reason != null) start.setTooltip(Tooltip.create(reason));
    }

    private @Nullable Component blockedReason() {
        if (shownState == State.LOCKED) {
            return Component.translatable("owquests.menu.locked_hint", Objects.requireNonNull(selected.previous()).title());
        }
        if (shownActive != null) return Component.translatable("owquests.menu.other_active", shownActive.quest().title());
        if (!shownTribe) return Component.translatable("owquests.message.need_tribe");
        if (shownState == State.AVAILABLE && shownXp < selected.tamingXpCost()) {
            return Component.translatable("owquests.message.missing_xp", selected.tamingXpCost());
        }
        return null;
    }

    private Button addDeparture(String key, int x, int y, int w) {
        return addRenderableWidget(Button.builder(Component.translatable("owquests.button." + key),
                button -> Minecraft.getInstance().setScreen(new OWExpeditionCrewScreen(this, selected))).bounds(x, y, w, BUTTON_H).build());
    }

    private void addAction(Action action, String key, int x, int y, int w) {
        addRenderableWidget(Button.builder(Component.translatable("owquests.button." + key), button -> {
            send(action);
            onClose();
        }).bounds(x, y, w, BUTTON_H).build());
    }

    private void addAbandon(int x, int y, int w) {
        addRenderableWidget(Button.builder(Component.translatable("owquests.button.abandon"), button -> {
            Minecraft mc = Minecraft.getInstance();
            mc.setScreen(new ConfirmScreen(confirmed -> {
                if (confirmed) send(Action.ABANDON);
                mc.setScreen(confirmed ? null : this);
            }, Component.translatable("owquests.confirm.title", selected.title()), Component.translatable("owquests.confirm.text")));
        }).bounds(x, y, w, BUTTON_H).build());
    }

    @Override
    public void tick() {
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        if (shownState != OWClientStoryQuests.state(selected) || !Objects.equals(shownActive, active) || shownXp != ClientTamingData.tamingXp
                || shownTribe != OWClientTribeData.hasTribe()) {
            rebuildButtons();
        }
    }

    private int cardX(int index) {
        int total = OWStoryQuest.COUNT * CARD_W + (OWStoryQuest.COUNT - 1) * CARD_GAP;
        return left + (PANEL_W - total) / 2 + index * (CARD_W + CARD_GAP);
    }

    private @Nullable OWStoryQuest cardAt(double mouseX, double mouseY) {
        int y = top + CARDS_Y;
        if (mouseY < y || mouseY >= y + CARD_H) return null;
        for (OWStoryQuest quest : OWStoryQuest.values()) {
            int x = cardX(quest.ordinal());
            if (mouseX >= x && mouseX < x + CARD_W) return quest;
        }
        return null;
    }

    private void select(OWStoryQuest quest) {
        if (quest == selected) return;
        selected = quest;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        rebuildButtons();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        OWStoryQuest quest = button == GLFW.GLFW_MOUSE_BUTTON_LEFT ? cardAt(mouseX, mouseY) : null;
        if (quest != null) {
            select(quest);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (net.tiew.operationWild.core.OWKeysBinding.OW_STORY_QUESTS.matches(key, scanCode)) {
            onClose();
            return true;
        }
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
            OWStoryQuest next = OWStoryQuest.byIndex(selected.ordinal() + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1));
            if (next != null) select(next);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderPanel(g, width, height, left, top);
    }

    static void renderPanel(GuiGraphics g, int width, int height, int left, int top) {
        g.fill(0, 0, width, height, 0xA0000000);
        g.blitWithBorder(PANEL, left, top, 0, 0, PANEL_W, PANEL_H, SOURCE_W, SOURCE_H, BORDER);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        OWStoryQuest hovered = cardAt(mouseX, mouseY);
        for (OWStoryQuest quest : OWStoryQuest.values()) renderCard(g, quest, quest == hovered);
        renderDetails(g);
    }

    private static ResourceLocation cardImage(OWStoryQuest quest) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/story_quests/" + quest.getSerializedName() + ".png");
    }

    private void renderCard(GuiGraphics g, OWStoryQuest quest, boolean hovered) {
        State state = OWClientStoryQuests.state(quest);
        int x = cardX(quest.ordinal());
        int y = top + CARDS_Y;
        boolean chosen = quest == selected;
        g.fill(x - 1, y - 1, x + CARD_W, y + CARD_H, 0xFF373737);
        g.fill(x, y, x + CARD_W + 1, y + CARD_H + 1, 0xFFFFFFFF);
        if (state == State.LOCKED) g.setColor(0.2F, 0.21F, 0.27F, 1.0F);
        g.blit(cardImage(quest), x, y, 0, 0, CARD_W, CARD_H, CARD_W, CARD_H);
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (chosen) {
            g.renderOutline(x - 2, y - 2, CARD_W + 4, CARD_H + 4, 0xFF000000);
            g.renderOutline(x - 1, y - 1, CARD_W + 2, CARD_H + 2, 0xFFFFFFFF);
        }
        if (hovered) g.fill(x, y, x + CARD_W, y + CARD_H, 0x30FFFFFF);
        switch (state) {
            case LOCKED -> g.blit(ICONS, x + (CARD_W - 16) / 2, y + (CARD_H - 16) / 2, 0, 0, 16, 16, 64, 32);
            case COMPLETED -> {
                g.fill(x + CARD_W - 17, y + CARD_H - 15, x + CARD_W, y + CARD_H, 0xC0101010);
                g.blit(ICONS, x + CARD_W - 15, y + CARD_H - 13, 16, 0, 12, 11, 64, 32);
            }
            case ACTIVE -> {
                SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
                g.fill(x, y + CARD_H - 9, x + CARD_W, y + CARD_H, 0xC0101010);
                if (active != null) renderSegments(g, x + 4, y + CARD_H - 6, CARD_W - 8, active.chapter());
            }
            default -> {
            }
        }
    }

    public static void renderSegments(GuiGraphics g, int x, int y, int w, OWStoryChapter chapter) {
        int size = (w - (OWStoryChapter.COUNT - 1) * 2) / OWStoryChapter.COUNT;
        for (int i = 0; i < OWStoryChapter.COUNT; i++) {
            int sx = x + i * (size + 2);
            int color = i < chapter.ordinal() ? 0xFF6CC24A : i == chapter.ordinal() ? 0xFFF2C14E : 0xFF5A5A5A;
            g.fill(sx, y, sx + size, y + 3, color);
            g.fill(sx, y + 2, sx + size, y + 3, 0x50000000);
        }
    }

    private void renderDetails(GuiGraphics g) {
        State state = OWClientStoryQuests.state(selected);
        int center = left + PANEL_W / 2;
        int y = top + DETAILS_Y;
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        Component name = selected.title().copy().withStyle(ChatFormatting.BOLD);
        Component chapter = state == State.ACTIVE && active != null
                ? Component.translatable("owquests.title.chapter", active.chapter().ordinal() + 1, active.chapter().label())
                : Component.empty();
        int gap = chapter.getString().isEmpty() ? 0 : 8;
        int nameX = center - (font.width(name) + gap + font.width(chapter)) / 2;
        g.drawString(font, name, nameX, y, INK, false);
        g.drawString(font, chapter, nameX + font.width(name) + gap, y, INK_CHAPTER, false);
        List<FormattedCharSequence> lines = font.split(selected.description(), PANEL_W - MARGIN * 2);
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            g.drawString(font, lines.get(i), center - font.width(lines.get(i)) / 2, y + 12 + i * 9, INK_SOFT, false);
        }
        if (state != State.AVAILABLE) return;
        String cost = Integer.toString(selected.tamingXpCost());
        int x = left + (PANEL_W + ACTION_W) / 2 + 6;
        int costY = top + PANEL_H - BUTTON_H - 8 + 5;
        g.blit(TAMING_ICON, x, costY, 110, 12, 11, 11);
        g.drawString(font, cost, x + 14, costY + 2, ClientTamingData.tamingXp >= selected.tamingXpCost() ? INK_OK : INK_KO, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
