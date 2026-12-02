package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum RhinocerosVariant {
    DEFAULT(0),
    LIGHT(1),
    RED(2);

    public enum Cosmetics {
        ;

        public final RhinocerosVariant variant;

        Cosmetics(RhinocerosVariant variant) {
            this.variant = variant;
        }
    }

    public static final RhinocerosVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(RhinocerosVariant::getId))
            .toArray(RhinocerosVariant[]::new);

    private final int id;

    RhinocerosVariant(int id) {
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

    public static RhinocerosVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
