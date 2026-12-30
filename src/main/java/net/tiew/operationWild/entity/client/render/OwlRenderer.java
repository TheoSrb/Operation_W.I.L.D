package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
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
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.flying.OwlEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.OwlLayer;
import net.tiew.operationWild.entity.client.model.OwlModel;
import net.tiew.operationWild.entity.variants.OwlVariant;
import net.tiew.operationWild.event.ClientEvents;
import org.joml.Quaternionf;

import java.util.EnumMap;
import java.util.Map;

public class OwlRenderer extends OWEntityRenderer<OwlEntity, OwlModel<OwlEntity>> {

    private static final double FIRST_PERSON_FORWARD = 0.34;
    private static final double FIRST_PERSON_LEFT = 0.5;
    private static final double FIRST_PERSON_DROP = 0.5;
    private static final float FIRST_PERSON_SCALE = 0.45f;

    private static final Map<OwlVariant, ResourceLocation> TEXTURES = new EnumMap<>(OwlVariant.class);

    static {
        TEXTURES.put(OwlVariant.DEFAULT, tex("owl_default.png"));
        TEXTURES.put(OwlVariant.WHITE, tex("owl_white.png"));
        TEXTURES.put(OwlVariant.GREY, tex("owl_grey.png"));
        TEXTURES.put(OwlVariant.BROWN, tex("owl_brown.png"));
        TEXTURES.put(OwlVariant.SAND, tex("owl_sand.png"));
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/owl/" + name);
    }

    public OwlRenderer(EntityRendererProvider.Context context) {
        super(context, new OwlModel<>(context.bakeLayer(OwlModel.LAYER_LOCATION)), 0.35f);
        this.addLayer(new OwlLayer(this));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(OwlEntity owl) {
        return TEXTURES.get(owl.getVariant());
    }

    @Override
    public boolean shouldRender(OwlEntity owl, Frustum frustum, double camX, double camY, double camZ) {
        return owl.isCarried() || super.shouldRender(owl, frustum, camX, camY, camZ);
    }

    @Override
    public void render(OwlEntity owl, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Player carrier = owl.getCarrier();
        boolean perched = carrier != null && !OwlModel.RENDER_AS_GROUNDED;
        boolean tilted = !perched && !OwlModel.RENDER_AS_GROUNDED;
        this.model.externalRiderPitch = tilted ? owl.getRidePitch(partialTicks) : 0f;
        this.model.externalBankRoll = tilted ? owl.getBankRoll(partialTicks) : 0f;

        poseStack.pushPose();
        if (perched) {
            if (isCarrierView(carrier)) applyFirstPersonPerch(owl, carrier, partialTicks, poseStack);
            else applyPerch(owl, carrier, partialTicks, poseStack);
        }
        super.render(owl, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    private static boolean isCarrierView(Player carrier) {
        Minecraft minecraft = Minecraft.getInstance();
        return carrier == minecraft.player && minecraft.options.getCameraType().isFirstPerson()
                && minecraft.gameRenderer.getMainCamera().getEntity() == carrier;
    }

    private void applyPerch(OwlEntity owl, Player carrier, float partialTicks, PoseStack poseStack) {
        ChameleonEntity.PerchPose pose = owl.currentShoulderPose(carrier, partialTicks);
        Vec3 entity = owl.getPosition(partialTicks);
        poseStack.translate(pose.position().x - entity.x, pose.position().y - entity.y, pose.position().z - entity.z);
        if (carrier.getVehicle() instanceof OWEntity mount) {
            applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, pose.position().subtract(carrier.getPosition(partialTicks)));
        }
        poseStack.mulPose(pose.rotation());
        float scale = Mth.lerp(owl.perchBlend(partialTicks), 1f, OwlEntity.PERCH_SCALE);
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(rendererBodyYaw(owl, carrier, partialTicks)));
    }

    private void applyFirstPersonPerch(OwlEntity owl, Player carrier, float partialTicks, PoseStack poseStack) {
        cancelViewBob(owl, carrier, partialTicks, poseStack);
        float yaw = carrier.getViewYRot(partialTicks);
        Vec3 forward = Vec3.directionFromRotation(0f, yaw);
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 anchor = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                .add(forward.scale(FIRST_PERSON_FORWARD)).add(right.scale(-FIRST_PERSON_LEFT)).add(0, -FIRST_PERSON_DROP, 0);
        Vec3 entity = owl.getPosition(partialTicks);
        poseStack.translate(anchor.x - entity.x, anchor.y - entity.y, anchor.z - entity.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.scale(FIRST_PERSON_SCALE, FIRST_PERSON_SCALE, FIRST_PERSON_SCALE);
        poseStack.mulPose(Axis.YP.rotationDegrees(rendererBodyYaw(owl, carrier, partialTicks)));
    }

    private static void cancelViewBob(OwlEntity owl, Player carrier, float partialTicks, PoseStack poseStack) {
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
        Vec3 offset = owl.getPosition(partialTicks).subtract(cam);

        poseStack.translate(-offset.x, -offset.y, -offset.z);
        poseStack.mulPose(viewInverse);
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitchDeg));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-rollDeg));
        poseStack.translate(-bobX, -bobY, 0.0);
        poseStack.mulPose(view);
        poseStack.translate(offset.x, offset.y, offset.z);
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

    private static float rendererBodyYaw(OwlEntity owl, Player carrier, float partialTicks) {
        float head = Mth.rotLerp(partialTicks, owl.yHeadRotO, owl.yHeadRot);
        float vehicle = Mth.rotLerp(partialTicks, carrier.yBodyRotO, carrier.yBodyRot);
        float offset = Mth.clamp(Mth.wrapDegrees(head - vehicle), -85f, 85f);
        float yaw = head - offset;
        if (offset * offset > 2500f) yaw += offset * 0.2f;
        return yaw;
    }

    @Override
    protected void setupRotations(OwlEntity owl, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        float yaw = OwlModel.RENDER_AS_GROUNDED && owl.isPassenger() ? owl.yBodyRot : yBodyRot;
        super.setupRotations(owl, poseStack, bob, yaw, partialTicks, scale);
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
    protected void renderEntityInfo(OwlEntity owl, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (owl.isCarried() || owl.isPerchFlying()) return;
        super.renderEntityInfo(owl, poseStack, bufferSource, packedLight, player);
    }
}
