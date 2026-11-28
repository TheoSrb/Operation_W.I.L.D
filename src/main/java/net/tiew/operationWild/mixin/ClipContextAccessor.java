package net.tiew.operationWild.mixin;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClipContext.class)
public interface ClipContextAccessor {

    @Accessor("block")
    ClipContext.Block ow$block();

    @Accessor("collisionContext")
    CollisionContext ow$collisionContext();
}
