package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Mob.class)
public interface MobControlInvoker {

    @Invoker("updateControlFlags")
    void ow$updateControlFlags();
}
