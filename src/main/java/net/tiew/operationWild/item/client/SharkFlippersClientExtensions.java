package net.tiew.operationWild.item.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.tiew.operationWild.entity.client.model.misc.SharkFlippersModel;

public class SharkFlippersClientExtensions implements IClientItemExtensions {

    private static SharkFlippersModel model;

    public static void bake(EntityRenderersEvent.AddLayers event) {
        model = new SharkFlippersModel(event.getEntityModels().bakeLayer(SharkFlippersModel.LAYER_LOCATION));
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        if (model == null) model = new SharkFlippersModel(Minecraft.getInstance().getEntityModels().bakeLayer(SharkFlippersModel.LAYER_LOCATION));
        return model;
    }
}
