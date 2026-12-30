package net.tiew.operationWild.entity.variants;

import java.util.Arrays;
import java.util.Comparator;

public enum PorcupineVariant {
    DEFAULT(0),
    BROWN(1),
    GREY(2);

    public static final PorcupineVariant[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(PorcupineVariant::getId))
            .toArray(PorcupineVariant[]::new);

    private final int id;

    PorcupineVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static PorcupineVariant byId(int id) {
        return BY_ID[Math.floorMod(id, BY_ID.length)];
    }
}
