package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.tiew.operationWild.worldgen.OWAbyssCaverns;
import net.tiew.operationWild.worldgen.OWIcebergSea;
import net.tiew.operationWild.worldgen.OWScarletOcean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseChunkGeneratorAbyssMixin {

    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("HEAD"))
    private void ow$carveAbyss(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
        boolean[][] shaped = OWScarletOcean.apply((NoiseBasedChunkGenerator) (Object) this, random, chunk);
        shaped = OWIcebergSea.sink((NoiseBasedChunkGenerator) (Object) this, random, chunk, shaped);
        OWAbyssCaverns.apply((NoiseBasedChunkGenerator) (Object) this, random, chunk, shaped);
    }

    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("TAIL"))
    private void ow$settleAbyss(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
        OWAbyssCaverns.settle(chunk);
    }

    @Inject(method = "applyCarvers", at = @At("TAIL"))
    private void ow$refloodAbyss(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step, CallbackInfo ci) {
        OWAbyssCaverns.refill((NoiseBasedChunkGenerator) (Object) this, random, chunk);
        OWIcebergSea.freeze((NoiseBasedChunkGenerator) (Object) this, random, chunk);
    }

    @WrapOperation(method = "applyCarvers", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkAccess;carverBiome(Ljava/util/function/Supplier;)Lnet/minecraft/world/level/biome/BiomeGenerationSettings;"))
    private BiomeGenerationSettings ow$skipRavinesAboveAbyss(ChunkAccess start, Supplier<BiomeGenerationSettings> settings, Operation<BiomeGenerationSettings> original, @Local(argsOnly = true) RandomState random) {
        Supplier<BiomeGenerationSettings> wrapped = () -> OWAbyssCaverns.carverSettings((NoiseBasedChunkGenerator) (Object) this, random, start.getPos(), settings);
        return original.call(start, wrapped);
    }
}
