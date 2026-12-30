package net.tiew.operationWild.entity.insect;

public interface OWInsect {

    float DEFAULT_MELEE_FACTOR = 0.6f;
    float DEFAULT_RANGED_FACTOR = 1.5f;

    default float meleeDamageFactor() {
        return DEFAULT_MELEE_FACTOR;
    }

    default float rangedDamageFactor() {
        return DEFAULT_RANGED_FACTOR;
    }

    default float corrosionFactor() {
        return 1f;
    }
}
