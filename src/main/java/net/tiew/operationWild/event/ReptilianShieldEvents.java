package net.tiew.operationWild.event;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.ReptilianShieldItem;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class ReptilianShieldEvents {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!event.getOriginalBlock() || !event.getBlocked()) return;
        LivingEntity defender = event.getEntity();
        if (defender.level().isClientSide() || !defender.getUseItem().is(OWItems.REPTILIAN_SHIELD.get())) return;

        DamageSource source = event.getDamageSource();
        if (source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypes.THORNS)) return;
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || attacker == defender) return;

        float reflected = Mth.clamp(event.getOriginalBlockedDamage() * ReptilianShieldItem.REFLECTED_SHARE,
                ReptilianShieldItem.MIN_REFLECTED, ReptilianShieldItem.MAX_REFLECTED);
        attacker.hurt(defender.damageSources().thorns(defender), reflected);
    }
}
