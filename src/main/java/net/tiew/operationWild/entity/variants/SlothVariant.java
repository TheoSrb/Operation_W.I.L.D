package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum SlothVariant {
    DEFAULT(0),
    GREY(1);

    public enum Cosmetics {
        ;

        public final SlothVariant variant;

        Cosmetics(SlothVariant variant) {
            this.variant = variant;
        }
    }

    public static final SlothVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(SlothVariant::getId))
            .toArray(SlothVariant[]::new);

    private final int id;

    SlothVariant(int id) {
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

    public static SlothVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
