package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.HippopotamusRiderBalance;
import net.tiew.operationWild.client.OWRiderSmoothing;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.VultureLayer;
import net.tiew.operationWild.entity.client.layer.VultureTalonItemLayer;
import net.tiew.operationWild.entity.client.layer.skins.VultureSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.VultureModel;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;
import net.tiew.operationWild.entity.client.skin.VultureSkin;
import net.tiew.operationWild.event.ClientEvents;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

public class VultureRenderer extends OWEntityRenderer<VultureEntity, VultureModel<VultureEntity>> {

    private static final double FIRST_PERSON_FORWARD = 0.34;
    private static final double FIRST_PERSON_LEFT = 0.5;
    private static final double FIRST_PERSON_DROP = 0.5;
    private static final float FIRST_PERSON_SCALE = 0.45f;
    private static final double FIRST_PERSON_LAUNCH_LIFT = 0.42;
    private static final double LAUNCH_LIFT = 0.3;
    private static final float LAUNCH_DIP_SHARE = 0.45f;
    private static final float LAUNCH_DIP = 0.18f;

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, VultureModel<VultureEntity>> modelCache = new HashMap<>();

    public VultureRenderer(EntityRendererProvider.Context context) {
        super(context, new VultureModel<>(context.bakeLayer(VultureModel.LAYER_LOCATION)), 0.35f);
        this.context = context;
        this.addLayer(new VultureLayer(this));
        this.addLayer(new VultureSkinRenderLayer(this, context));
        this.addLayer(new VultureTalonItemLayer(this, context.getItemRenderer()));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(VultureEntity vulture) {
        VultureSkin skin = SkinRegistry.VultureSkins.get(vulture.getVariant());
        if (skin.getMode() == VultureSkin.Mode.OVERLAY) {
            return SkinRegistry.VultureSkins.get(vulture.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public boolean shouldRender(VultureEntity vulture, Frustum frustum, double camX, double camY, double camZ) {
        return vulture.isCarried() || super.shouldRender(vulture, frustum, camX, camY, camZ);
    }

    @Override
    public void render(VultureEntity vulture, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        VultureSkin skin = SkinRegistry.VultureSkins.get(vulture.getVariant());
        this.model = skin.getMode() == VultureSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(VultureModel.LAYER_LOCATION))
                : getOrBakeModel(VultureModel.LAYER_LOCATION);

        Player carrier = vulture.getCarrier();
        boolean perched = carrier != null && !VultureModel.RENDER_AS_GROUNDED;
        this.model.externalRiderPitch = perched || VultureModel.RENDER_AS_GROUNDED ? 0f : vulture.getRidePitch(partialTicks);
        this.model.externalBankRoll = perched || VultureModel.RENDER_AS_GROUNDED ? 0f : vulture.getBankRoll(partialTicks);

        poseStack.pushPose();
        if (perched) {
            if (isCarrierView(carrier)) applyFirstPersonPerch(vulture, carrier, partialTicks, poseStack);
            else applyPerch(vulture, carrier, partialTicks, poseStack);
        }
        super.render(vulture, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    private static boolean isCarrierView(Player carrier) {
        Minecraft minecraft = Minecraft.getInstance();
        return carrier == minecraft.player && minecraft.options.getCameraType().isFirstPerson()
                && minecraft.gameRenderer.getMainCamera().getEntity() == carrier;
    }

    private void applyPerch(VultureEntity vulture, Player carrier, float partialTicks, PoseStack poseStack) {
        ChameleonEntity.PerchPose pose = vulture.currentShoulderPose(carrier, partialTicks);
        Vec3 entity = vulture.getPosition(partialTicks);
        poseStack.translate(pose.position().x - entity.x, pose.position().y - entity.y, pose.position().z - entity.z);
        if (carrier.getVehicle() instanceof OWEntity mount) {
            applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, pose.position().subtract(carrier.getPosition(partialTicks)));
        }
        poseStack.translate(0, launchLift(vulture, partialTicks) * LAUNCH_LIFT, 0);
        poseStack.mulPose(pose.rotation());
        float scale = Mth.lerp(vulture.perchBlend(partialTicks), 1f, VultureEntity.PERCH_SCALE);
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(rendererBodyYaw(vulture, carrier, partialTicks)));
    }

    private static float launchLift(VultureEntity vulture, float partialTicks) {
        float progress = vulture.launchBlend(partialTicks);
        if (progress <= 0f) return 0f;
        float rise = Mth.clamp((progress - LAUNCH_DIP_SHARE) / (1f - LAUNCH_DIP_SHARE), 0f, 1f);
        float dip = Mth.sin(Mth.clamp(progress / LAUNCH_DIP_SHARE, 0f, 1f) * Mth.PI) * LAUNCH_DIP;
        return rise * rise - dip;
    }

    private void applyFirstPersonPerch(VultureEntity vulture, Player carrier, float partialTicks, PoseStack poseStack) {
        cancelViewBob(vulture, carrier, partialTicks, poseStack);
        float yaw = carrier.getViewYRot(partialTicks);
        Vec3 forward = Vec3.directionFromRotation(0f, yaw);
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 anchor = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                .add(forward.scale(FIRST_PERSON_FORWARD)).add(right.scale(-FIRST_PERSON_LEFT)).add(0, -FIRST_PERSON_DROP, 0);
        Vec3 entity = vulture.getPosition(partialTicks);
        poseStack.translate(anchor.x - entity.x, anchor.y - entity.y + launchLift(vulture, partialTicks) * FIRST_PERSON_LAUNCH_LIFT, anchor.z - entity.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.scale(FIRST_PERSON_SCALE, FIRST_PERSON_SCALE, FIRST_PERSON_SCALE);
        poseStack.mulPose(Axis.YP.rotationDegrees(rendererBodyYaw(vulture, carrier, partialTicks)));
    }

    private static void cancelViewBob(VultureEntity vulture, Player carrier, float partialTicks, PoseStack poseStack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.options.bobView().get()) return;

        float walked = carrier.walkDist - carrier.walkDistO;
        float phase = -(carrier.walkDist + walked * partialTicks);
        float amount = Mth.lerp(partialTicks, carrier.oBob, carrier.bob);
        if (amount == 0f) return;

        float bobX = Mth.sin(phase * Mth.PI) * amount * 0.5f;
        float bobY = -Math.abs(Mth.cos(phase * Mth.PI) * amount);
        float rollDeg = Mth.sin(phase * Mth.PI) * amount * 3.0f;
        float pitchDeg = Math.abs(Mth.cos(phase * Mth.PI - 0.2f) * amount) * 5.0f;

        Camera camera = minecraft.gameRenderer.getMainCamera();
        Quaternionf view = Axis.XP.rotationDegrees(camera.getXRot());
        view.mul(Axis.YP.rotationDegrees(camera.getYRot() + 180.0f));
        Quaternionf viewInverse = new Quaternionf(view).conjugate();

        Vec3 cam = camera.getPosition();
        Vec3 offset = vulture.getPosition(partialTicks).subtract(cam);

        poseStack.translate(-offset.x, -offset.y, -offset.z);
        poseStack.mulPose(viewInverse);
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitchDeg));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-rollDeg));
        poseStack.translate(-bobX, -bobY, 0.0);
        poseStack.mulPose(view);
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    private static void applyCarrierRidingTransform(Player carrier, OWEntity mount, float partialTicks, PoseStack poseStack, Vec3 offset) {
        Vec3 seatFix = OWRiderSmoothing.seatCorrection(carrier, mount, partialTicks);
        Quaternionf tilt = ClientEvents.riderBodyRotation(carrier, mount, partialTicks);

        poseStack.translate(-offset.x, -offset.y, -offset.z);
        if (seatFix != null) poseStack.translate(seatFix.x, seatFix.y, seatFix.z);
        if (tilt != null) poseStack.mulPose(tilt);
        if (mount instanceof HippopotamusEntity hippo) {
            HippopotamusRiderBalance.applyBodySway(poseStack, carrier, hippo, partialTicks);
        }
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    private static float rendererBodyYaw(VultureEntity vulture, Player carrier, float partialTicks) {
        float head = Mth.rotLerp(partialTicks, vulture.yHeadRotO, vulture.yHeadRot);
        float vehicle = Mth.rotLerp(partialTicks, carrier.yBodyRotO, carrier.yBodyRot);
        float offset = Mth.clamp(Mth.wrapDegrees(head - vehicle), -85f, 85f);
        float yaw = head - offset;
        if (offset * offset > 2500f) yaw += offset * 0.2f;
        return yaw;
    }

    private VultureModel<VultureEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new VultureModel<>(context.bakeLayer(l)));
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
    protected void renderEntityInfo(VultureEntity vulture, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (vulture.isCarried() || vulture.isPerchFlying() || vulture.isLocallyPiloted()) return;
        super.renderEntityInfo(vulture, poseStack, bufferSource, packedLight, player);
    }
}
