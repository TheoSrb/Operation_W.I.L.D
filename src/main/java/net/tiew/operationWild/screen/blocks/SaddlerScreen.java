package net.tiew.operationWild.screen.blocks;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.core.OWSaddleCrafting;
import net.tiew.operationWild.core.OWSaddleRecipe;
import net.tiew.operationWild.core.OWSaddleRecipes;
import net.tiew.operationWild.core.OWWoolColors;
import net.tiew.operationWild.networking.ClientTamingData;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.OWCraftSaddlePacket;
import org.lwjgl.glfw.GLFW;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class SaddlerScreen extends AbstractContainerScreen<SaddlerMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/saddler.png");
    private static final ResourceLocation TAMING_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                    "textures/gui/mob_page/misc/ow_entity_journal_interface_taming_experience_gui.png");
    private static final ResourceLocation SCROLLER =
            ResourceLocation.withDefaultNamespace("container/stonecutter/scroller");
    private static final ResourceLocation SCROLLER_DISABLED =
            ResourceLocation.withDefaultNamespace("container/stonecutter/scroller_disabled");

    private static final int TEXT = 0x404040;
    private static final int TEXT_MUTED = 0x7C7C7C;
    private static final int TEXT_OK = 0x2E7D32;
    private static final int TEXT_MISSING = 0xA83232;
    private static final int TEXT_TAMING = 0x9A6A12;

    private static final int CELL = 18;
    private static final int GRID_X = 8, GRID_Y = 18;
    private static final int GRID_COLS = 8, GRID_ROWS = 3;
    private static final int GRID_W = GRID_COLS * CELL, GRID_H = GRID_ROWS * CELL;

    private static final int WOOL_X = 8, WOOL_Y = 27;
    private static final int WOOL_COLS = 8;

    private static final int SCROLLER_X = 156;
    private static final int SCROLLER_W = 12, SCROLLER_H = 15;

    private static final int PAW_X = 158, PAW_SIZE = 11;
    private static final int NAME_Y = 79;

    private static final int NEEDS_X = 7, NEEDS_Y = 91;
    private static final int NEEDS_COLS = 2;
    private static final int NEEDS_PITCH_X = 58, NEEDS_PITCH_Y = 20;

    private static final int ARROW_X = 125, ARROW_Y = 102;
    private static final int RESULT_X = 143, RESULT_Y = 97, RESULT_SIZE = 26;

    private static final int CELL_U = 176, CELL_V = 32;
    private static final int STATE_NORMAL = 0, STATE_HOVERED = 1, STATE_SELECTED = 2, STATE_LOCKED = 3;

    private static final int NONE = OWSaddleRecipe.NO_COLOR_SLOT;

    private static DyeColor primaryColor = DyeColor.WHITE;
    private static DyeColor secondaryColor = DyeColor.LIGHT_GRAY;

    private Button craftButton;
    private int selected = -1;
    private int scrollRow = 0;
    private boolean scrolling = false;
    private int woolSlot = NONE;

    public SaddlerScreen(SaddlerMenu menu, Inventory inventory, Component component) {
        super(menu, inventory, component);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        this.craftButton = this.addRenderableWidget(
                Button.builder(Component.translatable("saddler.button.craft"), button -> craft())
                        .bounds(this.leftPos + 7, this.topPos + 139, 162, 20)
                        .build());
        refreshState();
    }

    private void refreshState() {
        if (selected >= 0 && !this.menu.isUnlocked(selected)) {
            selected = -1;
            woolSlot = NONE;
        }

        OWSaddleRecipe recipe = OWSaddleRecipes.byIndex(selected);
        boolean ready = recipe != null && hasAllMaterials(recipe);
        this.craftButton.active = ready;
        this.craftButton.setMessage(Component.translatable(
                recipe == null || ready ? "saddler.button.craft" : "saddler.button.missing"));
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, TEXT, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        refreshState();

        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        drawTamingValue(graphics, ClientTamingData.tamingXp, 4);

        if (woolSlot == NONE) drawSaddles(graphics, mouseX, mouseY);
        else drawWools(graphics, mouseX, mouseY);

        drawScroller(graphics);
        drawRecipe(graphics, mouseX, mouseY);
    }

    private void drawTamingValue(GuiGraphics graphics, double value, int y) {
        String amount = formatXp(value);
        graphics.blit(TAMING_TEXTURE, this.leftPos + PAW_X, this.topPos + y, 110, 12, PAW_SIZE, PAW_SIZE);
        graphics.drawString(this.font, amount, this.leftPos + PAW_X - 3 - this.font.width(amount),
                this.topPos + y + 2, TEXT_TAMING, false);
    }

    private void drawSaddles(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = saddleAt(mouseX, mouseY);

        for (int cell = 0; cell < GRID_COLS * GRID_ROWS; cell++) {
            int index = saddleInCell(cell);
            if (index < 0) break;

            int x = this.leftPos + GRID_X + cell % GRID_COLS * CELL;
            int y = this.topPos + GRID_Y + cell / GRID_COLS * CELL;
            ItemStack saddle = new ItemStack(OWSaddleRecipes.byIndex(index).result().get());

            if (this.menu.isUnlocked(index)) {
                drawCell(graphics, x, y, index == selected ? STATE_SELECTED
                        : index == hovered ? STATE_HOVERED : STATE_NORMAL);
                graphics.renderItem(saddle, x + 1, y + 1);
                continue;
            }

            drawCell(graphics, x, y, STATE_LOCKED);
            graphics.setColor(0.16F, 0.16F, 0.16F, 1.0F);
            graphics.renderItem(saddle, x + 1, y + 1);
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);
            graphics.blit(TEXTURE, x + 10, y + 9, 176, 16, 7, 8);
            graphics.pose().popPose();
        }
    }

    private void drawWools(GuiGraphics graphics, int mouseX, int mouseY) {
        DyeColor hovered = woolAt(mouseX, mouseY);

        for (DyeColor color : DyeColor.values()) {
            int x = this.leftPos + WOOL_X + color.getId() % WOOL_COLS * CELL;
            int y = this.topPos + WOOL_Y + color.getId() / WOOL_COLS * CELL;

            drawCell(graphics, x, y, color == colorFor(woolSlot) ? STATE_SELECTED
                    : color == hovered ? STATE_HOVERED : STATE_NORMAL);
            graphics.renderItem(new ItemStack(OWWoolColors.wool(color)), x + 1, y + 1);
        }
    }

    private void drawCell(GuiGraphics graphics, int x, int y, int state) {
        graphics.blit(TEXTURE, x, y, CELL_U + state * CELL, CELL_V, CELL, CELL);
    }

    private void drawScroller(GuiGraphics graphics) {
        int offset = maxScrollRow() == 0 ? 0 : (GRID_H - SCROLLER_H) * scrollRow / maxScrollRow();
        graphics.blitSprite(canScroll() ? SCROLLER : SCROLLER_DISABLED,
                this.leftPos + SCROLLER_X, this.topPos + GRID_Y + offset, SCROLLER_W, SCROLLER_H);
    }

    private void drawRecipe(GuiGraphics graphics, int mouseX, int mouseY) {
        int nameX = this.leftPos + 8;
        int nameY = this.topPos + NAME_Y;

        OWSaddleRecipe recipe = OWSaddleRecipes.byIndex(selected);
        if (recipe == null) {
            graphics.drawString(this.font, fit(Component.translatable("saddler.no_selection"), 160),
                    nameX, nameY, TEXT_MUTED, false);
            return;
        }

        ItemStack result = resultStack(recipe);
        if (woolSlot != NONE) {
            graphics.drawString(this.font, fit(woolLabel(recipe), 160), nameX, nameY, TEXT, false);
        } else {
            int available = PAW_X - 3 - this.font.width(formatXp(recipe.tamingThreshold())) - 4 - 8;
            Component name = result.getHoverName();
            if (this.font.width(name) > available) name = Component.translatable(recipe.entityKey());
            graphics.drawString(this.font, fit(name, available), nameX, nameY, TEXT, false);
            drawTamingValue(graphics, recipe.tamingThreshold(), NAME_Y - 2);
        }

        int hovered = needAt(recipe, mouseX, mouseY);
        for (int i = 0; i < recipe.needs().size(); i++) {
            drawNeed(graphics, recipe.needs().get(i), needX(i), needY(i), i == hovered);
        }

        if (!this.craftButton.active) {
            graphics.blit(TEXTURE, this.leftPos + ARROW_X, this.topPos + ARROW_Y, 176, 0, 16, 15);
        }

        int resultX = this.leftPos + RESULT_X + 5;
        int resultY = this.topPos + RESULT_Y + 5;
        graphics.renderItem(result, resultX, resultY);
        if (isOverResult(mouseX, mouseY)) renderSlotHighlight(graphics, resultX, resultY, 0);
    }

    private void drawNeed(GuiGraphics graphics, OWSaddleRecipe.Need need, int x, int y, boolean hovered) {
        boolean wool = need.colorSlot() != NONE;
        if (wool) {
            drawCell(graphics, x, y, need.colorSlot() == woolSlot ? STATE_SELECTED
                    : hovered ? STATE_HOVERED : STATE_NORMAL);
        }

        graphics.renderItem(displayStack(need), x + 1, y + 1);
        if (hovered && !wool) renderSlotHighlight(graphics, x + 1, y + 1, 0);

        int owned = countOwned(need);
        String counter = (owned < 1000 ? String.valueOf(owned) : owned / 1000 + "k") + "/" + need.count();
        graphics.drawString(this.font, counter, x + CELL + 3, y + 5,
                owned >= need.count() ? TEXT_OK : TEXT_MISSING, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderHoverTooltip(graphics, mouseX, mouseY);
    }

    private void renderHoverTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (isInside(mouseX, mouseY, 130, 3, 39, 13)) {
            graphics.renderTooltip(this.font, Component.translatable("ow.manuscript.reward"), mouseX, mouseY);
            return;
        }

        DyeColor wool = woolAt(mouseX, mouseY);
        if (wool != null) {
            graphics.renderTooltip(this.font, new ItemStack(OWWoolColors.wool(wool)), mouseX, mouseY);
            return;
        }

        int saddle = saddleAt(mouseX, mouseY);
        if (saddle >= 0) {
            renderSaddleTooltip(graphics, saddle, mouseX, mouseY);
            return;
        }

        OWSaddleRecipe recipe = OWSaddleRecipes.byIndex(selected);
        if (recipe == null) return;

        int hovered = needAt(recipe, mouseX, mouseY);
        if (hovered >= 0) {
            OWSaddleRecipe.Need need = recipe.needs().get(hovered);
            ItemStack stack = displayStack(need);
            if (need.labelKey() == null) {
                graphics.renderTooltip(this.font, stack, mouseX, mouseY);
            } else {
                graphics.renderComponentTooltip(this.font, List.of(Component.translatable(need.labelKey()),
                        stack.getHoverName().copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            }
        } else if (isOverResult(mouseX, mouseY)) {
            graphics.renderTooltip(this.font, resultStack(recipe), mouseX, mouseY);
        } else if (woolSlot == NONE && isInside(mouseX, mouseY, 130, NAME_Y - 3, 39, 13)) {
            graphics.renderTooltip(this.font, requirement(recipe), mouseX, mouseY);
        }
    }

    private void renderSaddleTooltip(GuiGraphics graphics, int index, int mouseX, int mouseY) {
        OWSaddleRecipe recipe = OWSaddleRecipes.byIndex(index);

        List<Component> lines = this.menu.isUnlocked(index)
                ? List.of(new ItemStack(recipe.result().get()).getHoverName(),
                Component.translatable("saddler.unlocked").withStyle(ChatFormatting.GREEN))
                : List.of(Component.translatable("saddler.locked").withStyle(ChatFormatting.RED),
                requirement(recipe),
                Component.literal(formatXp(ClientTamingData.tamingXp) + "/" + formatXp(recipe.tamingThreshold()))
                        .withStyle(ChatFormatting.GRAY));
        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        scrolling = false;
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        OWSaddleRecipe recipe = OWSaddleRecipes.byIndex(selected);
        int need = recipe == null ? -1 : needAt(recipe, mouseX, mouseY);
        int clickedWoolSlot = need < 0 ? NONE : recipe.needs().get(need).colorSlot();

        if (clickedWoolSlot != NONE) {
            woolSlot = clickedWoolSlot == woolSlot ? NONE : clickedWoolSlot;
            playClick();
            return true;
        }

        if (woolSlot != NONE) {
            DyeColor color = woolAt(mouseX, mouseY);
            if (color != null) {
                pickWool(color);
                playClick();
            }
            woolSlot = NONE;
            return true;
        }

        if (canScroll() && isInside(mouseX, mouseY, SCROLLER_X, GRID_Y, SCROLLER_W, GRID_H)) {
            scrolling = true;
            scrollToPointer(mouseY);
            return true;
        }

        int saddle = saddleAt(mouseX, mouseY);
        if (saddle >= 0) {
            if (this.menu.isUnlocked(saddle) && saddle != selected) {
                selected = saddle;
                playClick();
            }
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (scrolling && button == 0) {
            scrollToPointer(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) scrolling = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (canScroll()) {
            scrollRow = Mth.clamp(scrollRow - (int) Math.signum(scrollY), 0, maxScrollRow());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (woolSlot != NONE && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            woolSlot = NONE;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void craft() {
        OWSaddleRecipe recipe = OWSaddleRecipes.byIndex(selected);
        if (recipe == null || !this.menu.isUnlocked(selected) || !hasAllMaterials(recipe)) return;

        OWNetworkHandler.sendToServer(new OWCraftSaddlePacket(selected,
                primaryColor.getId(), secondaryColor.getId()));
    }

    private void pickWool(DyeColor color) {
        DyeColor previous = colorFor(woolSlot);
        if (woolSlot == 0) {
            if (color == secondaryColor) secondaryColor = previous;
            primaryColor = color;
        } else {
            if (color == primaryColor) primaryColor = previous;
            secondaryColor = color;
        }
    }

    private void playClick() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private int maxScrollRow() {
        return Math.max(0, Mth.positiveCeilDiv(OWSaddleRecipes.size(), GRID_COLS) - GRID_ROWS);
    }

    private boolean canScroll() {
        return woolSlot == NONE && maxScrollRow() > 0;
    }

    private void scrollToPointer(double mouseY) {
        double progress = (mouseY - this.topPos - GRID_Y - SCROLLER_H / 2.0) / (GRID_H - SCROLLER_H);
        scrollRow = Mth.clamp((int) Math.round(progress * maxScrollRow()), 0, maxScrollRow());
    }

    private int saddleInCell(int cell) {
        List<Integer> order = OWSaddleRecipes.displayOrder();
        int position = scrollRow * GRID_COLS + cell;
        return position < order.size() ? order.get(position) : -1;
    }

    private int saddleAt(double mouseX, double mouseY) {
        if (woolSlot != NONE || !isInside(mouseX, mouseY, GRID_X, GRID_Y, GRID_W, GRID_H)) return -1;

        int column = (int) (mouseX - this.leftPos - GRID_X) / CELL;
        int row = (int) (mouseY - this.topPos - GRID_Y) / CELL;
        return saddleInCell(row * GRID_COLS + column);
    }

    private DyeColor woolAt(double mouseX, double mouseY) {
        if (woolSlot == NONE || !isInside(mouseX, mouseY, WOOL_X, WOOL_Y, WOOL_COLS * CELL, 2 * CELL)) return null;

        int column = (int) (mouseX - this.leftPos - WOOL_X) / CELL;
        int row = (int) (mouseY - this.topPos - WOOL_Y) / CELL;
        return DyeColor.byId(row * WOOL_COLS + column);
    }

    private int needX(int i) {
        return this.leftPos + NEEDS_X + i % NEEDS_COLS * NEEDS_PITCH_X;
    }

    private int needY(int i) {
        return this.topPos + NEEDS_Y + i / NEEDS_COLS * NEEDS_PITCH_Y;
    }

    private int needAt(OWSaddleRecipe recipe, double mouseX, double mouseY) {
        for (int i = 0; i < recipe.needs().size(); i++) {
            if (isInside(mouseX, mouseY, needX(i) - this.leftPos, needY(i) - this.topPos, CELL, CELL)) return i;
        }
        return -1;
    }

    private boolean isOverResult(double mouseX, double mouseY) {
        return isInside(mouseX, mouseY, RESULT_X, RESULT_Y, RESULT_SIZE, RESULT_SIZE);
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int w, int h) {
        double localX = mouseX - this.leftPos;
        double localY = mouseY - this.topPos;
        return localX >= x && localX < x + w && localY >= y && localY < y + h;
    }

    private boolean hasAllMaterials(OWSaddleRecipe recipe) {
        return OWSaddleCrafting.hasMaterials(this.minecraft.player, recipe, primaryColor, secondaryColor);
    }

    private int countOwned(OWSaddleRecipe.Need need) {
        return OWSaddleCrafting.countIn(this.minecraft.player,
                OWSaddleCrafting.resolve(need, primaryColor, secondaryColor));
    }

    private static DyeColor colorFor(int slot) {
        return slot == 0 ? primaryColor : secondaryColor;
    }

    private Component woolLabel(OWSaddleRecipe recipe) {
        for (OWSaddleRecipe.Need need : recipe.needs()) {
            if (need.colorSlot() == woolSlot && need.labelKey() != null) return Component.translatable(need.labelKey());
        }
        return Component.empty();
    }

    private static Component requirement(OWSaddleRecipe recipe) {
        return Component.translatable("saddler.tooltip.requirement", formatXp(recipe.tamingThreshold()))
                .withStyle(ChatFormatting.GOLD);
    }

    private static ItemStack resultStack(OWSaddleRecipe recipe) {
        ItemStack result = new ItemStack(recipe.result().get());
        if (recipe.needsColors()) {
            result.set(OWDataComponentTypes.SADDLE_WOOLS.get(),
                    List.of(OWWoolColors.wool(primaryColor), OWWoolColors.wool(secondaryColor)));
        }
        return result;
    }

    private static ItemStack displayStack(OWSaddleRecipe.Need need) {
        if (need.colorSlot() != NONE) return new ItemStack(OWWoolColors.wool(colorFor(need.colorSlot())));

        ItemStack[] options = need.ingredient().getItems();
        if (options.length == 0) return ItemStack.EMPTY;
        return options[(int) (System.currentTimeMillis() / 1000L % options.length)];
    }

    private static String formatXp(double value) {
        return String.valueOf(Math.round(value));
    }

    private String fit(Component text, int maxWidth) {
        String plain = text.getString();
        if (this.font.width(plain) <= maxWidth) return plain;
        return this.font.plainSubstrByWidth(plain, maxWidth - this.font.width("…")) + "…";
    }
}
