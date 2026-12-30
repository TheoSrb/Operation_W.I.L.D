package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.SeaCrawlerModel;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineRenderer;
import net.tiew.operationWild.entity.client.render.submarine.WreckRepairPanel;
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;

import java.util.stream.IntStream;

public class SeaCrawlerRenderer extends SubmarineRenderer<SeaCrawlerEntity, SeaCrawlerModel<SeaCrawlerEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seacrawler/seacrawler.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seacrawler/seacrawler_light.png");
    private static final ResourceLocation[] WRECK_STAGES = IntStream.range(0, 6)
            .mapToObj(stage -> ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seacrawler/seacrawler_wreck_" + stage + ".png"))
            .toArray(ResourceLocation[]::new);
    private static final float WRECK_ROLL = 13.0F;
    private static final float WRECK_PITCH = -7.0F;
    private static final float WRECK_SINK = -0.6F;
    private static final Vec3 MODEL_PIVOT = new Vec3(0.0, -0.394, 0.906);

    private final WreckRepairPanel panel;

    public SeaCrawlerRenderer(EntityRendererProvider.Context context) {
        super(context, new SeaCrawlerModel<>(context.bakeLayer(SeaCrawlerModel.LAYER_LOCATION)), 2.0f);
        this.panel = new WreckRepairPanel(context.getItemRenderer(), context.getFont());
    }

    @Override
    public void render(SeaCrawlerEntity submarine, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        this.model.setRepair(submarine.isWrecked() ? submarine.getRepairProgress() : 1.0F);
        super.render(submarine, entityYaw, partialTicks, poseStack, buffers, packedLight);
        if (submarine.isWrecked()) panel.render(submarine, poseStack, buffers, this.entityRenderDispatcher);
    }

    @Override
    protected void moveToHull(SeaCrawlerEntity submarine, float partialTicks, PoseStack poseStack) {
        if (submarine.isWrecked()) {
            float damage = 1.0F - submarine.getRepairProgress();
            poseStack.translate(0.0F, WRECK_SINK * damage, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(WRECK_ROLL * damage));
            poseStack.mulPose(Axis.XP.rotationDegrees(WRECK_PITCH * damage));
        }
        super.moveToHull(submarine, partialTicks, poseStack);
    }

    @Override
    protected Vec3 getModelPivot() {
        return MODEL_PIVOT;
    }

    @Override
    protected ResourceLocation getGlowTexture(SeaCrawlerEntity submarine) {
        return GLOW;
    }

    @Override
    public ResourceLocation getTextureLocation(SeaCrawlerEntity submarine) {
        if (!submarine.isWrecked()) return TEXTURE;
        return WRECK_STAGES[Math.min(WRECK_STAGES.length - 1, (int) (submarine.getRepairProgress() * WRECK_STAGES.length))];
    }
}
