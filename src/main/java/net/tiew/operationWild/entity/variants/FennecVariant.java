package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum FennecVariant {
    DEFAULT(0),
    RED(1);

    public enum Cosmetics {
        ;

        public final FennecVariant variant;

        Cosmetics(FennecVariant variant) {
            this.variant = variant;
        }
    }

    public static final FennecVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(FennecVariant::getId))
            .toArray(FennecVariant[]::new);

    private final int id;

    FennecVariant(int id) {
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

    public static FennecVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
