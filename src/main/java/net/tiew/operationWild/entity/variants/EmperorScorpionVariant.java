package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum EmperorScorpionVariant {
    DEFAULT(0),
    RED(1),
    BLUE(2),
    BROWN(3);

    public enum Cosmetics {
        ;

        public final EmperorScorpionVariant variant;

        Cosmetics(EmperorScorpionVariant variant) {
            this.variant = variant;
        }
    }

    public static final EmperorScorpionVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(EmperorScorpionVariant::getId))
            .toArray(EmperorScorpionVariant[]::new);

    private final int id;

    EmperorScorpionVariant(int id) {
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

    public static EmperorScorpionVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
