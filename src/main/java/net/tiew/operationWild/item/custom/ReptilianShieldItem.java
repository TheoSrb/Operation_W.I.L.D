package net.tiew.operationWild.item.custom;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.tiew.operationWild.item.OWItems;

public class ReptilianShieldItem extends ShieldItem {

    public static final int DURABILITY = 672;
    public static final float REFLECTED_SHARE = 0.3f;
    public static final float MIN_REFLECTED = 1f;
    public static final float MAX_REFLECTED = 10f;
    public static final float CRUSH_RESISTANCE = 2f;

    public ReptilianShieldItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(OWItems.CROCODILE_SCALE.get());
    }
}
