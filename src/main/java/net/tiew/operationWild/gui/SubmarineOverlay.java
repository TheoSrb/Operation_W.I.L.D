package net.tiew.operationWild.gui;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.item.custom.SubmarineModuleItem;

public class SubmarineOverlay {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/seabug_gui.png");
    private static final KeyMapping[] ABILITY_KEYS = {OWKeysBinding.OW_ATTACK_1, OWKeysBinding.OW_SLIDE};

    public static void render(GuiGraphics graphics, int screenWidth, int screenHeight, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        Player rider = mc.player;
        if (rider == null || mc.options.hideGui || !(rider.getVehicle() instanceof Submarine submarine)) return;

        Font font = mc.font;
        int depth = Math.max(0, submarine.getDepth());
        int maxDepth = submarine.getMaxDepth();
        boolean tooDeep = depth >= maxDepth;

        graphics.drawString(font, depth + "m", screenWidth / 2 - 23, 9, tooDeep ? 0xF3C83B : 0xFFFFFF);
        graphics.drawString(font, String.valueOf(maxDepth), screenWidth / 2 + 12, 9, 0xF3C83B);
        graphics.blit(TEXTURE, screenWidth / 2 - 23, 20, 40, 52, 46, 7);

        int panelX = screenWidth / 2 - 50;
        int panelY = screenHeight - 49;
        graphics.blit(TEXTURE, panelX, panelY, 0, 0, 101, 43);
        graphics.drawString(font, String.valueOf((int) submarine.getHealth()), panelX + 32, panelY + 16, 0xFFFFFF);
        graphics.drawString(font, String.valueOf(Mth.ceil(submarine.getDisplayedEnergy())), panelX + 76, panelY + 16, 0xFFFFFF);

        int healthBar = (int) (9 * (submarine.getHealth() / submarine.getMaxHealth()));
        graphics.blit(TEXTURE, panelX + 18, panelY + 19 - healthBar, 1, 72 + 9 - healthBar, 9, healthBar);

        int energyBar = (int) (24 * (submarine.getDisplayedEnergy() / 100.0f));
        graphics.blit(TEXTURE, panelX + 56, panelY + 9 + 24 - energyBar, 0, 42 + 24 - energyBar, 18, energyBar);

        renderAbilities(graphics, font, submarine, panelX + 105, panelY + 4, partialTick);
    }

    private static void renderAbilities(GuiGraphics graphics, Font font, Submarine submarine, int x, int y, float partialTick) {
        for (int slot = 0; slot < SubmarineModule.ABILITY_SLOTS; slot++) {
            SubmarineModule module = submarine.getAbility(slot);
            if (module == null) continue;
            graphics.renderItem(SubmarineModuleItem.iconOf(module), x, y);
            int shade = Mth.ceil(16.0f * submarine.getAbilityCooldown(module, partialTick));
            if (shade > 0) graphics.fill(RenderType.guiOverlay(), x, y + 16 - shade, x + 16, y + 16, 0xA0101820);
            graphics.drawString(font, ABILITY_KEYS[slot].getTranslatedKeyMessage(), x + 20, y + 4, 0xFFFFFF);
            y += 19;
        }
    }
}
