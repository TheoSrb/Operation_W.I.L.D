package net.tiew.operationWild.item.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.tiew.operationWild.entity.client.model.misc.KangarooBootsModel;

public class KangarooBootsClientExtensions implements IClientItemExtensions {

    private static KangarooBootsModel model;

    public static void bake(EntityRenderersEvent.AddLayers event) {
        model = new KangarooBootsModel(event.getEntityModels().bakeLayer(KangarooBootsModel.LAYER_LOCATION));
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        if (model == null) model = new KangarooBootsModel(Minecraft.getInstance().getEntityModels().bakeLayer(KangarooBootsModel.LAYER_LOCATION));
        return model;
    }
}
