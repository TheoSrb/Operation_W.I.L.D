package net.tiew.operationWild.screen.manuscript;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientArenaReward;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.event.ClientEvents;
import net.tiew.operationWild.gui.OWArenaChestOpening;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.ManuscriptActionPacket;
import net.tiew.operationWild.networking.packets.to_server.OpenTribeMenuPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class OWManuscriptScreen extends Screen {

    private static final int TAB_X = 440;
    private static final int TAB_VISIBLE_X = 445;
    private static final int TAB_Y = 14;
    private static final int TAB_W = 34;
    private static final int TAB_H = 19;
    private static final int TAB_GAP = 1;
    private static final int TAB_LIFT = 4;
    private static final int MARK_X = 5;
    private static final int MARK_VISIBLE = 24;
    private static final int MARK_CENTER = 10;
    private static final int VEIL = 0xA0000000;
    private static final float OPENING_SECONDS = 1.7F;
    private static final float TURN_SECONDS = 0.5F;
    private static final float LEAF_SECONDS = 0.09F;
    private static final int MAX_LEAVES = 3;
    private static final float SETTLING_SECONDS = 0.35F;
    private static final double SWAY_ATTACK = 0.75D;
    private static final double PARALLAX = 0.45D;
    private static final double MAX_PARALLAX = 120.0D;
    private static final double NOWHERE = -1.0E6D;
    private static final float MAX_FRAME_SECONDS = 0.1F;
    private static final float CHEST_DEPTH = 600.0F;

    private final OWManuscriptFigures figures = new OWManuscriptFigures();
    private final OWArenaChestOpening chest = new OWArenaChestOpening();
    private final OWManuscriptSection entry;
    private OWManuscriptSection section;
    private @Nullable OWManuscriptNote note;
    private boolean forward = true;
    private OWManuscriptChapter chapter;
    private OWManuscriptSpecies selected = OWManuscriptSpecies.all().getFirst();
    private final OWManuscriptVolume volume = new OWManuscriptVolume();
    private @Nullable OWManuscriptChapter previous;
    private @Nullable RenderTarget before;
    private @Nullable RenderTarget after;
    private boolean captured;
    private int leaves = 1;
    private int swayDirection = 1;
    private float turning = 1.0F;
    private float swaying = 1.0F;
    private float opening;
    private long lastFrame = Util.getMillis();
    private float pixels = 1.0F;
    private float scale = 1.0F;
    private float originX;
    private float originY;

    public OWManuscriptScreen() {
        this(OWManuscriptSection.HOME);
    }

    public OWManuscriptScreen(OWManuscriptSection entry) {
        super(Component.translatable("ow.manuscript.title"));
        this.entry = entry;
        this.section = entry;
        this.chapter = entry.open(this);
        see(entry);
        ClientEvents.isNotifiedOWBook = false;
        OWNetworkHandler.sendToServer(ManuscriptActionPacket.open());
        OWNetworkHandler.sendToServer(new OpenTribeMenuPacket());
        OWNetworkHandler.sendToServer(new StoryQuestActionPacket(StoryQuestActionPacket.Action.OPEN, OWStoryQuest.offered().getFirst()));
    }

    OWManuscriptFigures figures() {
        return figures;
    }

    OWManuscriptSpecies selected() {
        return selected;
    }

    void select(OWManuscriptSpecies species) {
        selected = species;
    }

    void open(OWManuscriptSection target) {
        if (target == OWManuscriptSection.SETTINGS) {
            ModList.get().getModContainerById(OperationWild.MOD_ID)
                    .ifPresent(container -> Minecraft.getInstance().setScreen(new ConfigurationScreen(container, this)));
            return;
        }
        see(target);
        int distance = target.ordinal() - section.ordinal();
        section = target;
        turn(target.open(this), Mth.clamp(Math.abs(distance), 1, MAX_LEAVES), distance > 0);
    }

    private static void see(OWManuscriptSection target) {
        if (target == OWManuscriptSection.TRIBE) OWClientManuscript.markAllSeen(OWManuscriptLedger.NEWS_TRIBE);
        if (target == OWManuscriptSection.QUESTS) OWClientManuscript.markAllSeen(OWManuscriptLedger.NEWS_QUEST);
    }

    void leaf(OWManuscriptChapter target, boolean onwards) {
        turn(target, 1, onwards);
    }

    private void turn(OWManuscriptChapter target, int thickness, boolean onwards) {
        previous = chapter;
        chapter = target;
        leaves = thickness;
        forward = onwards;
        captured = false;
        turning = 0.0F;
        swaying = 0.0F;
        swayDirection = onwards ? -1 : 1;
        note = null;
        playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F);
    }

    void ask(OWManuscriptNote question) {
        note = question;
    }

    void openChest(boolean tribeChest, OWArena.Chest expected) {
        chest.begin(tribeChest, expected);
    }

    void shut() {
        Minecraft.getInstance().setScreen(null);
    }

    void playSound(SoundEvent sound, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
    }

    void clickSound() {
        playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F);
    }

    private void layout() {
        Window window = Minecraft.getInstance().getWindow();
        float fit = Math.min(window.getWidth() / (float) OWManuscriptCanvas.WIDTH, window.getHeight() / (float) OWManuscriptCanvas.HEIGHT);
        pixels = fit >= 2.0F ? Mth.floor(fit) : fit;
        scale = (float) (pixels / window.getGuiScale());
        originX = Math.round((window.getWidth() - OWManuscriptCanvas.WIDTH * pixels) / 2.0F) / (float) window.getGuiScale();
        originY = Math.round((window.getHeight() - OWManuscriptCanvas.HEIGHT * pixels) / 2.0F + OWManuscriptCanvas.MARGIN_TOP * pixels) / (float) window.getGuiScale();
    }

    private double canvasX(double mouseX) {
        return (mouseX - originX) / scale;
    }

    private double canvasY(double mouseY) {
        return (mouseY - originY) / scale;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, VEIL);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        layout();
        long now = Util.getMillis();
        float seconds = Math.min(MAX_FRAME_SECONDS, (now - lastFrame) / 1000.0F);
        lastFrame = now;
        opening = Math.min(1.0F, opening + seconds / OPENING_SECONDS);
        float turnSeconds = TURN_SECONDS + (leaves - 1) * LEAF_SECONDS;
        turning = Math.min(1.0F, turning + seconds / turnSeconds);
        swaying = Math.min(1.0F, swaying + seconds / (turnSeconds + SETTLING_SECONDS));
        if (turning >= 1.0F) previous = null;
        OWManuscriptChapter relay = opening >= 1.0F && previous == null ? chapter.relay() : null;
        if (relay != null) leaf(relay, true);
        Window window = Minecraft.getInstance().getWindow();
        double x = canvasX(Minecraft.getInstance().mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
        double y = canvasY(Minecraft.getInstance().mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
        volume.look(parallax(x - OWManuscriptCanvas.WIDTH / 2.0D), parallax(y - OWManuscriptCanvas.HEIGHT / 2.0D));
        g.flush();
        if (opening < 1.0F) renderOpening(g, seconds);
        else if (!chest.active() || chest.settling()) renderOpen(g, new OWManuscriptCanvas(g, font, pixels, x, y), mouseX, mouseY, seconds);
        if (!chest.active()) return;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, CHEST_DEPTH);
        chest.render(g, width, height);
        g.pose().popPose();
    }

    private static float parallax(double offset) {
        return (float) Mth.clamp(offset * PARALLAX, -MAX_PARALLAX, MAX_PARALLAX);
    }

    private void renderOpening(GuiGraphics g, float seconds) {
        after = capture(g, after, chapter, seconds);
        volume.renderOpening(originX, originY, scale, paper(after), opening);
    }

    private void renderOpen(GuiGraphics g, OWManuscriptCanvas canvas, int mouseX, int mouseY, float seconds) {
        boolean turned = previous == null;
        if (!turned) {
            if (!captured) before = capture(g, before, previous, 0.0F);
            captured = true;
            after = capture(g, after, chapter, seconds);
        }
        float progress = turned ? 1.0F : turning;
        double swing = Math.sin(Math.PI * Math.pow(swaying, SWAY_ATTACK));
        Matrix4f sway = volume.sway(swaying >= 1.0F ? 0.0F : (float) (swayDirection * swing * swing));
        volume.renderBinding(originX, originY, scale);
        if (section != OWManuscriptSection.HOME) {
            pushCanvas(g);
            g.pose().mulPose(sway);
            renderTabs(canvas);
            renderMarks(canvas);
            g.pose().popPose();
            g.flush();
        }
        if (turned) {
            volume.renderPages(originX, originY, scale, OWManuscriptVolume.parchment(), OWManuscriptVolume.parchment());
            pushCanvas(g);
            g.pose().mulPose(sway);
            chapter.render(note == null ? canvas : new OWManuscriptCanvas(g, font, pixels, NOWHERE, NOWHERE), seconds);
            if (note != null) note.render(canvas);
            g.pose().popPose();
            canvas.renderTooltip(mouseX, mouseY);
        } else {
            volume.renderTurn(originX, originY, scale, paper(before), paper(after), leaves,
                    forward, progress);
        }
    }

    private void pushCanvas(GuiGraphics g) {
        g.pose().pushPose();
        g.pose().translate(originX, originY, 0.0F);
        g.pose().scale(scale, scale, scale);
    }

    private RenderTarget capture(GuiGraphics g, @Nullable RenderTarget target, OWManuscriptChapter content, float seconds) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (target == null || target.width != main.width || target.height != main.height) {
            if (target != null) target.destroyBuffers();
            target = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
            target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        }
        g.flush();
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        pushCanvas(g);
        g.blit(OWManuscriptVolume.TEXTURE, OWManuscriptVolume.SPINE - OWManuscriptVolume.PAGE_W, OWManuscriptVolume.PAGE_TOP,
                OWManuscriptVolume.PAGE_W * 2, OWManuscriptVolume.PAGE_H, 0.0F, 0.0F,
                OWManuscriptVolume.PAGE_TEXELS_W, OWManuscriptVolume.PAGE_TEXELS_H, OWManuscriptVolume.ATLAS, OWManuscriptVolume.ATLAS);
        content.render(new OWManuscriptCanvas(g, font, pixels, NOWHERE, NOWHERE), seconds);
        g.pose().popPose();
        g.flush();
        main.bindWrite(true);
        return target;
    }

    private OWManuscriptVolume.Paper paper(RenderTarget target) {
        double gui = Minecraft.getInstance().getWindow().getGuiScale();
        return OWManuscriptVolume.captured(target, (float) (originX * gui), (float) (originY * gui), pixels);
    }

    private void finishTurn() {
        opening = 1.0F;
        turning = 1.0F;
        previous = null;
    }

    @Override
    public void removed() {
        finishTurn();
        chest.close();
        OWClientArenaReward.clear();
        if (before != null) before.destroyBuffers();
        if (after != null) after.destroyBuffers();
        before = null;
        after = null;
    }

    private void renderTabs(OWManuscriptCanvas canvas) {
        for (OWManuscriptSection tab : OWManuscriptSection.values()) {
            int y = tabY(tab);
            boolean hovered = isOverTab(canvas.mouseX, canvas.mouseY, tab);
            int lift = tab == section || hovered ? TAB_LIFT : 0;
            canvas.button(TAB_X, y, TAB_W - TAB_LIFT + lift, TAB_H, tab == section || hovered);
            int x = TAB_X + 12 + lift;
            tab.icon().draw(canvas, x + 8.0F, y + TAB_H / 2.0F, 16.0F);
            if (tab.hasNews()) canvas.alert(x + 13, y + 1);
            if (hovered) canvas.tooltip(tab.label());
        }
    }

    private void renderMarks(OWManuscriptCanvas canvas) {
        List<OWManuscriptMark> marks = chapter.marks();
        for (int i = 0; i < marks.size(); i++) {
            OWManuscriptMark mark = marks.get(i);
            boolean lit = mark.selected() || isOverMark(canvas.mouseX, canvas.mouseY, i);
            int x = lit ? MARK_X - TAB_LIFT : MARK_X;
            canvas.button(x, markY(i), TAB_W, TAB_H, lit);
            mark.icon().draw(canvas, x + MARK_CENTER, markY(i) + TAB_H / 2.0F, 16.0F);
            if (mark.alert()) canvas.alert(x + MARK_CENTER + 5, markY(i) + 1);
            if (isOverMark(canvas.mouseX, canvas.mouseY, i)) canvas.tooltip(mark.label());
        }
    }

    private static int markY(int index) {
        return TAB_Y + index * (TAB_H + TAB_GAP);
    }

    private static boolean isOverMark(double x, double y, int index) {
        return x >= MARK_X - TAB_LIFT && x < MARK_VISIBLE && y >= markY(index) && y < markY(index) + TAB_H;
    }

    private static int tabY(OWManuscriptSection tab) {
        return TAB_Y + tab.ordinal() * (TAB_H + TAB_GAP);
    }

    private static boolean isOverTab(double x, double y, OWManuscriptSection tab) {
        return x >= TAB_VISIBLE_X && x < TAB_X + TAB_W && y >= tabY(tab) && y < tabY(tab) + TAB_H;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);
        if (chest.active()) {
            chest.click();
            return true;
        }
        finishTurn();
        double x = canvasX(mouseX);
        double y = canvasY(mouseY);
        if (note != null) {
            answer(x, y);
            return true;
        }
        List<OWManuscriptMark> marks = chapter.marks();
        for (int i = 0; i < marks.size(); i++) {
            if (!isOverMark(x, y, i)) continue;
            if (!marks.get(i).selected()) marks.get(i).open().run();
            return true;
        }
        if (section != OWManuscriptSection.HOME) {
            for (OWManuscriptSection tab : OWManuscriptSection.values()) {
                if (!isOverTab(x, y, tab)) continue;
                if (tab != section) open(tab);
                return true;
            }
        }
        return chapter.grabBar(x, y) || chapter.click(x, y);
    }

    private void answer(double x, double y) {
        OWManuscriptNote asked = note;
        OWManuscriptCanvas canvas = new OWManuscriptCanvas(null, font, pixels, x, y);
        boolean accepted = asked.over(canvas, true) && canvas.affords(asked.price());
        if (!accepted && !asked.over(canvas, false)) return;
        note = null;
        clickSound();
        if (accepted) asked.action().run();
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        chapter.letGoBar();
        return chapter.release() || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (note != null || chest.active()) return true;
        if (chapter.pullBar(canvasY(mouseY))) return true;
        return chapter.drag(canvasX(mouseX), canvasY(mouseY), deltaX / scale);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (note != null || chest.active()) return true;
        return chapter.scroll(canvasX(mouseX), canvasY(mouseY), -(int) Math.signum(deltaY));
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (chest.active()) return true;
        if (key == GLFW.GLFW_KEY_ESCAPE) return super.keyPressed(key, scanCode, modifiers);
        if (note != null) return true;
        if (chapter.key(key, scanCode, modifiers) || chapter.typing()) return true;
        if (OWKeysBinding.OW_ENTITY_JOURNAL.matches(key, scanCode)
                || (section == OWManuscriptSection.TRIBE || section == entry && OWClientStoryQuests.isInside()) && OWKeysBinding.OW_TRIBE_MENU.matches(key, scanCode)
                || section == OWManuscriptSection.QUESTS && OWKeysBinding.OW_STORY_QUESTS.matches(key, scanCode)) {
            shut();
            return true;
        }
        return switch (key) {
            case GLFW.GLFW_KEY_LEFT -> chapter.arrow(-1, 0);
            case GLFW.GLFW_KEY_RIGHT -> chapter.arrow(1, 0);
            case GLFW.GLFW_KEY_UP -> chapter.arrow(0, -1);
            case GLFW.GLFW_KEY_DOWN -> chapter.arrow(0, 1);
            default -> super.keyPressed(key, scanCode, modifiers);
        };
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return note == null && chapter.typed(character, modifiers);
    }

    @Override
    public void onClose() {
        if (note != null) note = null;
        else if (chapter.back()) return;
        else if (section == OWManuscriptSection.HOME || section == entry) super.onClose();
        else open(OWManuscriptSection.HOME);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
