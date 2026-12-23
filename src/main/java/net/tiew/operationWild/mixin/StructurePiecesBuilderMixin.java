package net.tiew.operationWild.mixin;

import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.tiew.operationWild.worldgen.OWWorldDepth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StructurePiecesBuilder.class)
public abstract class StructurePiecesBuilderMixin {

    @ModifyVariable(method = "moveBelowSeaLevel", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int ow$keepReferenceBottom(int minY) {
        return minY == OWWorldDepth.MIN_Y ? OWWorldDepth.REFERENCE_MIN_Y : minY;
    }
}
