package net.tiew.operationWild.entity.platform;

import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

public interface IOWPlatformCarrier {

    @Nullable
    OWPlatform getPlatform();

    boolean canBuildOnPlatform(Player player);

    float platformScale();

    default double platformPoseDrop() {
        return 0.0;
    }

    default int platformBlockLimit() {
        return Integer.MAX_VALUE;
    }

    default float platformOverloadPenalty() {
        return 0.05f;
    }

    default boolean platformDismountOnDeck() {
        return true;
    }

    default double platformBackHeight() {
        return 0.0;
    }

    default float platformRoll(float partialTick) {
        return 0f;
    }

    default float platformPitch(float partialTick) {
        return 0f;
    }

    default double platformTiltPivotUp() {
        return 0.0;
    }

    default float platformCameraRoll(float partialTick) {
        return 0f;
    }

    default boolean platformCollidable() {
        return true;
    }

    void onPlatformChanged();

    void flushPlatform();

    void receivePlatformBlocks(OWPlatformBlocks blocks);
}
