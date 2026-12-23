package net.tiew.operationWild.screen.quests;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket.Action;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestDepartPacket;
import net.tiew.operationWild.quests.story.OWExpeditionCrew;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import net.tiew.operationWild.team.OWArenaFighter;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class OWExpeditionCrewScreen extends Screen {

    private static final int PANEL_W = OWStoryQuestScreen.PANEL_W;
    private static final int PANEL_H = OWStoryQuestScreen.PANEL_H;
    private static final int MARGIN = 10;
    private static final int COLUMNS = 7;
    private static final int ROWS = 3;
    private static final int CELL = 38;
    private static final int GAP = 2;
    private static final int GRID_Y = 20;
    private static final int BUTTON_H = 20;

    private static final int INK = 0x404040;
    private static final int INK_SOFT = 0x606060;

    private final Screen parent;
    private final OWStoryQuest quest;
    private final Set<UUID> chosen = new LinkedHashSet<>();
    private final Map<UUID, LivingEntity> previews = new HashMap<>();
    private final Map<UUID, OWPreviewFrame> frames = new HashMap<>();
    private int left;
    private int top;
    private int scroll;

    public OWExpeditionCrewScreen(Screen parent, OWStoryQuest quest) {
        super(Component.translatable("owquests.menu.crew", 0, OWExpeditionCrew.MAX));
        this.parent = parent;
        this.quest = quest;
        OWClientStoryQuests.forgetCrew();
        OWNetworkHandler.sendToServer(new StoryQuestActionPacket(Action.CREW, quest));
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        int y = top + PANEL_H - BUTTON_H - 8;
        int w = (PANEL_W - MARGIN * 2 - 4) / 2;
        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button -> onClose()).bounds(left + MARGIN, y, w, BUTTON_H).build());
        addRenderableWidget(Button.builder(Component.translatable("owquests.button.depart"), button -> depart())
                .bounds(left + MARGIN + w + 4, y, w, BUTTON_H).build());
    }

    private void depart() {
        OWNetworkHandler.sendToServer(new StoryQuestDepartPacket(quest, List.copyOf(chosen)));
        onClose();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    private int gridX() {
        return left + (PANEL_W - (COLUMNS * (CELL + GAP) - GAP)) / 2;
    }

    private int maxScroll(List<OWArenaFighter> candidates) {
        return Math.max(0, Mth.positiveCeilDiv(candidates.size(), COLUMNS) - ROWS);
    }

    private @Nullable OWArenaFighter candidateAt(double mouseX, double mouseY) {
        List<OWArenaFighter> candidates = OWClientStoryQuests.crewFor(quest);
        double x = mouseX - gridX();
        double y = mouseY - top - GRID_Y;
        if (candidates == null || x < 0 || y < 0) return null;
        int column = (int) x / (CELL + GAP);
        int row = (int) y / (CELL + GAP);
        if (column >= COLUMNS || row >= ROWS || x % (CELL + GAP) >= CELL || y % (CELL + GAP) >= CELL) return null;
        int index = (row + scroll) * COLUMNS + column;
        return index < candidates.size() ? candidates.get(index) : null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        OWArenaFighter fighter = button == GLFW.GLFW_MOUSE_BUTTON_LEFT ? candidateAt(mouseX, mouseY) : null;
        if (fighter == null) return super.mouseClicked(mouseX, mouseY, button);
        if (chosen.remove(fighter.entityUuid()) || chosen.size() < OWExpeditionCrew.MAX && chosen.add(fighter.entityUuid())) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        List<OWArenaFighter> candidates = OWClientStoryQuests.crewFor(quest);
        if (candidates == null) return false;
        scroll = Mth.clamp(scroll - (int) Math.signum(deltaY), 0, maxScroll(candidates));
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        OWStoryQuestScreen.renderPanel(g, width, height, left, top);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        Component header = Component.translatable("owquests.menu.crew", chosen.size(), OWExpeditionCrew.MAX);
        g.drawString(font, header, left + (PANEL_W - font.width(header)) / 2, top + 8, INK, false);
        List<OWArenaFighter> candidates = OWClientStoryQuests.crewFor(quest);
        if (candidates == null) return;
        if (candidates.isEmpty()) {
            Component empty = Component.translatable("owquests.menu.crew_empty");
            g.drawString(font, empty, left + (PANEL_W - font.width(empty)) / 2, top + GRID_Y + 54, INK_SOFT, false);
            return;
        }
        scroll = Math.min(scroll, maxScroll(candidates));
        OWArenaFighter hovered = candidateAt(mouseX, mouseY);
        for (int slot = 0; slot < COLUMNS * ROWS; slot++) {
            int index = scroll * COLUMNS + slot;
            if (index >= candidates.size()) break;
            OWArenaFighter fighter = candidates.get(index);
            renderCell(g, fighter, gridX() + slot % COLUMNS * (CELL + GAP), top + GRID_Y + slot / COLUMNS * (CELL + GAP), fighter == hovered);
        }
        int rows = maxScroll(candidates) + ROWS;
        if (rows > ROWS) {
            int track = ROWS * (CELL + GAP) - GAP;
            int size = Math.max(8, track * ROWS / rows);
            int y = top + GRID_Y + (track - size) * scroll / (rows - ROWS);
            g.fill(left + PANEL_W - 9, y, left + PANEL_W - 7, y + size, 0xFF6A6A6A);
        }
        if (hovered != null) {
            g.renderTooltip(font, Component.literal(hovered.name()).append(" - ").append(Component.translatable("tooltip.lvl", hovered.level())), mouseX, mouseY);
        }
    }

    private void renderCell(GuiGraphics g, OWArenaFighter fighter, int x, int y, boolean hovered) {
        boolean selected = chosen.contains(fighter.entityUuid());
        boolean full = !selected && chosen.size() >= OWExpeditionCrew.MAX;
        g.fill(x, y, x + CELL, y + CELL, 0xFF373737);
        g.fill(x + 1, y + 1, x + CELL, y + CELL, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, hovered ? 0xFFA8A8A8 : 0xFF8B8B8B);
        LivingEntity preview = previews.computeIfAbsent(fighter.entityUuid(), id -> createPreview(fighter));
        if (preview != null) {
            OWPreviewFrame frame = frames.computeIfAbsent(fighter.entityUuid(), id -> OWPreviewFrame.measure(preview));
            int scale = Math.max(1, (int) (CELL * 0.84F / frame.span()));
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 1, y + 1, x + CELL - 1, y + CELL - 1, scale, frame.offset(),
                    x + CELL * 1.4F, y + CELL * 0.35F, preview);
        }
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 300.0F);
        if (full) g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, 0x90606060);
        if (selected) {
            g.renderOutline(x, y, CELL, CELL, 0xFF3F9A2E);
            g.renderOutline(x + 1, y + 1, CELL - 2, CELL - 2, 0xFF6CC24A);
            g.blit(OWStoryQuestScreen.ICONS, x + CELL - 15, y + CELL - 14, 16, 0, 12, 11, 64, 32);
        }
        g.pose().popPose();
    }

    private static @Nullable LivingEntity createPreview(OWArenaFighter fighter) {
        Minecraft mc = Minecraft.getInstance();
        ResourceLocation id = ResourceLocation.tryParse(fighter.entityTypeId());
        if (mc.level == null || id == null) return null;
        if (!(BuiltInRegistries.ENTITY_TYPE.getOptional(id).map(type -> type.create(mc.level)).orElse(null) instanceof LivingEntity living)) return null;
        if (living instanceof OWEntity creature) {
            creature.setVariant(creature, fighter.typeVariant());
            creature.changeSkinSilent(fighter.skinIndex());
            creature.setLevel(fighter.level());
        }
        return living;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
