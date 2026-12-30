package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum OwlVariant {
    DEFAULT(0),
    WHITE(1),
    GREY(2),
    BROWN(3),
    SAND(4);

    public static final OwlVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(OwlVariant::getId))
            .toArray(OwlVariant[]::new);

    private final int id;

    OwlVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static OwlVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
