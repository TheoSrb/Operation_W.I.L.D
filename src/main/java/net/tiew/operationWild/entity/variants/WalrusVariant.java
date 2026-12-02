package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum WalrusVariant {
    DEFAULT(0),
    DARK(1);

    public enum Cosmetics {
        ;

        public final WalrusVariant variant;

        Cosmetics(WalrusVariant variant) {
            this.variant = variant;
        }
    }

    public static final WalrusVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(WalrusVariant::getId))
            .toArray(WalrusVariant[]::new);

    private final int id;

    WalrusVariant(int id) {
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

    public static WalrusVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
