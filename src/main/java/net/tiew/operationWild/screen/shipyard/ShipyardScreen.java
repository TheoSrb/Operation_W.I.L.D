package net.tiew.operationWild.screen.shipyard;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.entity.misc.Submarine;

import java.util.ArrayList;
import java.util.List;

public class ShipyardScreen extends AbstractContainerScreen<ShipyardMenu> {

    private static final ResourceLocation VANILLA = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int WIDTH = 256;
    private static final int HEIGHT = 236;
    private static final int FRAME_WIDTH = 176;
    private static final int FRAME_HEIGHT = 222;
    private static final int CORNER = 4;
    private static final int TAB_X = 8;
    private static final int TAB_Y = 18;
    private static final int TAB_WIDTH = 74;
    private static final int TAB_SPACING = 22;
    private static final int PREVIEW_X = 86;
    private static final int PREVIEW_Y = 18;
    private static final int PREVIEW_WIDTH = 92;
    private static final int PREVIEW_HEIGHT = 96;
    private static final int LIST_X = 182;
    private static final int LIST_Y = 18;
    private static final int ROW_HEIGHT = 19;
    private static final int BUTTON_Y = 118;
    private static final int LABEL = 0x404040;
    private static final int ENOUGH = 0x1E7A1E;
    private static final int MISSING = 0xB02020;
    private static final int HIGHLIGHT = 0x6040E040;

    private static int lastSelected;

    private final List<Button> tabs = new ArrayList<>();
    private final Submarine[] previews = new Submarine[ShipyardRecipe.values().length];
    private Button buildButton;
    private Component buildHint;
    private int selected;

    public ShipyardScreen(ShipyardMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
        this.inventoryLabelX = ShipyardMenu.INVENTORY_X;
        this.inventoryLabelY = ShipyardMenu.INVENTORY_Y - 11;
        this.selected = lastSelected;
    }

    @Override
    protected void init() {
        super.init();
        tabs.clear();
        for (ShipyardRecipe recipe : ShipyardRecipe.values()) {
            int index = recipe.ordinal();
            tabs.add(addRenderableWidget(Button.builder(recipe.type().getDescription(), button -> select(index))
                    .bounds(leftPos + TAB_X, topPos + TAB_Y + index * TAB_SPACING, TAB_WIDTH, 20).build()));
        }
        buildButton = addRenderableWidget(Button.builder(Component.translatable("shipyard.build"), button -> {
            if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, selected);
        }).bounds(leftPos + TAB_X, topPos + BUTTON_Y, WIDTH - TAB_X * 2, 20).build());
        buildHint = null;
        refresh();
    }

    private void select(int index) {
        selected = index;
        lastSelected = index;
        refresh();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private ShipyardRecipe recipe() {
        return ShipyardRecipe.values()[selected];
    }

    private void refresh() {
        if (minecraft == null || minecraft.player == null) return;
        if (!menu.isUnlocked(recipe())) selected = ShipyardRecipe.SEABUG.ordinal();
        int row = 0;
        for (int index = 0; index < tabs.size(); index++) {
            Button tab = tabs.get(index);
            tab.visible = menu.isUnlocked(ShipyardRecipe.values()[index]);
            tab.active = index != selected;
            if (tab.visible) tab.setY(topPos + TAB_Y + row++ * TAB_SPACING);
        }
        boolean creative = minecraft.player.isCreative();
        boolean affordable = creative || recipe().isAffordable(minecraft.player.getInventory());
        boolean water = menu.hasWaterFor(recipe());
        buildButton.active = affordable && water;
        Component hint = !water ? Component.translatable("shipyard.noWater").withStyle(ChatFormatting.RED)
                : !affordable ? Component.translatable("shipyard.notEnough").withStyle(ChatFormatting.RED)
                : creative ? Component.translatable("shipyard.creative").withStyle(ChatFormatting.GRAY)
                : Component.translatable("shipyard.ready").withStyle(ChatFormatting.GREEN);
        if (!hint.equals(buildHint)) {
            buildHint = hint;
            buildButton.setTooltip(Tooltip.create(hint));
        }
    }

    private Submarine preview() {
        if (previews[selected] == null && minecraft.level != null) {
            previews[selected] = recipe().type().create(minecraft.level);
        }
        return previews[selected];
    }

    private void drawFrame(GuiGraphics graphics, int x, int y, int width, int height) {
        int right = x + width - CORNER;
        int bottom = y + height - CORNER;
        int innerWidth = width - CORNER * 2;
        int innerHeight = height - CORNER * 2;
        graphics.fill(x + CORNER, y + CORNER, right, bottom, 0xFFC6C6C6);
        graphics.blit(VANILLA, x, y, 0, 0, CORNER, CORNER);
        graphics.blit(VANILLA, right, y, FRAME_WIDTH - CORNER, 0, CORNER, CORNER);
        graphics.blit(VANILLA, x, bottom, 0, FRAME_HEIGHT - CORNER, CORNER, CORNER);
        graphics.blit(VANILLA, right, bottom, FRAME_WIDTH - CORNER, FRAME_HEIGHT - CORNER, CORNER, CORNER);
        graphics.blit(VANILLA, x + CORNER, y, innerWidth, CORNER, CORNER, 0, 1, CORNER, 256, 256);
        graphics.blit(VANILLA, x + CORNER, bottom, innerWidth, CORNER, CORNER, FRAME_HEIGHT - CORNER, 1, CORNER, 256, 256);
        graphics.blit(VANILLA, x, y + CORNER, CORNER, innerHeight, 0, CORNER, CORNER, 1, 256, 256);
        graphics.blit(VANILLA, right, y + CORNER, CORNER, innerHeight, FRAME_WIDTH - CORNER, CORNER, CORNER, 1, 256, 256);
    }

    private void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.blit(VANILLA, x - 1, y - 1, 7, 17, 18, 18);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawFrame(graphics, leftPos, topPos, WIDTH, HEIGHT);
        for (Slot slot : menu.slots) drawSlot(graphics, leftPos + slot.x, topPos + slot.y);
        for (int row = 0; row < recipe().costs().size(); row++) drawSlot(graphics, leftPos + LIST_X + 1, topPos + LIST_Y + 1 + row * ROW_HEIGHT);
        int x = leftPos + PREVIEW_X;
        int y = topPos + PREVIEW_Y;
        graphics.fill(x, y, x + PREVIEW_WIDTH, y + PREVIEW_HEIGHT, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + PREVIEW_WIDTH, y + PREVIEW_HEIGHT, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + PREVIEW_WIDTH - 1, y + PREVIEW_HEIGHT - 1, 0xFF000000);
        Submarine submarine = preview();
        if (submarine != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 1, y + 1, x + PREVIEW_WIDTH - 1, y + PREVIEW_HEIGHT - 1,
                    submarine.getPreviewScale() * 3 / 2, 0.0f, mouseX, mouseY, submarine);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (minecraft.player == null) return;
        ShipyardRecipe.Cost hovered = null;
        int row = 0;
        for (ShipyardRecipe.Cost cost : recipe().costs()) {
            int x = leftPos + LIST_X + 1;
            int y = topPos + LIST_Y + 1 + row++ * ROW_HEIGHT;
            graphics.renderItem(new ItemStack(cost.item()), x, y);
            int held = Math.min(cost.held(minecraft.player.getInventory()), cost.count());
            graphics.drawString(font, held + "/" + cost.count(), x + 21, y + 4, held >= cost.count() ? ENOUGH : MISSING, false);
            if (mouseX >= x - 1 && mouseX < leftPos + WIDTH - 6 && mouseY >= y - 1 && mouseY < y + 17) hovered = cost;
        }
        if (hovered != null) {
            for (Slot slot : menu.slots) {
                if (!slot.getItem().is(hovered.item())) continue;
                graphics.fill(leftPos + slot.x, topPos + slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, 200, HIGHLIGHT);
            }
            graphics.renderComponentTooltip(font, materialTooltip(hovered), mouseX, mouseY);
        } else if (isHovering(PREVIEW_X, PREVIEW_Y, PREVIEW_WIDTH, PREVIEW_HEIGHT, mouseX, mouseY) && preview() != null) {
            graphics.renderComponentTooltip(font, vehicleTooltip(preview()), mouseX, mouseY);
        } else {
            renderTooltip(graphics, mouseX, mouseY);
        }
    }

    private List<Component> materialTooltip(ShipyardRecipe.Cost cost) {
        int missing = cost.count() - cost.held(minecraft.player.getInventory());
        return List.of(new ItemStack(cost.item()).getHoverName(), missing > 0
                ? Component.translatable("shipyard.missing", missing).withStyle(ChatFormatting.RED)
                : Component.translatable("shipyard.complete").withStyle(ChatFormatting.GREEN));
    }

    private List<Component> vehicleTooltip(Submarine submarine) {
        return List.of(submarine.getType().getDescription(),
                Component.translatable("submarine.tooltip.depth", submarine.getMaxDepth()).withStyle(ChatFormatting.AQUA),
                Component.translatable("shipyard.batteries", submarine.getBatteryCount()).withStyle(ChatFormatting.GRAY),
                Component.translatable("shipyard.hold", submarine.getHoldRows() * Submarine.HOLD_COLUMNS).withStyle(ChatFormatting.GRAY));
    }
}
