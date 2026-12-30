package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity;
import net.tiew.operationWild.entity.client.layer.AnglerfishLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.AnglerfishModel;
import net.tiew.operationWild.entity.variants.AnglerfishVariant;

import java.util.EnumMap;
import java.util.Map;

public class AnglerfishRenderer extends OWEntityRenderer<AnglerfishEntity, AnglerfishModel<AnglerfishEntity>> {

    private static final Map<AnglerfishVariant, ResourceLocation> TEXTURES = new EnumMap<>(AnglerfishVariant.class);

    static {
        TEXTURES.put(AnglerfishVariant.DEFAULT, tex("anglerfish_default.png"));
        TEXTURES.put(AnglerfishVariant.BLACK, tex("anglerfish_black.png"));
        TEXTURES.put(AnglerfishVariant.PINK, tex("anglerfish_pink.png"));
        TEXTURES.put(AnglerfishVariant.RED, tex("anglerfish_red.png"));
        TEXTURES.put(AnglerfishVariant.GREY, tex("anglerfish_grey.png"));
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/anglerfish/" + name);
    }

    public AnglerfishRenderer(EntityRendererProvider.Context context) {
        super(context, new AnglerfishModel<>(context.bakeLayer(AnglerfishModel.LAYER_LOCATION)), 0.45f);
        this.addLayer(new AnglerfishLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "anglerfish"));
    }

    @Override
    public ResourceLocation getTextureLocation(AnglerfishEntity fish) {
        return TEXTURES.get(fish.getVariant());
    }

    @Override
    public void render(AnglerfishEntity fish, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.model.externalRiderPitch = fish.getRidePitch(partialTicks);
        this.model.externalBankRoll = fish.getBankRoll(partialTicks);
        super.render(fish, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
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
