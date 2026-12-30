package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum GoblinSharkVariant {
    DEFAULT(0),
    GREY(1),
    BROWN(2),
    PINK(3);

    public static final GoblinSharkVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(GoblinSharkVariant::getId))
            .toArray(GoblinSharkVariant[]::new);

    private final int id;

    GoblinSharkVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static GoblinSharkVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
