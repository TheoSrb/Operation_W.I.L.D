package net.tiew.operationWild.gui;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWOilAbyssClient;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.entity.misc.SeaTitanArm;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.event.OWOilAbyssHazards;
import net.tiew.operationWild.item.custom.SeaTitanArmItem;
import net.tiew.operationWild.item.custom.SubmarineModuleItem;

public class SubmarineOverlay {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/seabug_gui.png");
    private static final ResourceLocation THRUST_TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/seatitan_thrust_bar.png");
    private static final int THRUST_TEXTURE_WIDTH = 128;
    private static final int THRUST_TEXTURE_HEIGHT = 32;
    private static final int THRUST_BAR_WIDTH = 101;
    private static final int THRUST_BAR_HEIGHT = 10;
    private static final int THRUST_FILL_WIDTH = 93;
    private static final int THRUST_FILL_HEIGHT = 4;
    private static final int THRUST_FILL_V = 12;
    private static final int THRUST_HOT_FILL_V = 17;
    private static final float THRUST_HOT_RATIO = 0.75f;
    private static final int OVERHEAT_BLINK_TICKS = 4;
    private static final int HAZARD_BLINK_TICKS = 8;
    private static final int HAZARD_TEXT_Y = 32;
    private static final int COOLDOWN_SHADE = 0xA0101820;
    private static final int TICKS_PER_SECOND = 20;
    private static final float COOLDOWN_TEXT_DEPTH = 300.0f;
    private static final KeyMapping[] ABILITY_KEYS = {OWKeysBinding.OW_ATTACK_1, OWKeysBinding.OW_SLIDE, OWKeysBinding.OW_ATTACK_1};
    private static final int ABILITY_STEP = 19;
    private static final int ABILITIES_BESIDE_PANEL = 2;
    private static final int PURGE_TEXT_OFFSET = 44;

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

        renderHazard(graphics, font, submarine, screenWidth / 2);

        int panelX = screenWidth / 2 - 50;
        int panelY = screenHeight - 49;
        graphics.blit(TEXTURE, panelX, panelY, 0, 0, 101, 43);
        graphics.drawString(font, String.valueOf((int) submarine.getHealth()), panelX + 32, panelY + 16, 0xFFFFFF);
        graphics.drawString(font, String.valueOf(Mth.ceil(submarine.getDisplayedEnergy())), panelX + 76, panelY + 16, 0xFFFFFF);

        int healthBar = (int) (9 * (submarine.getHealth() / submarine.getMaxHealth()));
        graphics.blit(TEXTURE, panelX + 18, panelY + 19 - healthBar, 1, 72 + 9 - healthBar, 9, healthBar);

        int energyBar = (int) (24 * (submarine.getDisplayedEnergy() / 100.0f));
        graphics.blit(TEXTURE, panelX + 56, panelY + 9 + 24 - energyBar, 0, 42 + 24 - energyBar, 18, energyBar);

        if (submarine instanceof SeaTitanEntity titan) renderThrust(graphics, titan, panelX, panelY - THRUST_BAR_HEIGHT - 2, partialTick);
        if (submarine instanceof SeaTitanEntity titan) {
            renderArm(graphics, font, titan, false, panelX - 40, panelY + 14, partialTick);
            renderArm(graphics, font, titan, true, panelX - 20, panelY + 14, partialTick);
        }
        renderAbilities(graphics, font, submarine, panelX + 105, panelY + 4, partialTick);
        renderPurgePrompt(graphics, font, submarine, screenWidth / 2, screenHeight / 2 + PURGE_TEXT_OFFSET);
    }

    private static void renderHazard(GuiGraphics graphics, Font font, Submarine submarine, int centerX) {
        OWOilAbyssHazards.Hazard hazard = OWOilAbyssClient.hazard();
        if (hazard == OWOilAbyssHazards.Hazard.NONE || submarine.tickCount / HAZARD_BLINK_TICKS % 2 == 0) return;
        boolean fire = hazard == OWOilAbyssHazards.Hazard.FIRE || hazard == OWOilAbyssHazards.Hazard.LAVA;
        Component warning = Component.translatable(fire ? "hud.ow.submarine.fire" : "hud.ow.submarine.toxic");
        graphics.drawCenteredString(font, warning, centerX, HAZARD_TEXT_Y, fire ? 0xFF8A3C : 0x8CF070);
    }

    private static void renderThrust(GuiGraphics graphics, SeaTitanEntity titan, int x, int y, float partialTick) {
        float ratio = titan.getHeat(partialTick);
        if (ratio <= 0.0f && !titan.isInOperatingMedium()) return;
        graphics.blit(THRUST_TEXTURE, x, y, 0, 0, THRUST_BAR_WIDTH, THRUST_BAR_HEIGHT, THRUST_TEXTURE_WIDTH, THRUST_TEXTURE_HEIGHT);
        int fill = Mth.ceil(THRUST_FILL_WIDTH * ratio);
        if (fill <= 0 || titan.isOverheated() && titan.tickCount / OVERHEAT_BLINK_TICKS % 2 == 0) return;
        int fillV = ratio >= THRUST_HOT_RATIO || titan.isOverheated() ? THRUST_HOT_FILL_V : THRUST_FILL_V;
        graphics.blit(THRUST_TEXTURE, x + 4, y + 3, 0, fillV, fill, THRUST_FILL_HEIGHT, THRUST_TEXTURE_WIDTH, THRUST_TEXTURE_HEIGHT);
    }

    private static void renderArm(GuiGraphics graphics, Font font, SeaTitanEntity titan, boolean right, int x, int y, float partialTick) {
        SeaTitanArm arm = titan.getArm(right);
        if (arm == null) return;
        graphics.renderItem(SeaTitanArmItem.iconOf(arm), x, y);
        renderCooldown(graphics, font, titan.getArmCooldown(right, partialTick), titan.getArmCooldownTicks(right), x, y);
    }

    private static void renderCooldown(GuiGraphics graphics, Font font, float ratio, float ticks, int x, int y) {
        int shade = Mth.ceil(16.0f * ratio);
        if (shade <= 0) return;
        graphics.fill(RenderType.guiOverlay(), x, y + 16 - shade, x + 16, y + 16, COOLDOWN_SHADE);
        if (ticks < TICKS_PER_SECOND) return;
        String seconds = String.valueOf(Mth.ceil(ticks / TICKS_PER_SECOND));
        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, COOLDOWN_TEXT_DEPTH);
        graphics.drawString(font, seconds, x + 9 - font.width(seconds) / 2, y + 4, 0xFFFFFF);
        graphics.pose().popPose();
    }

    private static void renderPurgePrompt(GuiGraphics graphics, Font font, Submarine submarine, int centerX, int y) {
        SubmarineModule purge = SubmarineModule.STEAM_PURGE;
        if (!submarine.isAbilityArmed(purge.getAbilitySlot()) || submarine.getAbilityCooldown(purge, 0.0f) > 0.0f) return;
        boolean ready = submarine.hasSteamPressure();
        Component prompt = ready
                ? Component.translatable("hud.ow.submarine.purge", ABILITY_KEYS[purge.getAbilitySlot()].getTranslatedKeyMessage())
                : Component.translatable("hud.ow.submarine.purge.no_energy");
        graphics.drawCenteredString(font, prompt, centerX, y, ready ? 0xFFFFFF : 0xFF8A3C);
    }

    private static int countAbilities(Submarine submarine) {
        int count = 0;
        for (int slot = 0; slot < SubmarineModule.ABILITY_SLOTS; slot++) {
            if (submarine.getAbility(slot) != null) count++;
        }
        return count;
    }

    private static void renderAbilities(GuiGraphics graphics, Font font, Submarine submarine, int x, int y, float partialTick) {
        y -= Math.max(0, countAbilities(submarine) - ABILITIES_BESIDE_PANEL) * ABILITY_STEP;
        for (int slot = 0; slot < SubmarineModule.ABILITY_SLOTS; slot++) {
            SubmarineModule module = submarine.getAbility(slot);
            if (module == null) continue;
            graphics.renderItem(SubmarineModuleItem.iconOf(module), x, y);
            float cooldown = submarine.getAbilityCooldown(module, partialTick);
            renderCooldown(graphics, font, cooldown, cooldown * module.getCooldown(), x, y);
            if (submarine.isAbilityArmed(slot)) graphics.drawString(font, ABILITY_KEYS[slot].getTranslatedKeyMessage(), x + 20, y + 4, 0xFFFFFF);
            y += ABILITY_STEP;
        }
    }
}
