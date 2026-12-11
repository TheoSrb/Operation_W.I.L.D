package net.tiew.operationWild.screen.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.SlothDeathGiveUpPacket;

public class SlothDeathRewindScreen extends Screen {

    private static final int BUTTON_DELAY_TICKS = 20;

    private final Component cause;
    private final int totalTicks;
    private final long openedAt;
    private Button respawnButton;
    private Button titleButton;
    private int age = 0;
    private boolean gaveUp = false;
    private boolean triggered = false;

    private SlothDeathRewindScreen(Component cause, int totalTicks) {
        super(Component.translatable("deathScreen.title"));
        this.cause = cause;
        this.totalTicks = totalTicks;
        this.openedAt = System.currentTimeMillis();
    }

    public static void receive(int ticks, Component message) {
        Minecraft mc = Minecraft.getInstance();
        if (ticks <= 0) {
            if (mc.screen instanceof SlothDeathRewindScreen) mc.setScreen(null);
            return;
        }
        mc.setScreen(new SlothDeathRewindScreen(message, ticks));
    }

    private int buttonsTop() {
        return this.height / 4 + 72;
    }

    @Override
    protected void init() {
        int top = buttonsTop();
        this.respawnButton = this.addRenderableWidget(Button.builder(Component.translatable("deathScreen.respawn"), button -> giveUp(false))
                .bounds(this.width / 2 - 100, top, 200, 20).build());
        this.titleButton = this.addRenderableWidget(Button.builder(Component.translatable("deathScreen.titleScreen"), button -> giveUp(true))
                .bounds(this.width / 2 - 100, top + 24, 200, 20).build());
        setButtonsActive(age >= BUTTON_DELAY_TICKS && !gaveUp && !triggered);
    }

    private void setButtonsActive(boolean active) {
        if (respawnButton != null) respawnButton.active = active;
        if (titleButton != null) titleButton.active = active;
    }

    private void giveUp(boolean toTitle) {
        if (gaveUp || triggered) return;
        gaveUp = true;
        setButtonsActive(false);
        OWNetworkHandler.sendToServer(new SlothDeathGiveUpPacket(false));
        if (!toTitle || this.minecraft == null) return;
        if (this.minecraft.level != null) this.minecraft.level.disconnect();
        this.minecraft.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
        this.minecraft.setScreen(new TitleScreen());
    }

    @Override
    public void tick() {
        super.tick();
        age++;
        if (age == BUTTON_DELAY_TICKS && !gaveUp && !triggered) setButtonsActive(true);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fillGradient(0, 0, this.width, this.height, 0x60500000, 0xA0803030);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(2.0f, 2.0f, 2.0f);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2 / 2, 30, 0xFFFFFF);
        guiGraphics.pose().popPose();
        guiGraphics.drawCenteredString(this.font, this.cause, this.width / 2, 85, 0xFFFFFF);

        if (gaveUp || triggered) return;
        long elapsedMs = System.currentTimeMillis() - openedAt;
        int seconds = Math.max(0, (int) Math.ceil((totalTicks * 50L - elapsedMs) / 1000.0));
        Component key = net.tiew.operationWild.core.OWKeysBinding.OW_ATTACK_1.getTranslatedKeyMessage().copy()
                .withStyle(net.minecraft.ChatFormatting.BOLD);
        float pulse = 0.7f + 0.3f * (float) Math.abs(Math.sin(elapsedMs / 300.0));
        int alpha = Math.max(60, Math.round(255 * pulse));
        guiGraphics.drawCenteredString(this.font, Component.translatable("screen.ow.sloth_rewind.prompt", key, seconds),
                this.width / 2, 100, (alpha << 24) | 0xFFD86B);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!gaveUp && !triggered && net.tiew.operationWild.core.OWKeysBinding.OW_ATTACK_1.matches(keyCode, scanCode)) {
            triggered = true;
            setButtonsActive(false);
            OWNetworkHandler.sendToServer(new SlothDeathGiveUpPacket(true));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
