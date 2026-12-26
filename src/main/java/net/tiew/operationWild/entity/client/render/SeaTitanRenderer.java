package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.layer.SeaTitanLayer;
import net.tiew.operationWild.entity.client.model.SeaTitanModel;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineRenderer;
import net.tiew.operationWild.entity.misc.SeaTitanArm;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SeaTitanRenderer extends SubmarineRenderer<SeaTitanEntity, SeaTitanModel<SeaTitanEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seatitan/seatitan.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seatitan/seatitan_light.png");
    private static final ResourceLocation CHAIN = ResourceLocation.withDefaultNamespace("textures/block/chain.png");
    private static final float CHAIN_STRIP = 3.0f / 16.0f;
    private static final float CHAIN_HALF_WIDTH = 1.5f / 16.0f;
    private static final float ANCHOR_LENGTH = 11.0f / 16.0f;
    private static final float CATCH_DEPTH = 0.35f;
    private static final ResourceLocation SHIELD = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seatitan/seatitan_shield.png");
    private static final float[] SHIELD_X = {2.35f, 1.25f, -1.25f, -2.35f};
    private static final float[] SHIELD_Z = {2.75f, 3.45f, 3.45f, 2.75f};
    private static final float[] SHIELD_U = {0.0f, 0.25f, 0.75f, 1.0f};
    private static final float SHIELD_BOTTOM = 0.15f;
    private static final float SHIELD_TOP = 4.65f;
    private static final float SHIELD_ALPHA = 0.8f;
    private static final Vec3 MODEL_PIVOT = new Vec3(0.0, -0.7, 0.0);

    public SeaTitanRenderer(EntityRendererProvider.Context context) {
        super(context, new SeaTitanModel<>(context.bakeLayer(SeaTitanModel.LAYER_LOCATION)), 1.5f);
        this.addLayer(new SeaTitanLayer(this));
    }

    @Override
    public void render(SeaTitanEntity titan, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        super.render(titan, entityYaw, partialTicks, poseStack, buffers, packedLight);
        renderAnchor(titan, true, partialTicks, poseStack, buffers, packedLight);
        renderAnchor(titan, false, partialTicks, poseStack, buffers, packedLight);
        renderShield(titan, partialTicks, poseStack, buffers);
    }

    private void renderAnchor(SeaTitanEntity titan, boolean right, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        Vec3 tip = titan.motion.anchorTip(right, partialTicks);
        if (tip == null || titan.getArm(right) != SeaTitanArm.ANCHOR) return;

        PoseStack hull = new PoseStack();
        moveToHull(titan, partialTicks, hull);
        this.model.moveToAnchorDock(hull, right);
        Vector3f dock = hull.last().pose().transformPosition(new Vector3f());

        Entity caught = titan.getAnchorCatch(right);
        if (caught != null) tip = caught.getPosition(partialTicks).add(0.0, caught.getBbHeight() * 0.5, 0.0);
        Vector3f line = tip.subtract(titan.getPosition(partialTicks)).toVector3f().sub(dock);
        float reach = line.length() - (caught == null ? 0.0f : caught.getBbWidth() * CATCH_DEPTH);
        if (reach < 0.05f) return;
        float chain = Math.max(0.0f, reach - ANCHOR_LENGTH);

        poseStack.pushPose();
        poseStack.translate(dock.x, dock.y, dock.z);
        poseStack.mulPose(new Quaternionf().rotationTo(new Vector3f(0.0f, 1.0f, 0.0f), line.normalize()));
        renderChain(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(CHAIN)), chain, packedLight);
        poseStack.translate(0.0f, chain, 0.0f);
        this.model.renderAnchorHead(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private static void renderChain(PoseStack.Pose pose, VertexConsumer buffer, float length, int light) {
        for (float from = 0.0f; from < length; from += 1.0f) {
            float to = Math.min(from + 1.0f, length);
            chainStrip(pose, buffer, CHAIN_HALF_WIDTH, 0.0f, from, to, 0.0f, light);
            chainStrip(pose, buffer, 0.0f, CHAIN_HALF_WIDTH, from, to, CHAIN_STRIP, light);
        }
    }

    private static void chainStrip(PoseStack.Pose pose, VertexConsumer buffer, float x, float z, float from, float to, float u, int light) {
        float v = to - from;
        chainVertex(pose, buffer, -x, from, -z, u, 0.0f, light);
        chainVertex(pose, buffer, x, from, z, u + CHAIN_STRIP, 0.0f, light);
        chainVertex(pose, buffer, x, to, z, u + CHAIN_STRIP, v, light);
        chainVertex(pose, buffer, -x, to, -z, u, v, light);
    }

    private static void chainVertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v, int light) {
        buffer.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0f, 1.0f, 0.0f);
    }

    private static void renderShield(SeaTitanEntity titan, float partialTicks, PoseStack poseStack, MultiBufferSource buffers) {
        float raised = titan.motion.shield(partialTicks);
        if (raised <= 0.01f) return;
        float flash = titan.motion.shieldFlash(partialTicks);
        float shimmer = 0.92f + 0.08f * Mth.sin((titan.tickCount + partialTicks) * 0.25f);
        int color = FastColor.ARGB32.colorFromFloat(Math.min(1.0f, raised * shimmer * SHIELD_ALPHA + flash * 0.2f), 1.0f, 1.0f, 1.0f);
        float middle = (SHIELD_BOTTOM + SHIELD_TOP) * 0.5f;
        float half = (SHIELD_TOP - SHIELD_BOTTOM) * 0.5f * raised;

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-titan.getViewYRot(partialTicks)));
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentEmissive(SHIELD));
        for (int panel = 0; panel < SHIELD_X.length - 1; panel++) {
            for (int layer = 0; layer < (flash > 0.05f ? 2 : 1); layer++) {
                shieldVertex(pose, buffer, panel, middle - half, 1.0f, raised, color);
                shieldVertex(pose, buffer, panel + 1, middle - half, 1.0f, raised, color);
                shieldVertex(pose, buffer, panel + 1, middle + half, 0.0f, raised, color);
                shieldVertex(pose, buffer, panel, middle + half, 0.0f, raised, color);
            }
        }
        poseStack.popPose();
    }

    private static void shieldVertex(PoseStack.Pose pose, VertexConsumer buffer, int column, float y, float v, float raised, int color) {
        buffer.addVertex(pose, SHIELD_X[column] * raised, y, SHIELD_Z[column]).setColor(color).setUv(SHIELD_U[column], v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 1.0f, 0.0f);
    }

    public Matrix4f poseCockpit(SeaTitanEntity titan, float partialTick) {
        float ageInTicks = titan.tickCount + partialTick;
        float pitch = titan.getRenderPitch(partialTick);
        this.model.setupAnim(titan, ageInTicks, 0.0f, ageInTicks, titan.getViewYRot(partialTick), pitch);

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(titan.getRenderRoll(partialTick)));
        poseStack.translate(-MODEL_PIVOT.x, -MODEL_PIVOT.y, -MODEL_PIVOT.z);
        this.model.moveToCockpit(poseStack);
        return poseStack.last().pose();
    }

    public Vector3f restPointInCockpit(SeaTitanEntity titan, double right, double up, double forward) {
        return new Vector3f((float) -right, (float) (titan.getHullPivotHeight() + MODEL_PIVOT.y - up), (float) -forward)
                .sub(this.model.cockpitRestOrigin());
    }

    @Override
    protected Vec3 getModelPivot() {
        return MODEL_PIVOT;
    }

    @Override
    protected ResourceLocation getGlowTexture(SeaTitanEntity submarine) {
        return GLOW;
    }

    @Override
    public ResourceLocation getTextureLocation(SeaTitanEntity submarine) {
        return TEXTURE;
    }
}
