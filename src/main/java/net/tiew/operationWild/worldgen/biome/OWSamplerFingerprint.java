package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Climate;

public final class OWSamplerFingerprint {

    private final ThreadLocal<Climate.Sampler> lastSampler = new ThreadLocal<>();
    private final ThreadLocal<Long> lastPrint = new ThreadLocal<>();

    public long of(Climate.Sampler sampler) {
        if (lastSampler.get() == sampler) return lastPrint.get();
        Climate.TargetPoint probe = sampler.sample(QuartPos.fromBlock(4480), 0, QuartPos.fromBlock(-3200));
        long print = probe.temperature() * 31L + probe.humidity() * 17L + probe.weirdness() * 7L + probe.continentalness();
        lastSampler.set(sampler);
        lastPrint.set(print);
        return print;
    }
}
