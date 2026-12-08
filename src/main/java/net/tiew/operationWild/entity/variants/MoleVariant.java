package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum MoleVariant {
    DEFAULT(0),
    BROWN(1),
    FADED(2),
    DARK(3);

    public enum Cosmetics {
        ;

        public final MoleVariant variant;

        Cosmetics(MoleVariant variant) {
            this.variant = variant;
        }
    }

    public static final MoleVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(MoleVariant::getId))
            .toArray(MoleVariant[]::new);

    private final int id;

    MoleVariant(int id) {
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

    public static MoleVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
