package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum CassowaryVariant {
    DEFAULT(0),
    BLACK(1),
    BROWN(2);

    public enum Cosmetics {
        ;

        public final CassowaryVariant variant;

        Cosmetics(CassowaryVariant variant) {
            this.variant = variant;
        }
    }

    public static final CassowaryVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(CassowaryVariant::getId))
            .toArray(CassowaryVariant[]::new);

    private final int id;

    CassowaryVariant(int id) {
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

    public static CassowaryVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
