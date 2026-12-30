package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.SnowAndFreezeFeature;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SnowAndFreezeFeature.class)
public class IcebergSeaTopLayerMixin {

    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean ow$keepSeaOpen(Biome biome, LevelReader level, BlockPos pos, boolean mustBeAtEdge, Operation<Boolean> original) {
        return original.call(biome, level, pos, mustBeAtEdge) && !level.getBiome(pos).is(OWBiomes.ICEBERG_SEA_BIOME);
    }

    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean ow$keepOwnSnow(Biome biome, LevelReader level, BlockPos pos, Operation<Boolean> original) {
        return original.call(biome, level, pos) && !level.getBiome(pos).is(OWBiomes.ICEBERG_SEA_BIOME);
    }
}
