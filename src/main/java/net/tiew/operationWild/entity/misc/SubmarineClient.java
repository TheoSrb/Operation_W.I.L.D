package net.tiew.operationWild.entity.misc;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.event.ClientEvents;
import net.tiew.operationWild.sound.OWSounds;

@OnlyIn(Dist.CLIENT)
public final class SubmarineClient {

    private static SimpleSoundInstance moveSound;
    private static float moveSoundPitch;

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

    public static void shakeFromStep(Submarine submarine, float peak) {
        ClientEvents.addImpactShake(submarine, peak, 14.0);
    }

    private static float axis(KeyMapping positive, KeyMapping negative) {
        return (positive.isDown() ? 1.0f : 0.0f) - (negative.isDown() ? 1.0f : 0.0f);
    }

    public static void tickPiloting(Submarine submarine, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (player != mc.player) return;

        Options options = mc.options;
        boolean active = mc.screen == null && !submarine.isOff();
        float forward = active ? axis(options.keyUp, options.keyDown) : 0.0f;
        float side = active ? axis(options.keyRight, options.keyLeft) : 0.0f;
        float rise = active ? axis(options.keyJump, options.keySprint) : 0.0f;

        if (submarine.getSteering() == Submarine.Steering.HELM) {
            submarine.steerHelm(side);
            submarine.propel(forward, 0.0f, rise);
        } else {
            submarine.propel(forward, side, rise);
        }

        updateMoveSound(submarine, submarine.isEngineAudible(forward, side, rise));
    }

    private static void updateMoveSound(Submarine submarine, boolean moving) {
        Minecraft mc = Minecraft.getInstance();
        if (moving) {
            float pitch = submarine.getMoveSoundPitch();
            boolean playing = moveSound != null && mc.getSoundManager().isActive(moveSound);
            if (!playing || moveSoundPitch != pitch) {
                stopMoveSound();
                moveSound = new SimpleSoundInstance(
                        OWSounds.SUBMARINE_MOVE_LOOP.get().getLocation(),
                        SoundSource.NEUTRAL, 0.9f, pitch,
                        SoundInstance.createUnseededRandom(),
                        true, 0,
                        SoundInstance.Attenuation.NONE,
                        0, 0, 0,
                        true
                );
                moveSoundPitch = pitch;
                mc.getSoundManager().play(moveSound);
            }
            submarine.isPlayingMoveSound = true;
        } else if (submarine.isPlayingMoveSound) {
            stopMoveSound();
            submarine.isPlayingMoveSound = false;
        }
    }

    public static void stopMoveSound() {
        if (moveSound != null) {
            Minecraft.getInstance().getSoundManager().stop(moveSound);
            moveSound = null;
        }
    }
}
