package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum KomodoDragonVariant {
    DEFAULT(0),
    GREEN(1),
    RED(2);

    public enum Cosmetics {
        ;

        public final KomodoDragonVariant variant;

        Cosmetics(KomodoDragonVariant variant) {
            this.variant = variant;
        }
    }

    public static final KomodoDragonVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(KomodoDragonVariant::getId))
            .toArray(KomodoDragonVariant[]::new);

    private final int id;

    KomodoDragonVariant(int id) {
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

    public static KomodoDragonVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
