package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum ToucanVariant {
    DEFAULT(0),
    KEEL_BILLED(1),
    RED_BILLED(2),
    ARIEL(3);

    public enum Cosmetics {
        ;

        public final ToucanVariant variant;

        Cosmetics(ToucanVariant variant) {
            this.variant = variant;
        }
    }

    public static final ToucanVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(ToucanVariant::getId))
            .toArray(ToucanVariant[]::new);

    private final int id;

    ToucanVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public boolean isCosmetic() {
        for (Cosmetics c : Cosmetics.values()) {
            if (c.variant == this) return true;
        }
        return false;
    }

    public static ToucanVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
