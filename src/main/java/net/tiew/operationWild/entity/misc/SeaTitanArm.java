package net.tiew.operationWild.entity.misc;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public enum SeaTitanArm {
    BASIC(7.0),
    ANCHOR(26.0),
    TRANQUILIZER(64.0),
    DRILL(8.0),
    SHIELD(7.0),
    PULSE(10.0),
    RIVETER(24.0);

    static final int CODE_BITS = 4;
    private static final int CODE_MASK = (1 << CODE_BITS) - 1;
    private static final SeaTitanArm[] VALUES = values();

    final double sight;

    SeaTitanArm(double sight) {
        this.sight = sight;
    }

    boolean isAssisted() {
        return this == ANCHOR || this == TRANQUILIZER;
    }

    boolean isHeld() {
        return this == DRILL || this == SHIELD || this == PULSE || this == RIVETER;
    }

    boolean isUnique() {
        return this == TRANQUILIZER || this == RIVETER;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static int encode(@Nullable SeaTitanArm type, int arm) {
        return type == null ? 0 : type.ordinal() + 1 << arm * CODE_BITS;
    }

    @Nullable
    static SeaTitanArm decode(int fitted, int arm) {
        int code = fitted >> arm * CODE_BITS & CODE_MASK;
        return code == 0 ? null : VALUES[code - 1];
    }
}
