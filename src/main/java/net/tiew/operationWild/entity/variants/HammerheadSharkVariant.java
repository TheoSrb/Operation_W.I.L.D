package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum HammerheadSharkVariant {
    DEFAULT(0),
    GREY(1),
    BLUE(2);

    public enum Cosmetics {
        ;

        public final HammerheadSharkVariant variant;

        Cosmetics(HammerheadSharkVariant variant) {
            this.variant = variant;
        }
    }

    public static final HammerheadSharkVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(HammerheadSharkVariant::getId))
            .toArray(HammerheadSharkVariant[]::new);

    private final int id;

    HammerheadSharkVariant(int id) {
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

    public static HammerheadSharkVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
