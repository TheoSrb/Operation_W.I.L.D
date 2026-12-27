package net.tiew.operationWild.block.custom;

import net.minecraft.core.particles.ParticleOptions;
import net.tiew.operationWild.particle.OWParticles;

public class MidnightVaporBlock extends AbyssMistBlock {
    private static final int WISP_CHANCE = 4;

    public MidnightVaporBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ParticleOptions wisp() {
        return OWParticles.MIDNIGHT_VAPOR.get();
    }

    @Override
    protected int wispChance() {
        return WISP_CHANCE;
    }
}
