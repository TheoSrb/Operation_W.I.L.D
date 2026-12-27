package net.tiew.operationWild.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.tiew.operationWild.worldgen.biome.OWAbyssClimate;
import net.tiew.operationWild.worldgen.biome.OWAlpineSites;
import net.tiew.operationWild.worldgen.biome.OWBiomeMinimumSize;
import net.tiew.operationWild.worldgen.biome.OWOasisSites;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.tiew.operationWild.worldgen.biome.OWRedwoodGroves;
import net.tiew.operationWild.worldgen.biome.OWScarletOceanSites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import terrablender.worldgen.IExtendedParameterList;

@Mixin(value = MultiNoiseBiomeSource.class, priority = 900)
public abstract class MultiNoiseBiomeSourceMixin {

    @Unique
    private volatile OWRedwoodGroves ow$groves;
    @Unique
    private volatile OWBiomeMinimumSize ow$karst;
    @Unique
    private volatile OWBiomeMinimumSize ow$archipelago;
    @Unique
    private volatile OWAlpineSites ow$alpine;
    @Unique
    private volatile OWOasisSites ow$oases;
    @Unique
    private volatile OWScarletOceanSites ow$scarlet;
    @Unique
    private volatile boolean ow$grovesResolved;
    @Unique
    private volatile Holder<Biome>[] ow$abyss;

    @Shadow
    public abstract Climate.ParameterList<Holder<Biome>> parameters();

    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;",
            at = @At("HEAD"), cancellable = true)
    private void ow$redwoodGroves(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        if (!ow$resolve()) return;
        OWRedwoodGroves groves = ow$groves;
        OWBiomeMinimumSize karst = ow$karst;
        OWBiomeMinimumSize archipelago = ow$archipelago;
        OWAlpineSites alpine = ow$alpine;
        OWOasisSites oases = ow$oases;
        OWScarletOceanSites scarlet = ow$scarlet;
        Holder<Biome>[] abyss = ow$abyss;
        if (groves == null && karst == null && archipelago == null && alpine == null && oases == null && scarlet == null && abyss == null) return;
        Climate.TargetPoint target = sampler.sample(x, y, z);
        Holder<Biome> biome = ow$find(target, x, y, z);
        if (abyss != null) {
            if (y <= OWAbyssClimate.TOP_QUART_Y && OWAbyssClimate.contains(target)) {
                biome = abyss[OWAbyssClimate.kind(target, y).ordinal()];
            } else if (OWBiomes.isAbyss(biome)) {
                biome = ow$raw(x, OWAbyssClimate.SURFACE_QUART_Y, z, sampler);
                if (OWBiomes.isAbyss(biome)) biome = ow$raw(x, OWAbyssClimate.FALLBACK_QUART_Y, z, sampler);
            }
        }
        OWRedwoodGroves.RawBiomes rawBiomes = (qx, qy, qz) -> ow$raw(qx, qy, qz, sampler);
        if (scarlet != null) {
            biome = scarlet.apply(biome, x, y, z, sampler, (qx, qy, qz) -> {
                Holder<Biome> surface = ow$raw(qx, qy, qz, sampler);
                if (karst != null) surface = karst.apply(surface, qx, qz, sampler, rawBiomes);
                return archipelago != null ? archipelago.apply(surface, qx, qz, sampler, rawBiomes) : surface;
            });
        }
        if (alpine != null) biome = alpine.apply(biome, x, z, sampler, rawBiomes);
        if (groves != null) biome = groves.apply(biome, x, z, sampler, rawBiomes);
        if (karst != null) biome = karst.apply(biome, x, z, sampler, rawBiomes);
        if (archipelago != null) biome = archipelago.apply(biome, x, z, sampler, rawBiomes);
        if (oases != null) biome = oases.apply(biome, x, z, sampler, rawBiomes);
        cir.setReturnValue(biome);
    }

    @Unique
    @SuppressWarnings("unchecked")
    private Holder<Biome> ow$raw(int x, int y, int z, Climate.Sampler sampler) {
        return ow$find(sampler.sample(x, y, z), x, y, z);
    }

    @Unique
    @SuppressWarnings("unchecked")
    private Holder<Biome> ow$find(Climate.TargetPoint target, int x, int y, int z) {
        Climate.ParameterList<Holder<Biome>> parameters = this.parameters();
        if (parameters instanceof IExtendedParameterList<?> extended && extended.isInitialized()) {
            return (Holder<Biome>) extended.findValuePositional(target, x, y, z);
        }
        return parameters.findValue(target);
    }

    @Unique
    @SuppressWarnings("unchecked")
    private static Holder<Biome>[] ow$abyssHolders(java.util.Set<Holder<Biome>> possible) {
        Holder<Biome> biological = possible.stream().filter(b -> b.is(OWBiomes.BIOLOGICAL_ABYSS_BIOME)).findFirst().orElse(null);
        if (biological == null) return null;
        OWAbyssClimate.Kind[] kinds = OWAbyssClimate.Kind.values();
        Holder<Biome>[] holders = new Holder[kinds.length];
        for (OWAbyssClimate.Kind kind : kinds) {
            holders[kind.ordinal()] = possible.stream().filter(b -> b.is(kind.key())).findFirst().orElse(biological);
        }
        return holders;
    }

    @Unique
    private boolean ow$resolve() {
        if (ow$grovesResolved) return true;
        if (this.parameters() instanceof IExtendedParameterList<?> extended && !extended.isInitialized()) return false;
        ow$groves = OWRedwoodGroves.create(((BiomeSource) (Object) this).possibleBiomes());
        ow$karst = OWBiomeMinimumSize.karstSpires(((BiomeSource) (Object) this).possibleBiomes());
        ow$archipelago = OWBiomeMinimumSize.volcanicArchipelago(((BiomeSource) (Object) this).possibleBiomes());
        ow$alpine = OWAlpineSites.create(((BiomeSource) (Object) this).possibleBiomes());
        ow$abyss = ow$abyssHolders(((BiomeSource) (Object) this).possibleBiomes());
        ow$oases = OWOasisSites.create(((BiomeSource) (Object) this).possibleBiomes());
        ow$scarlet = OWScarletOceanSites.create(((BiomeSource) (Object) this).possibleBiomes());
        ow$grovesResolved = true;
        return true;
    }
}
