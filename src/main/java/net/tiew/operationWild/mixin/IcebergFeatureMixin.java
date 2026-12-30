package net.tiew.operationWild.mixin;

import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.IcebergFeature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IcebergFeature.class)
public class IcebergFeatureMixin {

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void ow$leaveIcebergSea(FeaturePlaceContext<BlockStateConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
        if (context.level().getBiome(context.origin().atY(context.chunkGenerator().getSeaLevel())).is(OWBiomes.ICEBERG_SEA_BIOME)) cir.setReturnValue(false);
    }
}
