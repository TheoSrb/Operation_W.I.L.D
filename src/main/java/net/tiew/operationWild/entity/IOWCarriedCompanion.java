package net.tiew.operationWild.entity;

public interface IOWCarriedCompanion {

    boolean isCarried();

    void dismountFromCarrier();

    default int carrySlot() {
        return 0;
    }

    default int awayCarrierId() {
        return -1;
    }

    default boolean escortsCarrier() {
        return false;
    }
}
