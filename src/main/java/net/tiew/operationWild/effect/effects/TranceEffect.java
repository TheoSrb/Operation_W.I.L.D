package net.tiew.operationWild.effect.effects;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWStun;

public class TranceEffect extends MobEffect {

    public TranceEffect(MobEffectCategory category, int color) {
        super(category, color);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "effect.trance_speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.FLYING_SPEED, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "effect.trance_flying_speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "effect.trance_jump"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide() || !(entity instanceof Mob mob)) return true;
        OWStun.stopGoals(mob);
        mob.getNavigation().stop();
        mob.setTarget(null);
        mob.setAggressive(false);
        mob.setJumping(false);
        mob.setZza(0f);
        mob.setXxa(0f);
        if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
        if (mob instanceof net.minecraft.world.entity.animal.FlyingAnimal && mob.isNoGravity()) mob.setNoGravity(false);
        if (!mob.onGround() && !mob.isInWater()) {
            Vec3 motion = mob.getDeltaMovement();
            mob.setDeltaMovement(motion.x * 0.6, Math.min(motion.y, 0.0), motion.z * 0.6);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
