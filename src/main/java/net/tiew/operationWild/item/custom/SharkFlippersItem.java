package net.tiew.operationWild.item.custom;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.tiew.operationWild.OperationWild;

public class SharkFlippersItem extends ArmorItem {

    public static final double LAND_SLOWDOWN = -0.25;
    public static final double SWIM_BONUS = 0.6;

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/models/armor/shark_flippers.png");
    private static final ResourceLocation MODIFIER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "shark_flippers");

    public SharkFlippersItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.BOOTS, properties);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return super.getDefaultAttributeModifiers()
                .withModifierAdded(NeoForgeMod.SWIM_SPEED, new AttributeModifier(MODIFIER, SWIM_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.FEET)
                .withModifierAdded(Attributes.MOVEMENT_SPEED, new AttributeModifier(MODIFIER, LAND_SLOWDOWN, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.FEET);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return TEXTURE;
    }
}
