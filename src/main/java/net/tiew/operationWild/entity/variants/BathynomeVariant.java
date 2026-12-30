package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum BathynomeVariant {
    DEFAULT(0),
    BLACK(1),
    RUSSET(2),
    GREY(3);

    public static final BathynomeVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(BathynomeVariant::getId))
            .toArray(BathynomeVariant[]::new);

    private final int id;

    BathynomeVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static BathynomeVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
