package net.tiew.operationWild.item.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.tiew.operationWild.entity.client.model.misc.DivingSuitModel;

public class DivingSuitClientExtensions implements IClientItemExtensions {

    private static DivingSuitModel model;

    public static void bake(EntityRenderersEvent.AddLayers event) {
        model = new DivingSuitModel(event.getEntityModels().bakeLayer(DivingSuitModel.LAYER_LOCATION));
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        if (model == null) model = new DivingSuitModel(Minecraft.getInstance().getEntityModels().bakeLayer(DivingSuitModel.LAYER_LOCATION));
        model.showOnly(slot);
        return model;
    }
}
