package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum PrayingMantisVariant {
    DEFAULT(0),
    BROWN(1),
    PINK(2);

    public enum Cosmetics {
        ;

        public final PrayingMantisVariant variant;

        Cosmetics(PrayingMantisVariant variant) {
            this.variant = variant;
        }
    }

    public static final PrayingMantisVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(PrayingMantisVariant::getId))
            .toArray(PrayingMantisVariant[]::new);

    private final int id;

    PrayingMantisVariant(int id) {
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

    public static PrayingMantisVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
