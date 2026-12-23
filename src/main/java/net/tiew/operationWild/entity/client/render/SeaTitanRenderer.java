package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.SeaTitanModel;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineRenderer;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class SeaTitanRenderer extends SubmarineRenderer<SeaTitanEntity, SeaTitanModel<SeaTitanEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seatitan/seatitan.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seatitan/seatitan_light.png");
    private static final Vec3 MODEL_PIVOT = new Vec3(0.0, -0.7, 0.0);

    public SeaTitanRenderer(EntityRendererProvider.Context context) {
        super(context, new SeaTitanModel<>(context.bakeLayer(SeaTitanModel.LAYER_LOCATION)), 1.5f);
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
