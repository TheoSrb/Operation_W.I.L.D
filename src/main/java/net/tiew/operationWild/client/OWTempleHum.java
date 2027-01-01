package net.tiew.operationWild.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OWTempleHum extends AbstractTickableSoundInstance {

    private static final float MAX_VOLUME = 0.55F;
    private static final float PITCH = 0.75F;

    public OWTempleHum() {
        super(SoundEvents.AMBIENT_WARPED_FOREST_LOOP.value(), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.pitch = PITCH;
        this.relative = true;
    }

    @Override
    public void tick() {
        float strength = OWTempleAmbience.strength();
        if (strength <= 0.0F) {
            stop();
            return;
        }
        this.volume = strength * MAX_VOLUME;
    }
}
