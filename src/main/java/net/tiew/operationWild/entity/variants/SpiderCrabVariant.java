package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum SpiderCrabVariant {
    DEFAULT(0),
    RED(1),
    BROWN(2),
    PINK(3);

    public enum Cosmetics {
        ;

        public final SpiderCrabVariant variant;

        Cosmetics(SpiderCrabVariant variant) {
            this.variant = variant;
        }
    }

    public static final SpiderCrabVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(SpiderCrabVariant::getId))
            .toArray(SpiderCrabVariant[]::new);

    private final int id;

    SpiderCrabVariant(int id) {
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

    public static SpiderCrabVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
