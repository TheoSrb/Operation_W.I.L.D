package net.tiew.operationWild.entity.misc;

public record SubmarineLamp(double right, double up, double forward, float radius, float spread) {

    public SubmarineLamp(double right, double up, double forward) {
        this(right, up, forward, 0.0f, 0.0f);
    }
}
