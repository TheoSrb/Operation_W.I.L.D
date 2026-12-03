package net.tiew.operationWild.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.misc.MantaVortexEntity;

@OnlyIn(Dist.CLIENT)
public class OWMantaVortexSound extends AbstractTickableSoundInstance {

    private static final float MAX_VOLUME = 1.6f;
    private static final float RESPONSE = 0.08f;

    private final MantaVortexEntity vortex;

    public OWMantaVortexSound(MantaVortexEntity vortex) {
        super(SoundEvents.ELYTRA_FLYING, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.vortex = vortex;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01f;
        this.pitch = 0.5f;
        follow();
    }

    private void follow() {
        this.x = this.vortex.getX();
        this.y = this.vortex.getY() + this.vortex.getVortexHeight() * 0.5;
        this.z = this.vortex.getZ();
    }

    @Override
    public void tick() {
        if (this.vortex.isRemoved() || this.volume <= 0f) {
            this.stop();
            return;
        }
        follow();
        boolean over = this.vortex.getPhase() == MantaVortexEntity.PHASE_BURST;
        this.volume += ((over ? -0.2f : MAX_VOLUME) - this.volume) * (over ? 0.3f : RESPONSE);
        this.pitch = 0.5f + 0.55f * this.vortex.implosion(0f);
    }
}
