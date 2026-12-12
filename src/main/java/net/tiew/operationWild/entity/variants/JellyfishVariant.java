package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum JellyfishVariant {
    DEFAULT(0),
    VIOLET(1),
    ORANGE(2),
    GREEN(3),
    PINK(4),
    YELLOW(5),
    WHITE(6);

    public enum Cosmetics {
        ;

        public final JellyfishVariant variant;

        Cosmetics(JellyfishVariant variant) {
            this.variant = variant;
        }
    }

    public static final JellyfishVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(JellyfishVariant::getId))
            .toArray(JellyfishVariant[]::new);

    private final int id;

    JellyfishVariant(int id) {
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

    public static JellyfishVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
