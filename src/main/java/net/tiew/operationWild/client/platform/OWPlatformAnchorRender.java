package net.tiew.operationWild.client.platform;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.platform.OWPlatform;
import net.tiew.operationWild.entity.platform.OWPlatformOccupants;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import net.tiew.operationWild.entity.platform.OWPlatformRegistry;

import javax.annotation.Nullable;

public final class OWPlatformAnchorRender {

    private static final double MAX_CORRECTION_SQR = 16.0;

    private OWPlatformAnchorRender() {
    }

    @Nullable
    public static Vec3 renderPosition(Entity entity, float partialTick) {
        if (!entity.level().isClientSide() || OWPlatformRegistry.isEmpty(entity.level())) return null;
        OWPlatform platform;
        Vec3 from;
        Vec3 to;
        if (entity instanceof Player player ? player.isLocalPlayer() : entity.isControlledByLocalInstance()) {
            OWPlatformPhysics.AnchorInfo anchor = OWPlatformPhysics.localAnchor(entity);
            if (anchor == null) return null;
            platform = anchor.platform();
            from = anchor.gridO();
            to = anchor.grid();
        } else {
            OWPlatformOccupants.RenderAnchor anchor = OWPlatformOccupants.renderAnchor(entity);
            if (anchor == null) return null;
            platform = anchor.platform();
            from = anchor.previous();
            to = anchor.current();
        }
        return platform.interpolated(partialTick).toWorld(from.lerp(to, partialTick));
    }

    public static Vec3 offset(Entity entity, float partialTick, double fromX, double fromY, double fromZ) {
        if (entity.isPassenger()) {
            Entity root = entity.getRootVehicle();
            if (root == entity || root.isPassenger()) return Vec3.ZERO;
            return offset(root, partialTick, root.xOld, root.yOld, root.zOld);
        }
        Vec3 anchored = renderPosition(entity, partialTick);
        if (anchored == null) return Vec3.ZERO;
        double x = fromX + (entity.getX() - fromX) * partialTick;
        double y = fromY + (entity.getY() - fromY) * partialTick;
        double z = fromZ + (entity.getZ() - fromZ) * partialTick;
        Vec3 offset = new Vec3(anchored.x - x, anchored.y - y, anchored.z - z);
        return offset.lengthSqr() > MAX_CORRECTION_SQR ? Vec3.ZERO : offset;
    }
}
