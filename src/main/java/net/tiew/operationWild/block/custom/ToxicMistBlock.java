package net.tiew.operationWild.block.custom;

import net.minecraft.core.particles.ParticleOptions;
import net.tiew.operationWild.particle.OWParticles;

public class ToxicMistBlock extends AbyssMistBlock {
    private static final int WISP_CHANCE = 7;

    public ToxicMistBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ParticleOptions wisp() {
        return OWParticles.TOXIC_MIST.get();
    }

    @Override
    protected int wispChance() {
        return WISP_CHANCE;
    }
}
