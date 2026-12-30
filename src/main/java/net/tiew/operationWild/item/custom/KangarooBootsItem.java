package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.tiew.operationWild.OperationWild;

import java.util.List;

public class KangarooBootsItem extends ArmorItem {

    public static final double JUMP_BONUS = 0.13;
    public static final double SAFE_FALL_BONUS = 4.0;
    public static final double FALL_DAMAGE_REDUCTION = -0.5;

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/models/armor/kangaroo_boots.png");
    private static final ResourceLocation MODIFIER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "kangaroo_boots");

    public KangarooBootsItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.BOOTS, properties);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return super.getDefaultAttributeModifiers()
                .withModifierAdded(Attributes.JUMP_STRENGTH, new AttributeModifier(MODIFIER, JUMP_BONUS, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET)
                .withModifierAdded(Attributes.SAFE_FALL_DISTANCE, new AttributeModifier(MODIFIER, SAFE_FALL_BONUS, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET)
                .withModifierAdded(Attributes.FALL_DAMAGE_MULTIPLIER, new AttributeModifier(MODIFIER, FALL_DAMAGE_REDUCTION, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.FEET);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return TEXTURE;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.kangaroo_boots").withStyle(ChatFormatting.GRAY));
    }
}
