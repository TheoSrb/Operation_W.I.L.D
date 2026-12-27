package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.gui.OWFearOverlay;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWAbyssHeartbeatClient {
    private static final int UNSET = -1;
    private static final int MIN_SILENCE = 20 * 60 * 3;
    private static final int MAX_SILENCE = 20 * 60 * 8;
    private static final int MIN_BEATS = 5;
    private static final int MAX_BEATS = 8;
    private static final float SLOW_INTERVAL = 36.0F;
    private static final float FAST_INTERVAL = 22.0F;
    private static final float FAINT_VOLUME = 0.3F;
    private static final float LOUD_VOLUME = 0.9F;
    private static final float LOW_PITCH = 0.75F;
    private static final float HIGH_PITCH = 0.9F;

    private static int silence = UNSET;
    private static int beats;
    private static int beat;
    private static int nextBeat;

    private OWAbyssHeartbeatClient() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (minecraft.level == null || player == null) {
            silence = UNSET;
            beats = 0;
            return;
        }
        if (minecraft.isPaused()) return;
        if (!hears(minecraft, player)) {
            if (beats > 0) rest(player.getRandom());
            return;
        }
        if (beats > 0) {
            if (--nextBeat <= 0) pulse(minecraft, player.getRandom());
            return;
        }
        if (silence == UNSET) rest(player.getRandom());
        if (--silence > 0) return;
        beats = Mth.nextInt(player.getRandom(), MIN_BEATS, MAX_BEATS);
        beat = 0;
        nextBeat = 0;
    }

    private static boolean hears(Minecraft minecraft, LocalPlayer player) {
        return player.isAlive() && minecraft.gameMode != null && minecraft.gameMode.getPlayerMode().isSurvival()
                && OWFearOverlay.panickingMount(player) == null && OWBiomes.isAbyss(minecraft.level.getBiome(player.blockPosition()));
    }

    private static void pulse(Minecraft minecraft, RandomSource random) {
        float swell = Mth.sin(Mth.PI * (beat + 0.5F) / beats);
        minecraft.getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.WARDEN_HEARTBEAT,
                Mth.lerp(swell, LOW_PITCH, HIGH_PITCH), Mth.lerp(swell, FAINT_VOLUME, LOUD_VOLUME)));
        nextBeat = Math.round(Mth.lerp(swell, SLOW_INTERVAL, FAST_INTERVAL));
        if (++beat >= beats) rest(random);
    }

    private static void rest(RandomSource random) {
        beats = 0;
        silence = Mth.nextInt(random, MIN_SILENCE, MAX_SILENCE);
    }
}
