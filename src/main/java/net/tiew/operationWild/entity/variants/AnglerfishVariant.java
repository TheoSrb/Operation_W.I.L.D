package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum AnglerfishVariant {
    DEFAULT(0),
    BLACK(1),
    PINK(2),
    RED(3),
    GREY(4);

    public static final AnglerfishVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(AnglerfishVariant::getId))
            .toArray(AnglerfishVariant[]::new);

    private final int id;

    AnglerfishVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static AnglerfishVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
