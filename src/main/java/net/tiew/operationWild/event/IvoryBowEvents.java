package net.tiew.operationWild.event;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.IvoryBowItem;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class IvoryBowEvents {

    private static final Map<LivingEntity, Long> NEXT_FRACTURE = new WeakHashMap<>();

    @SubscribeEvent
    public static void onArrowDamage(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.getNewDamage() <= 0f || !target.isAlive()) return;
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow arrow) || !arrow.isCritArrow()) return;

        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || !weapon.is(OWItems.IVORY_BOW.get())) return;
        if (target instanceof OWBossEntity || target.getType().is(Tags.EntityTypes.BOSSES)) return;

        long now = target.level().getGameTime();
        Long next = NEXT_FRACTURE.get(target);
        if (next != null && now < next && next - now <= IvoryBowItem.FRACTURE_REST_TICKS) return;

        NEXT_FRACTURE.put(target, now + IvoryBowItem.FRACTURE_REST_TICKS);
        target.addEffect(new MobEffectInstance(OWEffects.FRACTURE.getDelegate(), IvoryBowItem.FRACTURE_TICKS, 0), arrow.getOwner());
        target.level().playSound(null, target.getX(), target.getY(0.5), target.getZ(), SoundEvents.SKELETON_HURT, target.getSoundSource(), 0.9f, 0.6f);
    }
}
