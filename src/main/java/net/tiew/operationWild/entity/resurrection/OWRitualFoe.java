package net.tiew.operationWild.entity.resurrection;

import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.entity.OWEntityRegistry;

import java.util.function.Supplier;

public enum OWRitualFoe {
    ZOMBIE(() -> EntityType.ZOMBIE, 1.0f, 1),
    HUSK(() -> EntityType.HUSK, 1.0f, 1),
    SKELETON(() -> EntityType.SKELETON, 1.5f, 1),
    SPIDER(() -> EntityType.SPIDER, 1.0f, 1),
    FENNEC(() -> OWEntityRegistry.FENNEC.get(), 1.5f, 1),
    STRAY(() -> EntityType.STRAY, 1.5f, 2),
    BOGGED(() -> EntityType.BOGGED, 1.5f, 2),
    CAVE_SPIDER(() -> EntityType.CAVE_SPIDER, 1.0f, 2),
    DROWNED(() -> EntityType.DROWNED, 1.5f, 2),
    CREEPER(() -> EntityType.CREEPER, 2.0f, 2),
    WITCH(() -> EntityType.WITCH, 2.5f, 2),
    CASSOWARY(() -> OWEntityRegistry.CASSOWARY.get(), 2.5f, 2),
    PRAYING_MANTIS(() -> OWEntityRegistry.PRAYING_MANTIS.get(), 2.5f, 2),
    CENTIPEDE(() -> OWEntityRegistry.CENTIPEDE.get(), 2.5f, 2),
    EMPEROR_SCORPION(() -> OWEntityRegistry.EMPEROR_SCORPION.get(), 3.0f, 2),
    KOMODO_DRAGON(() -> OWEntityRegistry.KOMODO_DRAGON.get(), 3.0f, 2),
    VINDICATOR(() -> EntityType.VINDICATOR, 3.0f, 3),
    PILLAGER(() -> EntityType.PILLAGER, 2.5f, 3),
    BREEZE(() -> EntityType.BREEZE, 3.0f, 3),
    TIGER(() -> OWEntityRegistry.TIGER.get(), 4.0f, 3),
    LION(() -> OWEntityRegistry.LION.get(), 4.0f, 3),
    GORILLA(() -> OWEntityRegistry.GORILLA.get(), 4.0f, 3),
    WITHER_SKELETON(() -> EntityType.WITHER_SKELETON, 4.0f, 4),
    EVOKER(() -> EntityType.EVOKER, 5.0f, 4),
    PIGLIN_BRUTE(() -> EntityType.PIGLIN_BRUTE, 5.0f, 4),
    CROCODILE(() -> OWEntityRegistry.CROCODILE.get(), 5.0f, 4),
    KODIAK(() -> OWEntityRegistry.KODIAK.get(), 5.5f, 4),
    ILLUSIONER(() -> EntityType.ILLUSIONER, 6.0f, 5),
    RAVAGER(() -> EntityType.RAVAGER, 8.0f, 5),
    HIPPOPOTAMUS(() -> OWEntityRegistry.HIPPOPOTAMUS.get(), 7.0f, 5),
    RHINOCEROS(() -> OWEntityRegistry.RHINOCEROS.get(), 8.0f, 5);

    private final Supplier<EntityType<?>> type;
    private final float cost;
    private final int threat;

    OWRitualFoe(Supplier<EntityType<?>> type, float cost, int threat) {
        this.type = type;
        this.cost = cost;
        this.threat = threat;
    }

    public EntityType<?> type() { return type.get(); }
    public float cost() { return cost; }
    public int threat() { return threat; }
}
