package net.tiew.operationWild.screen.entity.submarine;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.Submarine;

@OnlyIn(Dist.CLIENT)
public class SubmarineInventoryScreen extends AbstractContainerScreen<SubmarineInventoryMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/submarine_inventory_gui.png");

    private static final int FOOTER_V = 129;
    private static final int FOOTER_HEIGHT = 96;
    private static final int LABEL_COLOR = 0x404040;

    private static final int SPRITES_U = 176;
    private static final int GAUGE_V = 18;
    private static final int GAUGE_FILL_V = 150;
    private static final int GAUGE_COLORS = 5;
    private static final int GAUGE_SPRITE_WIDTH = 52;
    private static final int GAUGE_HEIGHT = 10;
    private static final int GAUGE_Y = 38;
    private static final int BOLT_V = 38;
    private static final int BOLT_WIDTH = 7;
    private static final int BOLT_HEIGHT = 10;
    private static final int ENERGY_Y = 22;
    private static final int MODULE_PANEL_V = 48;
    private static final int ARM_PANEL_V = 204;

    private static final int TAB_X = 173;
    private static final int TAB_WIDTH = 22;
    private static final int TAB_HEIGHT = 24;
    private static final int TAB_SPACING = 27;
    private static final int TAB_V = 100;

    private static final int PREVIEW_X = 8;
    private static final int PREVIEW_Y = 18;
    private static final int PREVIEW_SIZE = 52;

    private final Submarine submarine;

    public SubmarineInventoryScreen(SubmarineInventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.submarine = menu.getSubmarine();
        this.imageHeight = menu.holdBottom() + FOOTER_HEIGHT + 1;
        this.inventoryLabelY = menu.holdBottom() + 3;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, menu.holdBottom());
        graphics.blit(TEXTURE, leftPos, topPos + menu.holdBottom(), 0, FOOTER_V, imageWidth, FOOTER_HEIGHT);

        graphics.blit(TEXTURE, leftPos + SubmarineInventoryMenu.MODULE_PANEL_X, topPos, SPRITES_U, MODULE_PANEL_V,
                SubmarineInventoryMenu.MODULE_PANEL_SIZE, SubmarineInventoryMenu.MODULE_PANEL_SIZE);

        if (submarine.getArmSlots() > 0) {
            graphics.blit(TEXTURE, leftPos + SubmarineInventoryMenu.ARM_PANEL_X, topPos, SPRITES_U, ARM_PANEL_V,
                    SubmarineInventoryMenu.ARM_PANEL_WIDTH, SubmarineInventoryMenu.ARM_PANEL_HEIGHT);
        }

        renderTabs(graphics);

        int batteries = submarine.getBatteryCount();
        for (int slot = 0; slot < batteries; slot++) {
            renderBattery(graphics, slot, batteries);
        }

        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                leftPos + PREVIEW_X, topPos + PREVIEW_Y, leftPos + PREVIEW_X + PREVIEW_SIZE, topPos + PREVIEW_Y + PREVIEW_SIZE,
                submarine.getPreviewScale(), 0.0f, mouseX, mouseY, submarine);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        boolean onModulePanel = isHovering(SubmarineInventoryMenu.MODULE_PANEL_X, 0,
                SubmarineInventoryMenu.MODULE_PANEL_SIZE, SubmarineInventoryMenu.MODULE_PANEL_SIZE, mouseX, mouseY);
        boolean onArmPanel = submarine.getArmSlots() > 0 && isHovering(SubmarineInventoryMenu.ARM_PANEL_X, 0,
                SubmarineInventoryMenu.ARM_PANEL_WIDTH, SubmarineInventoryMenu.ARM_PANEL_HEIGHT, mouseX, mouseY);
        return !onModulePanel && !onArmPanel && tabAt(mouseX, mouseY) < 0 && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }

    private void renderTabs(GuiGraphics graphics) {
        if (!submarine.hasExtraHold()) return;
        for (int page = 0; page < SubmarineInventoryMenu.HOLD_PAGES; page++) {
            boolean selected = menu.getHoldPage() == page;
            int x = leftPos + TAB_X;
            int y = topPos + SubmarineInventoryMenu.HOLD_Y + page * TAB_SPACING;
            graphics.blit(TEXTURE, x, y, SPRITES_U, TAB_V + (selected ? 0 : TAB_HEIGHT), TAB_WIDTH, TAB_HEIGHT);
            graphics.drawString(font, String.valueOf(page + 1), x + (selected ? 8 : 9), y + 8, LABEL_COLOR, false);
        }
    }

    private int tabAt(double mouseX, double mouseY) {
        if (!submarine.hasExtraHold()) return -1;
        for (int page = 0; page < SubmarineInventoryMenu.HOLD_PAGES; page++) {
            if (isHovering(TAB_X + 3, SubmarineInventoryMenu.HOLD_Y + page * TAB_SPACING, TAB_WIDTH - 3, TAB_HEIGHT, mouseX, mouseY)) return page;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int page = tabAt(mouseX, mouseY);
        if (page < 0) return super.mouseClicked(mouseX, mouseY, button);
        if (page != menu.getHoldPage()) {
            menu.setHoldPage(page);
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, page);
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
        return true;
    }

    private void renderBattery(GuiGraphics graphics, int slot, int batteries) {
        int slotX = leftPos + SubmarineInventoryMenu.batterySlotX(slot, batteries);
        graphics.blit(TEXTURE, slotX, topPos + SubmarineInventoryMenu.BATTERY_SLOT_Y, SPRITES_U, 0, SubmarineInventoryMenu.SLOT_SIZE, SubmarineInventoryMenu.SLOT_SIZE);

        int gaugeX = leftPos + SubmarineInventoryMenu.batteryCellX(slot, batteries) + 1;
        int gaugeY = topPos + GAUGE_Y;
        int width = SubmarineInventoryMenu.BATTERY_AREA_WIDTH / batteries - 2;
        graphics.blit(TEXTURE, gaugeX, gaugeY, SPRITES_U, GAUGE_V, width - 1, GAUGE_HEIGHT);
        graphics.blit(TEXTURE, gaugeX + width - 1, gaugeY, SPRITES_U + GAUGE_SPRITE_WIDTH - 1, GAUGE_V, 1, GAUGE_HEIGHT);

        float charge = submarine.getBatteryCharge(slot);
        int fill = Mth.ceil((width - 2) * charge);
        int color = Mth.clamp((int) ((1.0f - charge) * GAUGE_COLORS), 0, GAUGE_COLORS - 1);
        graphics.blit(TEXTURE, gaugeX + 1, gaugeY + 1, SPRITES_U + 1, GAUGE_FILL_V + color * GAUGE_HEIGHT + 1, fill, GAUGE_HEIGHT - 2);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);

        String energy = Mth.ceil(submarine.getStoredEnergy()) + "%";
        int textX = SubmarineInventoryMenu.BATTERY_AREA_X + SubmarineInventoryMenu.BATTERY_AREA_WIDTH - 1 - font.width(energy);
        graphics.drawString(font, energy, textX, ENERGY_Y + 1, LABEL_COLOR, false);
        graphics.blit(TEXTURE, textX - BOLT_WIDTH - 2, ENERGY_Y, SPRITES_U, BOLT_V, BOLT_WIDTH, BOLT_HEIGHT);
    }
}
