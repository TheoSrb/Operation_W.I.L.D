package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.OWRiderSmoothing;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.terrestrial.FennecEntity;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.FennecModel;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;
import net.tiew.operationWild.event.ClientEvents;
import org.joml.Quaternionf;

public class FennecRenderer extends OWEntityRenderer<FennecEntity, FennecModel<FennecEntity>> {

    private static final float SHADOW_RADIUS = 0.3f;
    private static final double CAMERA_CLEARANCE_SQR = 0.8 * 0.8;
    private static final double CAMERA_CLEARANCE_HEIGHT = 0.9;
    private static final double RETURN_CAMERA_CLEARANCE_SQR = 0.85 * 0.85;
    private static final float BODY_CENTER = 0.5f;
    private static final float CHARGE_GRAB_TICKS = 3f;
    private static final float CHARGE_LIFT = 0.05f;
    private static final float CHARGE_TILT = 14f;
    private static final float VANILLA_RIDER_YAW_LIMIT = 85f;
    private static final float VANILLA_RIDER_YAW_PULL_SQR = 2500f;
    private static final float VANILLA_RIDER_YAW_PULL = 0.2f;

    public FennecRenderer(EntityRendererProvider.Context context) {
        super(context, new FennecModel<>(context.bakeLayer(FennecModel.LAYER_LOCATION)), SHADOW_RADIUS);
        this.addLayer(new OWInjuryLayer<>(this, "fennec"));
    }

    @Override
    public ResourceLocation getTextureLocation(FennecEntity fennec) {
        return SkinRegistry.FennecSkins.get(fennec.getVariant()).getTexture();
    }

    @Override
    public void render(FennecEntity fennec, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Player carrier = fennec.getCarrier();

        if (!FennecModel.RENDER_AS_GROUNDED && hugsLocalCamera(fennec, carrier)) return;

        if (carrier == null || FennecModel.RENDER_AS_GROUNDED) {
            float blend = FennecModel.RENDER_AS_GROUNDED ? 0f : fennec.climbScaleBlend(partialTicks);
            this.shadowRadius = SHADOW_RADIUS * (1f - blend);
            float shrink = Mth.lerp(blend, 1f, FennecEntity.CARRIED_SCALE);
            poseStack.pushPose();
            poseStack.scale(shrink, shrink, shrink);
            super.render(fennec, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            poseStack.popPose();
            return;
        }

        this.shadowRadius = 0f;
        OWEntity mount = carrier.getVehicle() instanceof OWEntity ridden ? ridden : null;
        poseStack.pushPose();
        float anchorYaw = neckAnchorYaw(carrier, partialTicks);
        Vec3 offset = applyNeckAnchor(fennec, carrier, partialTicks, poseStack, anchorYaw);

        if (mount != null) applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, offset);
        applyNeckFacing(fennec, partialTicks, poseStack, anchorYaw);

        poseStack.scale(FennecEntity.CARRIED_SCALE, FennecEntity.CARRIED_SCALE, FennecEntity.CARRIED_SCALE);
        super.render(fennec, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @Override
    protected void setupRotations(FennecEntity fennec, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        if (!FennecModel.RENDER_AS_GROUNDED && fennec.getCarrier() == null && fennec.isPouncing()) {
            float pitch = Mth.lerp(partialTicks, fennec.xRotO, fennec.getXRot());
            poseStack.translate(0f, BODY_CENTER * scale, 0f);
            poseStack.mulPose(Axis.YP.rotationDegrees(-yBodyRot));
            poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
            poseStack.mulPose(Axis.YP.rotationDegrees(yBodyRot));
            poseStack.translate(0f, -BODY_CENTER * scale, 0f);
        }
        super.setupRotations(fennec, poseStack, bob, yBodyRot, partialTicks, scale);
    }

    private static boolean hugsLocalCamera(FennecEntity fennec, Player carrier) {
        Minecraft minecraft = Minecraft.getInstance();
        Player viewer = minecraft.player;
        if (viewer == null || !minecraft.options.getCameraType().isFirstPerson()) return false;
        if (carrier != null) return carrier == viewer;
        if (fennec.isPouncing()) {
            return fennec.getPounceCarrierId() == viewer.getId()
                    && fennec.position().distanceToSqr(viewer.getEyePosition()) < RETURN_CAMERA_CLEARANCE_SQR;
        }
        if (!fennec.isClimbing()) return false;
        double dx = fennec.getX() - viewer.getX();
        double dz = fennec.getZ() - viewer.getZ();
        return dx * dx + dz * dz < CAMERA_CLEARANCE_SQR && fennec.getY() > viewer.getY() + CAMERA_CLEARANCE_HEIGHT;
    }

    private static float neckAnchorYaw(Player carrier, float partialTicks) {
        if (carrier.getVehicle() instanceof OWEntity mount) return Mth.rotLerp(partialTicks, mount.yBodyRotO, mount.yBodyRot);
        return Mth.rotLerp(partialTicks, carrier.yBodyRotO, carrier.yBodyRot);
    }

    private static Vec3 applyNeckAnchor(FennecEntity fennec, Player carrier, float partialTicks, PoseStack poseStack, float anchorYaw) {
        float crouch = Mth.lerp(partialTicks, fennec.crouchAmountO, fennec.crouchAmount);
        Vec3 offset = FennecEntity.neckOffset(anchorYaw, carrier.getScale(), crouch);

        poseStack.translate(
                Mth.lerp(partialTicks, carrier.xo, carrier.getX()) + offset.x - Mth.lerp(partialTicks, fennec.xo, fennec.getX()),
                Mth.lerp(partialTicks, carrier.yo, carrier.getY()) + offset.y - Mth.lerp(partialTicks, fennec.yo, fennec.getY()),
                Mth.lerp(partialTicks, carrier.zo, carrier.getZ()) + offset.z - Mth.lerp(partialTicks, fennec.zo, fennec.getZ()));
        return offset;
    }

    private static void applyNeckFacing(FennecEntity fennec, float partialTicks, PoseStack poseStack, float anchorYaw) {
        float crouch = Mth.lerp(partialTicks, fennec.crouchAmountO, fennec.crouchAmount);
        float charge = 0f;
        if (fennec.isPounceCharging()) {
            charge = Mth.clamp((fennec.pounceChargeTicksClient + partialTicks) / CHARGE_GRAB_TICKS, 0f, 1f);
            charge = charge * charge * (3f - 2f * charge);
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(-anchorYaw));
        if (charge > 0f) poseStack.translate(0f, CHARGE_LIFT * charge, 0f);
        float tilt = FennecEntity.CROUCH_TILT_DEGREES * crouch - CHARGE_TILT * charge;
        if (Math.abs(tilt) > 0.01f) poseStack.mulPose(Axis.XP.rotationDegrees(tilt));
        poseStack.mulPose(Axis.YP.rotationDegrees(anchorYaw));

        float modelYaw = renderedBodyYaw(fennec, partialTicks);
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.wrapDegrees(anchorYaw + FennecEntity.NECK_YAW_OFFSET - modelYaw)));
    }

    private static float renderedBodyYaw(FennecEntity fennec, float partialTicks) {
        float headYaw = Mth.rotLerp(partialTicks, fennec.yHeadRotO, fennec.yHeadRot);
        if (!(fennec.getVehicle() instanceof LivingEntity vehicle) || !vehicle.shouldRiderSit()) return Mth.rotLerp(partialTicks, fennec.yBodyRotO, fennec.yBodyRot);
        float vehicleYaw = Mth.rotLerp(partialTicks, vehicle.yBodyRotO, vehicle.yBodyRot);
        float offset = Mth.clamp(Mth.wrapDegrees(headYaw - vehicleYaw), -VANILLA_RIDER_YAW_LIMIT, VANILLA_RIDER_YAW_LIMIT);
        float bodyYaw = headYaw - offset;
        if (offset * offset > VANILLA_RIDER_YAW_PULL_SQR) bodyYaw += offset * VANILLA_RIDER_YAW_PULL;
        return bodyYaw;
    }

    private static void applyCarrierRidingTransform(Player carrier, OWEntity mount, float partialTicks, PoseStack poseStack, Vec3 offset) {
        Vec3 seatFix = OWRiderSmoothing.bodyCorrection(carrier, mount, partialTicks);
        Quaternionf bodyTilt = ClientEvents.riderBodyRotation(carrier, mount, partialTicks);
        poseStack.translate(-offset.x, -offset.y, -offset.z);
        if (seatFix != null) poseStack.translate(seatFix.x, seatFix.y, seatFix.z);
        if (bodyTilt != null) poseStack.mulPose(bodyTilt);
        if (mount instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo) {
            net.tiew.operationWild.client.HippopotamusRiderBalance.applyBodySway(poseStack, carrier, hippo, partialTicks);
        }
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    @Override
    protected void renderEntityInfo(FennecEntity fennec, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (fennec.isCarried() || fennec.isClimbing() || fennec.isPouncing()) return;
        super.renderEntityInfo(fennec, poseStack, bufferSource, packedLight, player);
    }

    @Override
    public double distanceToShowRealInfos() {
        return 3;
    }

    @Override
    public double infosUpOffset() {
        return 0;
    }
}
