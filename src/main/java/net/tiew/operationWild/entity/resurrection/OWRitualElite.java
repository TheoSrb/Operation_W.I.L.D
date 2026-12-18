package net.tiew.operationWild.entity.resurrection;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.tiew.operationWild.OperationWild;

public enum OWRitualElite {
    COLOSSUS,
    FURY,
    BULWARK,
    VENOM;

    public static final String VENOM_TAG = "OWRitualVenom";

    public void apply(Mob mob) {
        switch (this) {
            case COLOSSUS -> {
                modify(mob, Attributes.SCALE, "elite_scale", 0.4, AttributeModifier.Operation.ADD_VALUE);
                modify(mob, Attributes.MAX_HEALTH, "elite_max_health", 1.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                modify(mob, Attributes.KNOCKBACK_RESISTANCE, "elite_knockback_resistance", 0.6, AttributeModifier.Operation.ADD_VALUE);
            }
            case FURY -> {
                modify(mob, Attributes.MOVEMENT_SPEED, "elite_movement_speed", 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                modify(mob, Attributes.ATTACK_DAMAGE, "elite_attack_damage", 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            }
            case BULWARK -> {
                modify(mob, Attributes.ARMOR, "elite_armor", 10.0, AttributeModifier.Operation.ADD_VALUE);
                modify(mob, Attributes.ARMOR_TOUGHNESS, "elite_armor_toughness", 6.0, AttributeModifier.Operation.ADD_VALUE);
                modify(mob, Attributes.MAX_HEALTH, "elite_max_health", 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            }
            case VENOM -> {
                modify(mob, Attributes.MAX_HEALTH, "elite_max_health", 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                mob.getPersistentData().putBoolean(VENOM_TAG, true);
            }
        }
    }

    public static void modify(Mob mob, Holder<Attribute> attribute, String key, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance == null) return;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ritual_" + key);
        if (instance.hasModifier(id)) return;
        instance.addPermanentModifier(new AttributeModifier(id, amount, operation));
    }
}
