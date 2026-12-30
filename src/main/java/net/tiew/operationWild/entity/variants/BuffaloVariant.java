package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum BuffaloVariant {
    DEFAULT(0),
    BROWN(1),
    GREY(2),
    RUSSET(3);

    public enum Cosmetics {
        ;

        public final BuffaloVariant variant;

        Cosmetics(BuffaloVariant variant) {
            this.variant = variant;
        }
    }

    public static final BuffaloVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(BuffaloVariant::getId))
            .toArray(BuffaloVariant[]::new);

    private final int id;

    BuffaloVariant(int id) {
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

    public static BuffaloVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
