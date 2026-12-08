package net.tiew.operationWild.entity.misc;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.core.OWTags;

public final class MoleFinds {

    private static final int COMMON_WEIGHT = 80;
    private static final int RARE_WEIGHT = 16;
    private static final int PRECIOUS_WEIGHT = 4;
    private static final float PROSPECT_RARE_BONUS_PER_LEVEL = 0.2f;
    private static final float PROSPECT_PRECIOUS_BONUS_PER_LEVEL = 0.06f;

    private MoleFinds() {
    }

    public static ItemStack rollWild(RandomSource random) {
        return roll(random, COMMON_WEIGHT, RARE_WEIGHT, PRECIOUS_WEIGHT, 1);
    }

    public static ItemStack rollProspect(RandomSource random, int level) {
        float rare = RARE_WEIGHT + level * PROSPECT_RARE_BONUS_PER_LEVEL;
        float precious = PRECIOUS_WEIGHT + level * PROSPECT_PRECIOUS_BONUS_PER_LEVEL;
        int bonusCount = random.nextFloat() < level / 100f ? 2 : 1;
        return roll(random, COMMON_WEIGHT, rare, precious, bonusCount);
    }

    private static ItemStack roll(RandomSource random, float common, float rare, float precious, int count) {
        float pick = random.nextFloat() * (common + rare + precious);
        TagKey<Item> tag = pick < precious ? OWTags.Items.MOLE_PRECIOUS_FINDS
                : pick < precious + rare ? OWTags.Items.MOLE_RARE_FINDS
                : OWTags.Items.MOLE_COMMON_FINDS;
        return BuiltInRegistries.ITEM.getTag(tag)
                .flatMap(set -> set.getRandomElement(random))
                .map(Holder::value)
                .map(item -> new ItemStack(item, tag == OWTags.Items.MOLE_COMMON_FINDS ? count : 1))
                .orElse(ItemStack.EMPTY);
    }
}
