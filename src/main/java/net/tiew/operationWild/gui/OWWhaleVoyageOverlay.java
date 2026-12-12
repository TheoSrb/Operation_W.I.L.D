package net.tiew.operationWild.gui;

import net.minecraft.client.Minecraft;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;

public final class OWWhaleVoyageOverlay {

    private static final int ABOARD_GRACE_TICKS = 40;
    private static final double ABOARD_RANGE = 48.0;

    private static int aboardWhaleId = -1;
    private static int aboardSeenTick;

    private OWWhaleVoyageOverlay() {}

    public static WhaleEntity aboardVoyagingWhale(Minecraft mc) {
        if (mc.player == null || mc.level == null) return null;
        if (mc.player.getVehicle() instanceof WhaleEntity ridden) return ridden.isVoyaging() ? ridden : null;
        OWPlatformPhysics.StandInfo stand = OWPlatformPhysics.localStand(mc.player);
        if (stand != null && stand.platform().carrier() instanceof WhaleEntity carrier) {
            aboardWhaleId = carrier.getId();
            aboardSeenTick = mc.player.tickCount;
        }
        if (aboardWhaleId < 0 || mc.player.tickCount - aboardSeenTick > ABOARD_GRACE_TICKS) return null;
        if (!(mc.level.getEntity(aboardWhaleId) instanceof WhaleEntity aboard) || !aboard.isVoyaging()
                || aboard.distanceToSqr(mc.player) > ABOARD_RANGE * ABOARD_RANGE) return null;
        return aboard;
    }
}
