package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum MooseVariant {
    DEFAULT(0),
    BLACK(1),
    RUSSET(2);

    public enum Cosmetics {
        ;

        public final MooseVariant variant;

        Cosmetics(MooseVariant variant) {
            this.variant = variant;
        }
    }

    public static final MooseVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(MooseVariant::getId))
            .toArray(MooseVariant[]::new);

    private final int id;

    MooseVariant(int id) {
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

    public static MooseVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
