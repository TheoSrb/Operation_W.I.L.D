package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobPlatformMixin {

    @Shadow
    @Final
    protected GoalSelector goalSelector;

    @Inject(method = "updateControlFlags", at = @At("TAIL"))
    private void ow$holdStillOnPlatform(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (OWPlatformPhysics.isSettledOnPlatform(mob)) {
            this.goalSelector.setControlFlag(Goal.Flag.MOVE, false);
            this.goalSelector.setControlFlag(Goal.Flag.JUMP, false);
        }
    }
}
