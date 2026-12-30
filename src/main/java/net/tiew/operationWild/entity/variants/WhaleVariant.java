package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum WhaleVariant {
    DEFAULT(0),
    GREY(1),
    BLUE(2);

    public static final WhaleVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(WhaleVariant::getId))
            .toArray(WhaleVariant[]::new);

    private final int id;

    WhaleVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static WhaleVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
