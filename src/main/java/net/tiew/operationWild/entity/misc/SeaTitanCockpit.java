package net.tiew.operationWild.entity.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.entity.client.render.SeaTitanRenderer;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public final class SeaTitanCockpit {

    private static final float COCKPIT_VIEW_SWAY = 0.4f;
    private static final float ORBIT_VIEW_SWAY = 0.12f;

    private SeaTitanCockpit() {
    }

    static Matrix4f pose(SeaTitanEntity titan, float partialTick) {
        return renderer(titan).poseCockpit(titan, partialTick);
    }

    static Vec3 carry(SeaTitanEntity titan, Matrix4f pose, double right, double up, double forward, float partialTick) {
        Vector3f point = renderer(titan).restPointInCockpit(titan, right, up, forward);
        pose.transformPosition(point).rotate(modelFrame(titan, partialTick));
        return new Vec3(point.x, point.y + titan.getHullPivotHeight(), point.z);
    }

    public static void swayCamera(ViewportEvent.ComputeCameraAngles event, SeaTitanEntity titan, double intensity) {
        float partialTick = (float) event.getPartialTick();
        boolean firstPerson = Minecraft.getInstance().options.getCameraType().isFirstPerson();
        float share = (float) Mth.clamp((firstPerson ? COCKPIT_VIEW_SWAY : ORBIT_VIEW_SWAY) * intensity, 0.0, 1.0);

        Quaternionf frame = modelFrame(titan, partialTick);
        Quaternionf hull = new Quaternionf(frame)
                .mul(pose(titan, partialTick).getNormalizedRotation(new Quaternionf()))
                .mul(new Quaternionf(frame).invert());
        Quaternionf view = new Quaternionf().slerp(hull, share).mul(new Quaternionf().rotationYXZ(
                Mth.PI - event.getYaw() * Mth.DEG_TO_RAD,
                -event.getPitch() * Mth.DEG_TO_RAD,
                -event.getRoll() * Mth.DEG_TO_RAD));

        Vector3f angles = view.getEulerAnglesYXZ(new Vector3f());
        event.setYaw((Mth.PI - angles.y) * Mth.RAD_TO_DEG);
        event.setPitch(-angles.x * Mth.RAD_TO_DEG);
        event.setRoll(-angles.z * Mth.RAD_TO_DEG);
    }

    private static Quaternionf modelFrame(SeaTitanEntity titan, float partialTick) {
        return new Quaternionf()
                .rotationY((180.0f - titan.getViewYRot(partialTick)) * Mth.DEG_TO_RAD)
                .rotateZ(Mth.PI);
    }

    private static SeaTitanRenderer renderer(SeaTitanEntity titan) {
        return (SeaTitanRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(titan);
    }
}
