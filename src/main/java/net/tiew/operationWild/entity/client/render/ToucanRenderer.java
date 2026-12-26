package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.HippopotamusRiderBalance;
import net.tiew.operationWild.client.OWRiderSmoothing;
import net.tiew.operationWild.client.pose.OWPlayerPoses;
import net.tiew.operationWild.client.pose.OWToucanFlightPoses;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.flying.ToucanEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.ToucanLayer;
import net.tiew.operationWild.entity.client.model.ToucanModel;
import net.tiew.operationWild.entity.variants.ToucanVariant;
import net.tiew.operationWild.event.ClientEvents;
import org.joml.Quaternionf;

import java.util.EnumMap;
import java.util.Map;

public class ToucanRenderer extends OWEntityRenderer<ToucanEntity, ToucanModel<ToucanEntity>> {

    private static final float PITCH_COUNTER_SHARE = 0.45f;
    private static final double NECK_HEIGHT = 1.406;
    private static final float PITCH_COUNTER_LIMIT = 50f;

    private static final Map<ToucanVariant, ResourceLocation> TEXTURES = new EnumMap<>(ToucanVariant.class);

    static {
        for (ToucanVariant variant : ToucanVariant.values()) {
            TEXTURES.put(variant, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                    "textures/entity/toucan/toucan_" + variant.name().toLowerCase(java.util.Locale.ROOT) + ".png"));
        }
    }

    public ToucanRenderer(EntityRendererProvider.Context context) {
        super(context, new ToucanModel<>(context.bakeLayer(ToucanModel.LAYER_LOCATION)), 0.3f);
        this.addLayer(new ToucanLayer(this));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ToucanEntity toucan) {
        return TEXTURES.get(toucan.getVariant());
    }

    @Override
    public boolean shouldRender(ToucanEntity toucan, Frustum frustum, double camX, double camY, double camZ) {
        return toucan.isCarried() || super.shouldRender(toucan, frustum, camX, camY, camZ);
    }

    @Override
    public void render(ToucanEntity toucan, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Player carrier = ToucanModel.RENDER_AS_GROUNDED ? null : toucan.getCarrier();
        if (carrier != null && isCarrierView(carrier)) return;

        poseStack.pushPose();
        if (carrier != null) applyPerch(toucan, carrier, partialTicks, poseStack);
        super.render(toucan, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    public static boolean isCarrierView(Player carrier) {
        Minecraft minecraft = Minecraft.getInstance();
        return carrier == minecraft.player && minecraft.options.getCameraType().isFirstPerson()
                && minecraft.gameRenderer.getMainCamera().getEntity() == carrier;
    }

    private void applyPerch(ToucanEntity toucan, Player carrier, float partialTicks, PoseStack poseStack) {
        Vec3 entity = toucan.getPosition(partialTicks);
        Vec3 carrierPosition = carrier.getPosition(partialTicks);

        Vec3 axis = carrierPosition.subtract(entity);
        poseStack.translate(axis.x, axis.y, axis.z);
        OWPlayerPoses.applyBodyTo(carrier, poseStack, partialTicks);
        net.tiew.operationWild.client.OWTranceClient.applyDance(carrier, poseStack, partialTicks);
        float headPitch = OWToucanFlightPoses.headPitchOffset(carrier, partialTicks);
        if (headPitch != 0f) {
            float bodyYaw = ChameleonEntity.renderedBodyYaw(carrier, partialTicks);
            double neck = NECK_HEIGHT * carrier.getScale();
            poseStack.translate(0, neck, 0);
            poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
            poseStack.mulPose(Axis.XP.rotation(headPitch));
            poseStack.mulPose(Axis.YP.rotationDegrees(bodyYaw));
            poseStack.translate(0, -neck, 0);
        }
        poseStack.translate(-axis.x, -axis.y, -axis.z);

        ChameleonEntity.PerchPose pose = toucan.currentHeadPose(carrier, partialTicks);
        poseStack.translate(pose.position().x - entity.x, pose.position().y - entity.y, pose.position().z - entity.z);
        if (carrier.getVehicle() instanceof OWEntity mount) {
            applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, pose.position().subtract(carrierPosition));
        }
        poseStack.mulPose(pose.rotation());

        float lookPitch = Mth.lerp(partialTicks, carrier.xRotO, carrier.getXRot());
        float counter = Mth.clamp(lookPitch, -PITCH_COUNTER_LIMIT, PITCH_COUNTER_LIMIT) * PITCH_COUNTER_SHARE;
        if (!carrier.isVisuallySwimming() && !carrier.isFallFlying()) poseStack.mulPose(Axis.XP.rotationDegrees(-counter));

        float scale = Mth.lerp(toucan.perchBlend(partialTicks), 1f, ToucanEntity.HEAD_SCALE);
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(rendererBodyYaw(toucan, carrier, partialTicks)));
    }

    private static void applyCarrierRidingTransform(Player carrier, OWEntity mount, float partialTicks, PoseStack poseStack, Vec3 offset) {
        Vec3 seatFix = OWRiderSmoothing.bodyCorrection(carrier, mount, partialTicks);
        Quaternionf tilt = ClientEvents.riderBodyRotation(carrier, mount, partialTicks);

        poseStack.translate(-offset.x, -offset.y, -offset.z);
        if (seatFix != null) poseStack.translate(seatFix.x, seatFix.y, seatFix.z);
        if (tilt != null) poseStack.mulPose(tilt);
        if (mount instanceof HippopotamusEntity hippo) {
            HippopotamusRiderBalance.applyBodySway(poseStack, carrier, hippo, partialTicks);
        }
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    private static float rendererBodyYaw(ToucanEntity toucan, Player carrier, float partialTicks) {
        float head = Mth.rotLerp(partialTicks, toucan.yHeadRotO, toucan.yHeadRot);
        float vehicle = Mth.rotLerp(partialTicks, carrier.yBodyRotO, carrier.yBodyRot);
        float offset = Mth.clamp(Mth.wrapDegrees(head - vehicle), -85f, 85f);
        float yaw = head - offset;
        if (offset * offset > 2500f) yaw += offset * 0.2f;
        return yaw;
    }

    @Override
    public double distanceToShowRealInfos() {
        return 3;
    }

    @Override
    public double infosUpOffset() {
        return 0;
    }

    @Override
    protected void renderEntityInfo(ToucanEntity toucan, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (toucan.isCarried() || toucan.isPerchFlying()) return;
        super.renderEntityInfo(toucan, poseStack, bufferSource, packedLight, player);
    }
}
