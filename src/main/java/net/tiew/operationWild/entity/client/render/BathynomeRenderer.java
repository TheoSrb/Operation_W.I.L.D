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
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.BathynomeModel;
import net.tiew.operationWild.entity.variants.BathynomeVariant;

import java.util.EnumMap;
import java.util.Map;

public class BathynomeRenderer extends OWEntityRenderer<BathynomeEntity, BathynomeModel<BathynomeEntity>> {

    private static final Map<BathynomeVariant, ResourceLocation> TEXTURES = new EnumMap<>(BathynomeVariant.class);

    static {
        TEXTURES.put(BathynomeVariant.DEFAULT, tex("bathynome_default.png"));
        TEXTURES.put(BathynomeVariant.BLACK, tex("bathynome_black.png"));
        TEXTURES.put(BathynomeVariant.RUSSET, tex("bathynome_russet.png"));
        TEXTURES.put(BathynomeVariant.GREY, tex("bathynome_grey.png"));
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/bathynome/" + name);
    }

    private static final float SHADOW_RADIUS = 0.35f;
    private static final float BURROW_SINK = 0.62f;
    private static final float BURROW_SHAKE = 0.03f;
    private static final float BURROW_HIDE_DEPTH = 0.985f;

    public BathynomeRenderer(EntityRendererProvider.Context context) {
        super(context, new BathynomeModel<>(context.bakeLayer(BathynomeModel.LAYER_LOCATION)), SHADOW_RADIUS);
        this.addLayer(new OWInjuryLayer<>(this, "bathynome"));
    }

    @Override
    public ResourceLocation getTextureLocation(BathynomeEntity bathynome) {
        return TEXTURES.get(bathynome.getVariant());
    }

    @Override
    public void render(BathynomeEntity bathynome, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (BathynomeModel.RENDER_AS_GROUNDED) {
            super.render(bathynome, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            return;
        }

        Player carrier = bathynome.getCarrier();
        if (carrier == null) {
            renderFree(bathynome, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            return;
        }

        this.shadowRadius = 0f;
        if (isCarrierView(carrier)) return;

        poseStack.pushPose();
        ChameleonEntity.PerchPose pose = bathynome.currentCarryPose(carrier, partialTicks);
        Vec3 entity = bathynome.getPosition(partialTicks);
        poseStack.translate(pose.position().x - entity.x, pose.position().y - entity.y, pose.position().z - entity.z);
        if (carrier.getVehicle() instanceof OWEntity mount) {
            applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, pose.position().subtract(carrier.getPosition(partialTicks)));
        }
        poseStack.mulPose(pose.rotation());
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, bathynome.yBodyRotO, bathynome.yBodyRot)));
        poseStack.scale(BathynomeEntity.CARRIED_SCALE, BathynomeEntity.CARRIED_SCALE, BathynomeEntity.CARRIED_SCALE);
        super.render(bathynome, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    private void renderFree(BathynomeEntity bathynome, float entityYaw, float partialTicks,
                            PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float depth = bathynome.burrowDepth(partialTicks);
        if (bathynome.isBurrowed() && depth > BURROW_HIDE_DEPTH) return;

        float climb = bathynome.climbScaleBlend(partialTicks);
        this.shadowRadius = SHADOW_RADIUS * (1f - climb) * (1f - depth);
        float shrink = Mth.lerp(climb, 1f, BathynomeEntity.CARRIED_SCALE);
        poseStack.pushPose();
        if (depth > 0.001f) {
            float shake = Mth.sin((bathynome.tickCount + partialTicks) * 2.6f) * BURROW_SHAKE * Mth.sin(depth * Mth.PI);
            poseStack.translate(shake, -BURROW_SINK * depth * bathynome.modelRenderScale(), shake * 0.6f);
        }
        poseStack.scale(shrink, shrink, shrink);
        super.render(bathynome, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @Override
    protected void setupRotations(BathynomeEntity bathynome, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        if (!BathynomeModel.RENDER_AS_GROUNDED && bathynome.getCarrier() == null) {
            float climbPitch = bathynome.climbPitchDegrees(partialTicks);
            if (climbPitch != 0f) {
                poseStack.mulPose(Axis.YP.rotationDegrees(-yBodyRot));
                poseStack.mulPose(Axis.XP.rotationDegrees(climbPitch));
                poseStack.mulPose(Axis.YP.rotationDegrees(yBodyRot));
            }
        }
        super.setupRotations(bathynome, poseStack, bob, yBodyRot, partialTicks, scale);
    }

    private static boolean isCarrierView(Player carrier) {
        Minecraft minecraft = Minecraft.getInstance();
        return carrier == minecraft.player && minecraft.options.getCameraType().isFirstPerson();
    }

    private static void applyCarrierRidingTransform(Player carrier, OWEntity mount, float partialTicks, PoseStack poseStack, Vec3 offset) {
        Vec3 seatFix = net.tiew.operationWild.client.OWRiderSmoothing.bodyCorrection(carrier, mount, partialTicks);
        org.joml.Quaternionf tilt = net.tiew.operationWild.event.ClientEvents.riderBodyRotation(carrier, mount, partialTicks);

        poseStack.translate(-offset.x, -offset.y, -offset.z);
        if (seatFix != null) poseStack.translate(seatFix.x, seatFix.y, seatFix.z);
        if (tilt != null) poseStack.mulPose(tilt);
        if (mount instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo) {
            net.tiew.operationWild.client.HippopotamusRiderBalance.applyBodySway(poseStack, carrier, hippo, partialTicks);
        }
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    @Override
    protected void renderEntityInfo(BathynomeEntity bathynome, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (bathynome.isCarried() || bathynome.isClimbing() || bathynome.isBurrowBusy()) return;
        super.renderEntityInfo(bathynome, poseStack, bufferSource, packedLight, player);
    }

    @Override
    public double distanceToShowRealInfos() {
        return 4;
    }

    @Override
    public double infosUpOffset() {
        return 0.2;
    }
}
