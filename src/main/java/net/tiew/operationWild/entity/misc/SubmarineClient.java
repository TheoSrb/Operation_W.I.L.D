package net.tiew.operationWild.entity.misc;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.client.SubmarineEngineSound;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.event.ClientEvents;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.SeaTitanBoostPacket;
import net.tiew.operationWild.networking.packets.to_server.SeaTitanDoubleJumpPacket;
import net.tiew.operationWild.networking.packets.to_server.SeaTitanHeatPacket;
import net.tiew.operationWild.networking.packets.to_server.SubmarineAbilityPacket;
import net.tiew.operationWild.networking.packets.to_server.SubmarineCrashPacket;

@OnlyIn(Dist.CLIENT)
public final class SubmarineClient {

    private static SubmarineEngineSound moveSound;
    private static boolean boostSpent;
    private static boolean jumpHeld;
    private static boolean firstAbilityHeld;

    private SubmarineClient() {
    }

    public static boolean isLocalPilot(Submarine submarine) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && submarine.getControllingPassenger() == mc.player;
    }

    public static void onPressure(Submarine submarine, Player rider, int excess) {
        if (rider != Minecraft.getInstance().player) return;
        float normalized = Math.min(1.0f, excess / 12.0f);
        ClientEvents.shakeCamera(0.02f + 0.18f * normalized * normalized, rider);
    }

    static void onCrash(Submarine submarine, float impactSpeed, float severity) {
        shakeFromStep(submarine, Math.min(1.4f, 0.4f + severity * 0.8f));
        OWNetworkHandler.sendToServer(new SubmarineCrashPacket(impactSpeed));
    }

    static void onSteamPurge(Submarine submarine) {
        shakeFromStep(submarine, 1.1f);
    }

    static void reportHeat(int percent, boolean overheated) {
        OWNetworkHandler.sendToServer(new SeaTitanHeatPacket(percent, overheated));
    }

    public static void shakeFromStep(Submarine submarine, float peak) {
        ClientEvents.addImpactShake(submarine, peak, 14.0);
    }

    private static float axis(KeyMapping positive, KeyMapping negative) {
        return (positive.isDown() ? 1.0f : 0.0f) - (negative.isDown() ? 1.0f : 0.0f);
    }

    private static boolean steersBoost(Submarine submarine, float forward, float side) {
        return submarine instanceof SeaTitanEntity titan && titan.canBoost() && (forward != 0.0f || side != 0.0f);
    }

    private static void tickBoost(Submarine submarine, boolean pressed, float forward, float side) {
        if (!pressed) boostSpent = false;
        if (!pressed || boostSpent || !steersBoost(submarine, forward, side)) return;
        if (submarine instanceof SeaTitanEntity titan && titan.startBoost(forward, side)) {
            boostSpent = true;
            OWNetworkHandler.sendToServer(new SeaTitanBoostPacket(SeaTitanEntity.packHeading(forward, side)));
        }
    }

    private static void tickDoubleJump(Submarine submarine, boolean active, boolean jumpDown) {
        boolean pressed = jumpDown && !jumpHeld;
        jumpHeld = jumpDown;
        if (active && pressed && submarine instanceof SeaTitanEntity titan && titan.startDoubleJump()) {
            OWNetworkHandler.sendToServer(new SeaTitanDoubleJumpPacket());
        }
    }

    public static void tickAbilities(Submarine submarine, boolean secondPressed) {
        Minecraft mc = Minecraft.getInstance();
        boolean firstDown = OWKeysBinding.OW_ATTACK_1.isDown();
        boolean firstPressed = firstDown && !firstAbilityHeld;
        firstAbilityHeld = firstDown;
        if (submarine.getAbility(1) != null && OWKeysBinding.OW_SLIDE.same(mc.options.keySwapOffhand)) {
            while (mc.options.keySwapOffhand.consumeClick()) {
            }
        }
        if (mc.screen != null || !isLocalPilot(submarine)) return;
        if (firstPressed) requestAbility(submarine, submarine.isAbilityArmed(0) ? 0 : SubmarineModule.STEAM_PURGE.getAbilitySlot());
        if (secondPressed) requestAbility(submarine, 1);
    }

    private static void requestAbility(Submarine submarine, int slot) {
        if (submarine.getAbility(slot) != null) OWNetworkHandler.sendToServer(new SubmarineAbilityPacket(slot));
    }

    private static float riseInput(Submarine submarine, Options options, float forward, float side) {
        if (submarine.getSteering() == Submarine.Steering.WALK && options.keyJump.isDown()) return 1.0f;
        if (steersBoost(submarine, forward, side)) return 0.0f;
        return axis(options.keyJump, options.keySprint);
    }

    public static void tickPiloting(Submarine submarine, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (player != mc.player) return;

        Options options = mc.options;
        boolean active = mc.screen == null && !submarine.isOff();
        float forward = active ? axis(options.keyUp, options.keyDown) : 0.0f;
        float side = active ? axis(options.keyRight, options.keyLeft) : 0.0f;
        float rise = active ? riseInput(submarine, options, forward, side) : 0.0f;
        tickBoost(submarine, active && options.keySprint.isDown(), forward, side);
        tickDoubleJump(submarine, active, options.keyJump.isDown());

        if (submarine.getSteering() == Submarine.Steering.HELM) {
            submarine.steerHelm(side);
            submarine.propel(forward, 0.0f, rise);
        } else {
            submarine.propel(forward, side, rise);
        }

        updateMoveSound(submarine, !submarine.isOff() && submarine.isEngineAudible(forward, side, rise));
    }

    private static void updateMoveSound(Submarine submarine, boolean moving) {
        if (!moving) {
            releaseMoveSound();
            return;
        }
        SoundManager sounds = Minecraft.getInstance().getSoundManager();
        if (moveSound == null || !moveSound.belongsTo(submarine) || moveSound.isStopped() || !sounds.isActive(moveSound)) {
            releaseMoveSound();
            moveSound = new SubmarineEngineSound(submarine);
            sounds.play(moveSound);
        }
        moveSound.setRunning(true);
    }

    public static void releaseMoveSound() {
        if (moveSound == null) return;
        moveSound.setRunning(false);
        if (moveSound.isStopped()) moveSound = null;
    }
}
