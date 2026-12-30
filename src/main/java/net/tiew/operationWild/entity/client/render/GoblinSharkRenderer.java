package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity;
import net.tiew.operationWild.entity.client.layer.GoblinSharkLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.GoblinSharkModel;
import net.tiew.operationWild.entity.variants.GoblinSharkVariant;

import java.util.EnumMap;
import java.util.Map;

public class GoblinSharkRenderer extends OWEntityRenderer<GoblinSharkEntity, GoblinSharkModel<GoblinSharkEntity>> {

    private static final Map<GoblinSharkVariant, ResourceLocation> TEXTURES = new EnumMap<>(GoblinSharkVariant.class);

    static {
        TEXTURES.put(GoblinSharkVariant.DEFAULT, tex("goblin_shark_default.png"));
        TEXTURES.put(GoblinSharkVariant.GREY, tex("goblin_shark_grey.png"));
        TEXTURES.put(GoblinSharkVariant.BROWN, tex("goblin_shark_brown.png"));
        TEXTURES.put(GoblinSharkVariant.PINK, tex("goblin_shark_pink.png"));
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/goblin_shark/" + name);
    }

    public GoblinSharkRenderer(EntityRendererProvider.Context context) {
        super(context, new GoblinSharkModel<>(context.bakeLayer(GoblinSharkModel.LAYER_LOCATION)), 0.9f);
        this.addLayer(new GoblinSharkLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "goblin_shark"));
    }

    @Override
    public ResourceLocation getTextureLocation(GoblinSharkEntity shark) {
        return TEXTURES.get(shark.getVariant());
    }

    @Override
    public void render(GoblinSharkEntity shark, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.model.externalRiderPitch = shark.getRidePitch(partialTicks);
        this.model.externalBankRoll = shark.getBankRoll(partialTicks);
        super.render(shark, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public double distanceToShowRealInfos() {
        return 5;
    }

    @Override
    public double infosUpOffset() {
        return 0.1;
    }
}
