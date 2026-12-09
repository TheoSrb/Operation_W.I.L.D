package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum OrangutanVariant {
    DEFAULT(0),
    SUMATRA(1),
    DARK(2);

    public enum Cosmetics {
        ;

        public final OrangutanVariant variant;

        Cosmetics(OrangutanVariant variant) {
            this.variant = variant;
        }
    }

    public static final OrangutanVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(OrangutanVariant::getId))
            .toArray(OrangutanVariant[]::new);

    private final int id;

    OrangutanVariant(int id) {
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

    public static OrangutanVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
