package net.tiew.operationWild.entity.resurrection;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

public enum OWRitualGuardian {
    EXECUTIONER(() -> EntityType.VINDICATOR, 4.0, 0.5, 0.3),
    CINDER_BRUTE(() -> EntityType.PIGLIN_BRUTE, 2.5, 0.3, 0.25),
    CONJURER(() -> EntityType.EVOKER, 5.0, 0.0, 0.3),
    DEVOURER(() -> EntityType.RAVAGER, 1.5, 0.25, 0.1),
    ANCIENT_DEVOURER(() -> EntityType.RAVAGER, 2.5, 0.5, 0.25);

    private final Supplier<EntityType<?>> type;
    private final double healthBonus;
    private final double damageBonus;
    private final double scaleBonus;

    OWRitualGuardian(Supplier<EntityType<?>> type, double healthBonus, double damageBonus, double scaleBonus) {
        this.type = type;
        this.healthBonus = healthBonus;
        this.damageBonus = damageBonus;
        this.scaleBonus = scaleBonus;
    }

    public static OWRitualGuardian forTier(int tier) {
        OWRitualGuardian[] all = values();
        return all[Mth.clamp(tier, 1, all.length) - 1];
    }

    public EntityType<?> type() { return type.get(); }
    public double healthBonus() { return healthBonus; }
    public double damageBonus() { return damageBonus; }
    public double scaleBonus() { return scaleBonus; }
}
