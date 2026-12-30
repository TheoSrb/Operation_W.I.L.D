package net.tiew.operationWild.screen.upgrade;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.item.custom.SubmarineModuleItem;
import net.tiew.operationWild.screen.shipyard.ShipyardRecipe.Cost;

import java.util.ArrayList;
import java.util.List;

public class UpgradeTableScreen extends AbstractContainerScreen<UpgradeTableMenu> {

    private static final ResourceLocation VANILLA = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int WIDTH = 176;
    private static final int HEIGHT = 188;
    private static final int FRAME_HEIGHT = 222;
    private static final int CORNER = 4;
    private static final int DISPLAY_X = 33;
    private static final int DISPLAY_Y = 16;
    private static final int DISPLAY_WIDTH = 135;
    private static final int DISPLAY_HEIGHT = 25;
    private static final int[][] TINTS = {
            {0xFF22305E, 0xFF4A6CB0, 0xFFA8CCF0},
            {0xFF123F3C, 0xFF3DA378, 0xFFA8F0BC},
            {0xFF33185C, 0xFF8A5CC4, 0xFFD8BCF8},
            {0xFF4E1230, 0xFFBC4A52, 0xFFF4B49C},
            {0xFF2A2444, 0xFF787A9C, 0xFFD4DEEA}
    };
    private static final ResourceLocation GHOST = ResourceLocation.fromNamespaceAndPath("ow", "textures/item/upgrade_schematic.png");
    private static final int COST_X = 9;
    private static final int COST_Y = 46;
    private static final int COST_SPACING = 27;
    private static final int RESULT_X = 151;
    private static final int BUTTON_Y = 70;
    private static final int LABEL = 0x404040;
    private static final int ENOUGH = 0x40C040;
    private static final int MISSING = 0xFF5555;

    private Button craftButton;

    public UpgradeTableScreen(UpgradeTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
        this.inventoryLabelY = UpgradeTableMenu.INVENTORY_Y - 11;
    }

    @Override
    protected void init() {
        super.init();
        craftButton = addRenderableWidget(Button.builder(Component.translatable("upgrade_table.craft"), button -> {
            if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, UpgradeTableMenu.CRAFT_BUTTON);
        }).bounds(leftPos + 8, topPos + BUTTON_Y, WIDTH - 16, 20).build());
        refresh();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private void refresh() {
        if (craftButton == null || minecraft == null || minecraft.player == null) return;
        SubmarineModule module = menu.module();
        craftButton.active = module != null
                && (minecraft.player.isCreative() || UpgradeRecipes.isAffordable(module, minecraft.player.getInventory()));
    }

    private void drawFrame(GuiGraphics graphics, int x, int y) {
        int right = x + WIDTH - CORNER;
        int bottom = y + HEIGHT - CORNER;
        int innerWidth = WIDTH - CORNER * 2;
        int innerHeight = HEIGHT - CORNER * 2;
        graphics.fill(x + CORNER, y + CORNER, right, bottom, 0xFFC6C6C6);
        graphics.blit(VANILLA, x, y, 0, 0, CORNER, CORNER);
        graphics.blit(VANILLA, right, y, WIDTH - CORNER, 0, CORNER, CORNER);
        graphics.blit(VANILLA, x, bottom, 0, FRAME_HEIGHT - CORNER, CORNER, CORNER);
        graphics.blit(VANILLA, right, bottom, WIDTH - CORNER, FRAME_HEIGHT - CORNER, CORNER, CORNER);
        graphics.blit(VANILLA, x + CORNER, y, innerWidth, CORNER, CORNER, 0, 1, CORNER, 256, 256);
        graphics.blit(VANILLA, x + CORNER, bottom, innerWidth, CORNER, CORNER, FRAME_HEIGHT - CORNER, 1, CORNER, 256, 256);
        graphics.blit(VANILLA, x, y + CORNER, CORNER, innerHeight, 0, CORNER, CORNER, 1, 256, 256);
        graphics.blit(VANILLA, right, y + CORNER, CORNER, innerHeight, WIDTH - CORNER, CORNER, CORNER, 1, 256, 256);
    }

    private void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.blit(VANILLA, x - 1, y - 1, 7, 17, 18, 18);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawFrame(graphics, leftPos, topPos);
        for (Slot slot : menu.slots) if (slot.index != 36) drawSlot(graphics, leftPos + slot.x, topPos + slot.y);
        SubmarineModule module = menu.module();
        drawReader(graphics, module);
        drawDisplay(graphics, module);
        if (module == null) return;
        int count = UpgradeRecipes.costs(module).size();
        for (int index = 0; index < count; index++) drawSlot(graphics, leftPos + COST_X + index * COST_SPACING, topPos + COST_Y);
        drawSlot(graphics, leftPos + RESULT_X, topPos + COST_Y);
        graphics.drawString(font, "→", leftPos + RESULT_X - 15, topPos + COST_Y + 4, LABEL, false);
    }

    private int[] tint(SubmarineModule module) {
        if (module == null || module.getVehicles().size() > 1) return TINTS[0];
        return switch (module.getVehicles().getFirst()) {
            case "seabug" -> TINTS[1];
            case "seawraith" -> TINTS[2];
            case "seacrawler" -> TINTS[3];
            case "seatitan" -> TINTS[4];
            default -> TINTS[0];
        };
    }

    private void drawReader(GuiGraphics graphics, SubmarineModule module) {
        int x = leftPos + UpgradeTableMenu.SCHEMATIC_X;
        int y = topPos + UpgradeTableMenu.SCHEMATIC_Y;
        graphics.fill(x - 3, y - 4, x + 19, y + 21, 0xFF2A2444);
        graphics.fill(x - 2, y - 3, x + 18, y + 20, 0xFF787A9C);
        drawSlot(graphics, x, y);
        for (int pin = 0; pin < 6; pin++) {
            graphics.fill(x + 1 + pin * 3, y + 17, x + 3 + pin * 3, y + 19, module == null ? 0xFFA86A20 : 0xFFFFD23C);
        }
        if (module != null) return;
        RenderSystem.enableBlend();
        graphics.setColor(1.0f, 1.0f, 1.0f, 0.35f);
        graphics.blit(GHOST, x, y, 0, 0, 16, 16, 16, 16);
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
    }

    private void drawDisplay(GuiGraphics graphics, SubmarineModule module) {
        int[] tint = tint(module);
        int x = leftPos + DISPLAY_X;
        int y = topPos + DISPLAY_Y;
        graphics.fill(x, y, x + DISPLAY_WIDTH, y + DISPLAY_HEIGHT, 0xFF2A2444);
        graphics.fill(x + 1, y + 1, x + DISPLAY_WIDTH - 1, y + DISPLAY_HEIGHT - 1, tint[1]);
        graphics.fill(x + 2, y + 2, x + DISPLAY_WIDTH - 2, y + DISPLAY_HEIGHT - 2, tint[0]);
        for (int line = y + 3; line < y + DISPLAY_HEIGHT - 2; line += 3) {
            graphics.fill(x + 2, line, x + DISPLAY_WIDTH - 2, line + 1, 0x18FFFFFF);
        }
        graphics.fill(leftPos + UpgradeTableMenu.SCHEMATIC_X + 19, y + 12, x, y + 14, module == null ? 0xFF787A9C : 0xFFFFD23C);
    }

    private Component vehicles(SubmarineModule module) {
        MutableComponent line = Component.empty();
        for (String vehicle : module.getVehicles()) {
            if (!line.getSiblings().isEmpty()) line.append(" · ");
            line.append(Component.translatable("entity.ow." + vehicle));
        }
        return line;
    }

    private void drawFitted(GuiGraphics graphics, Component text, int y, int color, float maxScale) {
        float scale = Math.min(maxScale, (float) (DISPLAY_WIDTH - 10) / font.width(text));
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos + DISPLAY_X + 5, topPos + y, 0);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (minecraft.player == null) return;
        SubmarineModule module = menu.module();
        int[] tint = tint(module);
        if (module == null) {
            drawFitted(graphics, Component.translatable("upgrade_table.insert"), DISPLAY_Y + 9, tint[2], 1.0f);
        } else {
            drawFitted(graphics, SubmarineModuleItem.iconOf(module).getHoverName(), DISPLAY_Y + 5, 0xFFFFFFFF, 1.0f);
            drawFitted(graphics, vehicles(module), DISPLAY_Y + 16, tint[2], 0.7f);
        }
        List<Component> tooltip = null;
        if (module != null) {
            int index = 0;
            for (Cost cost : UpgradeRecipes.costs(module)) {
                int x = leftPos + COST_X + index++ * COST_SPACING;
                int y = topPos + COST_Y;
                graphics.renderItem(new ItemStack(cost.item()), x, y);
                int held = Math.min(cost.held(minecraft.player.getInventory()), cost.count());
                String text = String.valueOf(cost.count());
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 200);
                graphics.drawString(font, text, x + 17 - font.width(text), y + 9, held >= cost.count() ? 0xFFFFFF : MISSING, true);
                graphics.pose().popPose();
                if (mouseX >= x - 1 && mouseX < x + 17 && mouseY >= y - 1 && mouseY < y + 17) tooltip = costTooltip(cost, held);
            }
            int x = leftPos + RESULT_X;
            int y = topPos + COST_Y;
            graphics.renderItem(SubmarineModuleItem.iconOf(module), x, y);
            if (mouseX >= x - 1 && mouseX < x + 17 && mouseY >= y - 1 && mouseY < y + 17) tooltip = moduleTooltip(module);
        }
        if (tooltip != null) graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
        else renderTooltip(graphics, mouseX, mouseY);
    }

    private List<Component> costTooltip(Cost cost, int held) {
        return List.of(new ItemStack(cost.item()).getHoverName(), Component.literal(held + "/" + cost.count())
                .withColor(held >= cost.count() ? ENOUGH : MISSING));
    }

    private List<Component> moduleTooltip(SubmarineModule module) {
        List<Component> lines = new ArrayList<>();
        ItemStack stack = SubmarineModuleItem.iconOf(module);
        lines.add(stack.getHoverName());
        if (stack.getItem() instanceof SubmarineModuleItem item) {
            item.effects().forEach(effect -> lines.add(effect.withStyle(ChatFormatting.AQUA)));
        }
        return lines;
    }
}
