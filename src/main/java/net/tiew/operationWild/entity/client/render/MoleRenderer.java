package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.OWRiderSmoothing;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;
import net.tiew.operationWild.entity.client.layer.MoleLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.MoleModel;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;
import net.tiew.operationWild.event.ClientEvents;
import org.joml.Quaternionf;

public class MoleRenderer extends OWEntityRenderer<MoleEntity, MoleModel<MoleEntity>> {

    private static final float SHADOW_RADIUS = 0.3f;
    private static final double CAMERA_CLEARANCE_SQR = 0.8 * 0.8;
    private static final double CAMERA_CLEARANCE_HEIGHT = 0.9;
    private static final double RETURN_CAMERA_CLEARANCE_SQR = 0.85 * 0.85;
    private static final float HELD_LIFT = 0.36f;
    private static final float HELD_BACK = 0.14f;
    private static final float HELD_OUT = 0.05f;
    private static final float HELD_PITCH = -38f;
    private static final float GRAB_TICKS = 3f;
    private static final float BODY_CENTER = 0.22f;

    public MoleRenderer(EntityRendererProvider.Context context) {
        super(context, new MoleModel<>(context.bakeLayer(MoleModel.LAYER_LOCATION)), SHADOW_RADIUS);
        this.addLayer(new MoleLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "mole"));
    }

    @Override
    public ResourceLocation getTextureLocation(MoleEntity mole) {
        return SkinRegistry.MoleSkins.get(mole.getVariant()).getTexture();
    }

    @Override
    public void render(MoleEntity mole, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Player carrier = mole.getCarrier();

        if (!MoleModel.RENDER_AS_GROUNDED && hugsLocalCamera(mole, carrier)) return;
        if (!MoleModel.RENDER_AS_GROUNDED && mole.isMoundHidden()) return;

        if (carrier == null || MoleModel.RENDER_AS_GROUNDED) {
            float blend = MoleModel.RENDER_AS_GROUNDED ? 0f : mole.climbScaleBlend(partialTicks);
            boolean underground = mole.isBurrowed() || mole.getTossPhase() == MoleEntity.TOSS_BURROW;
            this.shadowRadius = SHADOW_RADIUS * (1f - blend) * (underground ? 0f : 1f);
            float shrink = Mth.lerp(blend, 1f, MoleEntity.CARRIED_SCALE);
            poseStack.pushPose();
            if (!MoleModel.RENDER_AS_GROUNDED) poseStack.translate(0f, mole.moundSurfaceOffset(partialTicks), 0f);
            poseStack.scale(shrink, shrink, shrink);
            super.render(mole, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            poseStack.popPose();
            return;
        }

        this.shadowRadius = 0f;
        OWEntity mount = carrier.getVehicle() instanceof OWEntity ridden ? ridden : null;
        poseStack.pushPose();
        float anchorYaw = shoulderAnchorYaw(carrier, partialTicks);
        Vec3 offset = applyShoulderAnchor(mole, carrier, partialTicks, poseStack, anchorYaw);
        applyHeldForToss(mole, partialTicks, poseStack, anchorYaw);

        if (mount != null) applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, offset);
        applyShoulderFacing(mole, partialTicks, poseStack, anchorYaw);

        poseStack.scale(MoleEntity.CARRIED_SCALE, MoleEntity.CARRIED_SCALE, MoleEntity.CARRIED_SCALE);
        super.render(mole, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @Override
    protected void setupRotations(MoleEntity mole, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        if (!MoleModel.RENDER_AS_GROUNDED && mole.getCarrier() == null) {
            if (mole.isTossing()) {
                float pitch = Mth.lerp(partialTicks, mole.xRotO, mole.getXRot()) + mole.tossSpin(partialTicks);
                poseStack.translate(0f, BODY_CENTER, 0f);
                poseStack.mulPose(Axis.YP.rotationDegrees(-yBodyRot));
                poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
                poseStack.mulPose(Axis.YP.rotationDegrees(yBodyRot));
                poseStack.translate(0f, -BODY_CENTER, 0f);
            }
            float climbPitch = mole.climbPitchDegrees(partialTicks);
            if (climbPitch != 0f) {
                poseStack.mulPose(Axis.YP.rotationDegrees(-yBodyRot));
                poseStack.mulPose(Axis.XP.rotationDegrees(climbPitch));
                poseStack.mulPose(Axis.YP.rotationDegrees(yBodyRot));
            }
        }
        super.setupRotations(mole, poseStack, bob, yBodyRot, partialTicks, scale);
    }

    private static boolean hugsLocalCamera(MoleEntity mole, Player carrier) {
        Minecraft minecraft = Minecraft.getInstance();
        Player viewer = minecraft.player;
        if (viewer == null || !minecraft.options.getCameraType().isFirstPerson()) return false;
        if (carrier != null) return carrier == viewer;
        if (mole.isTossing()) {
            return mole.getTossCarrierId() == viewer.getId()
                    && mole.position().distanceToSqr(viewer.getEyePosition()) < RETURN_CAMERA_CLEARANCE_SQR;
        }
        if (!mole.isClimbing()) return false;
        double dx = mole.getX() - viewer.getX();
        double dz = mole.getZ() - viewer.getZ();
        return dx * dx + dz * dz < CAMERA_CLEARANCE_SQR && mole.getY() > viewer.getY() + CAMERA_CLEARANCE_HEIGHT;
    }

    private static float shoulderAnchorYaw(Player carrier, float partialTicks) {
        if (carrier.getVehicle() instanceof OWEntity mount) return Mth.rotLerp(partialTicks, mount.yBodyRotO, mount.yBodyRot);
        return Mth.rotLerp(partialTicks, carrier.yBodyRotO, carrier.yBodyRot);
    }

    private static Vec3 applyShoulderAnchor(MoleEntity mole, Player carrier, float partialTicks, PoseStack poseStack, float anchorYaw) {
        float crouch = Mth.lerp(partialTicks, mole.crouchAmountO, mole.crouchAmount);
        Vec3 offset = MoleEntity.shoulderOffset(anchorYaw, carrier.getScale(), crouch);

        poseStack.translate(
                Mth.lerp(partialTicks, carrier.xo, carrier.getX()) + offset.x - Mth.lerp(partialTicks, mole.xo, mole.getX()),
                Mth.lerp(partialTicks, carrier.yo, carrier.getY()) + offset.y - Mth.lerp(partialTicks, mole.yo, mole.getY()),
                Mth.lerp(partialTicks, carrier.zo, carrier.getZ()) + offset.z - Mth.lerp(partialTicks, mole.zo, mole.getZ()));
        return offset;
    }

    private static void applyHeldForToss(MoleEntity mole, float partialTicks, PoseStack poseStack, float anchorYaw) {
        if (!mole.isTossCharging()) return;
        float grab = Mth.clamp((mole.tossChargeTicksClient + partialTicks) / GRAB_TICKS, 0f, 1f);
        grab = grab * grab * (3f - 2f * grab);
        float yaw = anchorYaw * Mth.DEG_TO_RAD;
        double backX = Mth.sin(yaw) * HELD_BACK;
        double backZ = -Mth.cos(yaw) * HELD_BACK;
        double outX = -Mth.cos(yaw) * HELD_OUT;
        double outZ = -Mth.sin(yaw) * HELD_OUT;
        poseStack.translate((backX + outX) * grab, HELD_LIFT * grab, (backZ + outZ) * grab);
        poseStack.mulPose(Axis.YP.rotationDegrees(-anchorYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(HELD_PITCH * grab));
        poseStack.mulPose(Axis.YP.rotationDegrees(anchorYaw));
    }

    private static void applyShoulderFacing(MoleEntity mole, float partialTicks, PoseStack poseStack, float anchorYaw) {
        float modelYaw = Mth.rotLerp(partialTicks, mole.yBodyRotO, mole.yBodyRot);
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.wrapDegrees(anchorYaw - modelYaw)));

        float crouch = Mth.lerp(partialTicks, mole.crouchAmountO, mole.crouchAmount);
        if (crouch > 0.01f) poseStack.mulPose(Axis.XP.rotationDegrees(MoleEntity.CROUCH_PITCH_DEGREES * crouch));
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
    protected void renderEntityInfo(MoleEntity mole, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (mole.isCarried() || mole.isClimbing() || mole.isBurrowed() || mole.isTossing()) return;
        super.renderEntityInfo(mole, poseStack, bufferSource, packedLight, player);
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
