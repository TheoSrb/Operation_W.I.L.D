package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum MantaVariant {
    DEFAULT(0),
    AQUA(1),
    DARK(2);

    public enum Cosmetics {
        ;

        public final MantaVariant variant;

        Cosmetics(MantaVariant variant) {
            this.variant = variant;
        }
    }

    public static final MantaVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(MantaVariant::getId))
            .toArray(MantaVariant[]::new);

    private final int id;

    MantaVariant(int id) {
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

    public static MantaVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
