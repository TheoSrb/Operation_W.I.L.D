package net.tiew.operationWild.worldgen;

public enum OWSpawnRarity {
    VERY_COMMON("very_common"),
    COMMON("common"),
    MODERATE("moderate"),
    RARE("rare"),
    VERY_RARE("very_rare"),
    LEGENDARY("legendary");

    private final String id;

    OWSpawnRarity(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }
}
