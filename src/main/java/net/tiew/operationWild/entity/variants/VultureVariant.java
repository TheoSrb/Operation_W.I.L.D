package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum VultureVariant {
    DEFAULT(0),
    GRIFFON(1),
    CINEREOUS(2);

    public enum Cosmetics {
        ;

        public final VultureVariant variant;

        Cosmetics(VultureVariant variant) {
            this.variant = variant;
        }
    }

    public static final VultureVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(VultureVariant::getId))
            .toArray(VultureVariant[]::new);

    private final int id;

    VultureVariant(int id) {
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

    public static VultureVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
