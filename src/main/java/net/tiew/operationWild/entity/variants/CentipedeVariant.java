package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum CentipedeVariant {
    DEFAULT(0),
    RED(1),
    GREEN(2),
    ORANGE(3);

    public enum Cosmetics {
        ;

        public final CentipedeVariant variant;

        Cosmetics(CentipedeVariant variant) {
            this.variant = variant;
        }
    }

    public static final CentipedeVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(CentipedeVariant::getId))
            .toArray(CentipedeVariant[]::new);

    private final int id;

    CentipedeVariant(int id) {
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

    public static CentipedeVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
