package net.tiew.operationWild.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.sound.OWSounds;

@OnlyIn(Dist.CLIENT)
public class SubmarineEngineSound extends AbstractTickableSoundInstance {

    private static final float FULL_VOLUME = 0.9f;
    private static final float START_TICKS = 14.0f;
    private static final float STOP_TICKS = 26.0f;

    private final Submarine submarine;
    private boolean running = true;
    private float power = 0.0f;

    public SubmarineEngineSound(Submarine submarine) {
        super(OWSounds.SUBMARINE_MOVE_LOOP.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.submarine = submarine;
        this.looping = true;
        this.delay = 0;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.relative = true;
        this.volume = 0.0f;
        this.pitch = submarine.getMoveSoundPitch();
    }

    public boolean belongsTo(Submarine other) {
        return submarine == other;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        power = Mth.approach(power, running ? 1.0f : 0.0f, 1.0f / (running ? START_TICKS : STOP_TICKS));
        volume = FULL_VOLUME * Mth.sin(power * Mth.HALF_PI) * Mth.sin(power * Mth.HALF_PI);
        if (!running && power <= 0.0f) this.stop();
    }
}
