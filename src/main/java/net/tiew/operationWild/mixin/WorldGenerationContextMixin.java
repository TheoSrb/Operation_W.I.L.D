package net.tiew.operationWild.mixin;

import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.tiew.operationWild.worldgen.OWWorldDepth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldGenerationContext.class)
public abstract class WorldGenerationContextMixin {

    @Shadow
    @Final
    @Mutable
    private int minY;

    @Shadow
    @Final
    @Mutable
    private int height;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ow$keepReferenceBottom(ChunkGenerator generator, LevelHeightAccessor level, CallbackInfo ci) {
        Object self = this;
        if (!(self instanceof PlacementContext) && !(self instanceof CarvingContext)) return;
        if (this.minY != OWWorldDepth.MIN_Y || !OWWorldDepth.isOverworld(generator)) return;
        this.minY += OWWorldDepth.EXTENSION;
        this.height -= OWWorldDepth.EXTENSION;
    }
}
