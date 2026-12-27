package net.tiew.operationWild.item.custom;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.item.OWFoodsProperties;
import org.jetbrains.annotations.Nullable;

public class BananaItem extends Item {

    public static final int AVERAGE_TICKS_PER_STAGE = 12000;

    public enum Ripeness {
        GREEN("green", OWFoodsProperties.GREEN_BANANA),
        UNDERRIPE("underripe", OWFoodsProperties.UNDERRIPE_BANANA),
        RIPE("ripe", OWFoodsProperties.RIPE_BANANA),
        SPECKLED("speckled", OWFoodsProperties.SPECKLED_BANANA),
        SPOTTED("spotted", OWFoodsProperties.SPOTTED_BANANA),
        OVERRIPE("overripe", OWFoodsProperties.OVERRIPE_BANANA);

        private static final Ripeness[] STAGES = values();
        public static final int LAST = STAGES.length - 1;

        private final String id;
        private final FoodProperties food;

        Ripeness(String id, FoodProperties food) {
            this.id = id;
            this.food = food;
        }

        public String getId() {
            return this.id;
        }

        public float getModelValue() {
            return this.ordinal() / (float) LAST;
        }
    }

    public BananaItem(Properties properties) {
        super(properties);
    }

    public static Ripeness getRipeness(ItemStack stack) {
        return Ripeness.STAGES[Mth.clamp(stack.getOrDefault(OWDataComponentTypes.BANANA_RIPENESS.get(), 0), 0, Ripeness.LAST)];
    }

    public static ItemStack withRipeness(ItemStack stack, Ripeness ripeness) {
        if (ripeness == Ripeness.GREEN) {
            stack.remove(OWDataComponentTypes.BANANA_RIPENESS.get());
        } else {
            stack.set(OWDataComponentTypes.BANANA_RIPENESS.get(), ripeness.ordinal());
        }
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !(entity instanceof Player player) || player.getUseItem() == stack) return;
        int stage = getRipeness(stack).ordinal();
        if (stage >= Ripeness.LAST || level.getRandom().nextInt(AVERAGE_TICKS_PER_STAGE) != 0) return;
        withRipeness(stack, Ripeness.STAGES[stage + 1]);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (getRipeness(stack) == Ripeness.OVERRIPE) OWAdvancementAwards.grant(entity, OWAdvancements.OVERRIPE);
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity entity) {
        return getRipeness(stack).food;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return this.getDescriptionId() + "." + getRipeness(stack).getId();
    }
}
