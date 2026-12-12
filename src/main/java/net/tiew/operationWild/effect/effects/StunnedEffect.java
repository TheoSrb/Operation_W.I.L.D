package net.tiew.operationWild.effect.effects;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.tiew.operationWild.OperationWild;

public class StunnedEffect extends MobEffect {

    public StunnedEffect(MobEffectCategory category, int color) {
        super(category, color);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "effect.stunned_speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.FLYING_SPEED, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "effect.stunned_flying_speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "effect.stunned_swim_speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "effect.stunned_jump"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) return true;
        if (entity instanceof Mob mob) {
            net.tiew.operationWild.effect.OWStun.stopGoals(mob);
            mob.getNavigation().stop();
            mob.setJumping(false);
            mob.setZza(0f);
            mob.setXxa(0f);
            if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
            if (mob instanceof net.minecraft.world.entity.animal.FlyingAnimal && mob.isNoGravity()) mob.setNoGravity(false);
            if (!mob.onGround() && !mob.isInWater()) {
                net.minecraft.world.phys.Vec3 motion = mob.getDeltaMovement();
                mob.setDeltaMovement(motion.x * 0.6, Math.min(motion.y, 0.0), motion.z * 0.6);
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
