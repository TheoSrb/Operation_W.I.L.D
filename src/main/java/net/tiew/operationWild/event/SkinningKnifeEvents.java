package net.tiew.operationWild.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.item.custom.SkinningKnifeItem;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class SkinningKnifeEvents {

    private SkinningKnifeEvents() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDrops(LivingDropsEvent event) {
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || !(weapon.getItem() instanceof SkinningKnifeItem)) return;
        if (!(event.getSource().getEntity() instanceof Player) || !isBeast(event.getEntity())) return;

        List<ItemEntity> extras = new ArrayList<>();
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (stack.isEmpty() || !stack.is(OWTags.Items.SKINNING_YIELDS)) continue;
            ItemEntity extra = new ItemEntity(drop.level(), drop.getX(), drop.getY(), drop.getZ(),
                    stack.copyWithCount(SkinningKnifeItem.bonus(stack.getCount())));
            extra.setDefaultPickUpDelay();
            extras.add(extra);
        }
        event.getDrops().addAll(extras);
    }

    private static boolean isBeast(LivingEntity victim) {
        if (victim instanceof OWBossEntity) return false;
        return victim instanceof OWEntity || victim instanceof Animal || victim instanceof WaterAnimal;
    }
}
