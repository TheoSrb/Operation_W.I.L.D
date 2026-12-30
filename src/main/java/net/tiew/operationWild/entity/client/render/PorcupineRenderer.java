package net.tiew.operationWild.entity.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.PorcupineModel;
import net.tiew.operationWild.entity.variants.PorcupineVariant;

import java.util.EnumMap;
import java.util.Map;

public class PorcupineRenderer extends OWEntityRenderer<PorcupineEntity, PorcupineModel<PorcupineEntity>> {

    private static final Map<PorcupineVariant, ResourceLocation> TEXTURES = new EnumMap<>(PorcupineVariant.class);

    static {
        TEXTURES.put(PorcupineVariant.DEFAULT, tex("porcupine_default.png"));
        TEXTURES.put(PorcupineVariant.BROWN, tex("porcupine_brown.png"));
        TEXTURES.put(PorcupineVariant.GREY, tex("porcupine_grey.png"));
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/porcupine/" + name);
    }

    public PorcupineRenderer(EntityRendererProvider.Context context) {
        super(context, new PorcupineModel<>(context.bakeLayer(PorcupineModel.LAYER_LOCATION)), 0.4f);
        this.addLayer(new OWInjuryLayer<>(this, "porcupine"));
    }

    @Override
    public ResourceLocation getTextureLocation(PorcupineEntity porcupine) {
        return TEXTURES.get(porcupine.getVariant());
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
