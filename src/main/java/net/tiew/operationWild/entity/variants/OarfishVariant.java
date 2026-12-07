package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum OarfishVariant {
    DEFAULT(0),
    PEARL(1);

    public enum Cosmetics {
        ;

        public final OarfishVariant variant;

        Cosmetics(OarfishVariant variant) {
            this.variant = variant;
        }
    }

    public static final OarfishVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(OarfishVariant::getId))
            .toArray(OarfishVariant[]::new);

    private final int id;

    OarfishVariant(int id) {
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

    public static OarfishVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
