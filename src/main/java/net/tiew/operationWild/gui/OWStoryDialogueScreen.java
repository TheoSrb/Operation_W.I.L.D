package net.tiew.operationWild.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.StoryDialoguePacket;
import net.tiew.operationWild.networking.packets.to_server.StoryDialogueHeardPacket;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class OWStoryDialogueScreen extends Screen {

    private static final int MAX_WIDTH = 340;
    private static final int HEIGHT = 74;
    private static final int MARGIN = 14;
    private static final int PADDING = 10;
    private static final int LINE = 11;
    private static final float LETTERS_PER_TICK = 1.7F;
    private static final double REACH = 9.0;
    private static final int PANEL = 0xD8140F16;
    private static final int GOLD = 0xFFD9A441;
    private static final int DARK_GOLD = 0xFF7A5526;
    private static final int NAME = 0xFFF2C14E;
    private static final int TEXT = 0xFFEDE6DA;
    private static final int MUTED = 0xFF9C9288;

    private final StoryDialoguePacket dialogue;
    private int index;
    private int age;

    public OWStoryDialogueScreen(StoryDialoguePacket dialogue) {
        super(dialogue.name());
        this.dialogue = dialogue;
    }

    private String line() {
        return this.dialogue.lines().get(this.index).getString();
    }

    private int shown(float partialTick) {
        return Math.min(line().length(), (int) ((this.age + partialTick) * LETTERS_PER_TICK));
    }

    @Override
    public void tick() {
        Entity speaker = this.minecraft.level.getEntity(this.dialogue.speaker());
        if (speaker == null || this.minecraft.player.distanceTo(speaker) > REACH) {
            this.onClose();
            return;
        }
        boolean talking = shown(0.0F) < line().length();
        this.age++;
        if (talking && this.age % 9 == 1) this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.VILLAGER_AMBIENT, 0.7F + (this.age % 4) * 0.05F, 0.25F));
    }

    private void next() {
        if (shown(0.0F) < line().length()) {
            this.age = line().length();
            return;
        }
        this.age = 0;
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.1F));
        if (++this.index < this.dialogue.lines().size()) return;
        this.index = this.dialogue.lines().size() - 1;
        OWNetworkHandler.sendToServer(new StoryDialogueHeardPacket(this.dialogue.speaker()));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = Math.min(MAX_WIDTH, this.width - MARGIN * 2);
        int x = (this.width - w) / 2;
        int y = this.height - HEIGHT - MARGIN;
        g.fill(x, y, x + w, y + HEIGHT, PANEL);
        g.renderOutline(x, y, w, HEIGHT, DARK_GOLD);
        g.renderOutline(x + 2, y + 2, w - 4, HEIGHT - 4, 0x60D9A441);
        for (int corner = 0; corner < 4; corner++) {
            int cx = corner % 2 == 0 ? x - 1 : x + w - 3;
            int cy = corner < 2 ? y - 1 : y + HEIGHT - 3;
            g.fill(cx, cy, cx + 4, cy + 4, GOLD);
        }
        int nameWidth = this.font.width(this.title);
        g.fill(x + PADDING - 4, y - 8, x + PADDING + nameWidth + 4, y + 5, 0xFF1C1520);
        g.renderOutline(x + PADDING - 4, y - 8, nameWidth + 8, 13, GOLD);
        g.drawString(this.font, this.title, x + PADDING, y - 5, NAME, false);
        int left = shown(partialTick);
        List<FormattedText> rows = this.font.getSplitter().splitLines(line(), w - PADDING * 2, Style.EMPTY);
        for (int i = 0; i < rows.size() && left > 0; i++) {
            String row = rows.get(i).getString();
            String part = row.substring(0, Math.min(left, row.length()));
            g.drawString(this.font, Language.getInstance().getVisualOrder(FormattedText.of(part)), x + PADDING, y + 12 + i * LINE, TEXT, false);
            left -= row.length() + 1;
        }
        boolean done = shown(partialTick) >= line().length();
        Component hint = Component.translatable(done ? "owquests.dialogue.continue" : "owquests.dialogue.skip");
        if (done && this.age / 10 % 2 == 0 || !done) g.drawString(this.font, hint, x + w - PADDING - this.font.width(hint), y + HEIGHT - 13, MUTED, false);
        g.drawString(this.font, (this.index + 1) + " / " + this.dialogue.lines().size(), x + PADDING, y + HEIGHT - 13, MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        next();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER) {
            next();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
