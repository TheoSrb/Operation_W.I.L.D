package net.tiew.operationWild.item.custom;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.OWItems;

public class DivingSuitItem extends ArmorItem {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/models/armor/primitive_diving_suit.png");

    public DivingSuitItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return TEXTURE;
    }

    public static boolean suppliesAir(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(OWItems.PRIMITIVE_DIVING_HELMET.get())
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(OWItems.PRIMITIVE_DIVING_CHESTPLATE.get());
    }

    public static boolean isFullyWorn(LivingEntity entity) {
        return suppliesAir(entity)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(OWItems.PRIMITIVE_DIVING_LEGGINGS.get())
                && entity.getItemBySlot(EquipmentSlot.FEET).is(OWItems.PRIMITIVE_DIVING_BOOTS.get());
    }
}
