package net.tiew.operationWild.item;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.tiew.operationWild.OperationWild;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class OWArmorMaterials {

    public static final Holder<ArmorMaterial> CAMOUFLAGE_ARMOR_MATERIAL = register("camouflage", Util.make(new EnumMap<>(ArmorItem.Type.class),
            attribute -> {
                attribute.put(ArmorItem.Type.BOOTS, 1);
                attribute.put(ArmorItem.Type.LEGGINGS, 2);
                attribute.put(ArmorItem.Type.CHESTPLATE, 3);
                attribute.put(ArmorItem.Type.HELMET, 1);
                attribute.put(ArmorItem.Type.BODY, 3);
            }), 10, 1f, 0f, () -> OWItems.TIGER_FUR.get(), SoundEvents.ARMOR_EQUIP_LEATHER);

    public static final Holder<ArmorMaterial> RESURRECTION_AMULET_ARMOR_MATERIAL = register("resurrection_amulet", Util.make(new EnumMap<>(ArmorItem.Type.class),
            attribute -> {
                attribute.put(ArmorItem.Type.BOOTS, 1);
                attribute.put(ArmorItem.Type.LEGGINGS, 1);
                attribute.put(ArmorItem.Type.CHESTPLATE, 1);
                attribute.put(ArmorItem.Type.HELMET, 1);
                attribute.put(ArmorItem.Type.BODY, 3);
            }), 0, 0f, 0f, () -> OWItems.PEACOCK_FEATHER.get(), SoundEvents.ARMOR_EQUIP_LEATHER);

    public static final Holder<ArmorMaterial> JADE_ARMOR_MATERIAL = register("jade", Util.make(new EnumMap<>(ArmorItem.Type.class),
            attribute -> {
                attribute.put(ArmorItem.Type.BOOTS, 2);
                attribute.put(ArmorItem.Type.LEGGINGS, 5);
                attribute.put(ArmorItem.Type.CHESTPLATE, 6);
                attribute.put(ArmorItem.Type.HELMET, 2);
                attribute.put(ArmorItem.Type.BODY, 5);
            }), 18, 0f, 0f, () -> OWItems.JADE.get(), SoundEvents.ARMOR_EQUIP_IRON);

    public static final Holder<ArmorMaterial> CHITIN_ARMOR_MATERIAL = register("chitin", Util.make(new EnumMap<>(ArmorItem.Type.class),
            attribute -> {
                attribute.put(ArmorItem.Type.BOOTS, 2);
                attribute.put(ArmorItem.Type.LEGGINGS, 6);
                attribute.put(ArmorItem.Type.CHESTPLATE, 7);
                attribute.put(ArmorItem.Type.HELMET, 3);
                attribute.put(ArmorItem.Type.BODY, 5);
            }), 12, 1f, 0f, () -> OWItems.CHITIN.get(), SoundEvents.ARMOR_EQUIP_TURTLE);

    public static final Holder<ArmorMaterial> SHARK_FLIPPERS_ARMOR_MATERIAL = register("shark_flippers", Util.make(new EnumMap<>(ArmorItem.Type.class),
            attribute -> {
                attribute.put(ArmorItem.Type.BOOTS, 1);
                attribute.put(ArmorItem.Type.LEGGINGS, 1);
                attribute.put(ArmorItem.Type.CHESTPLATE, 1);
                attribute.put(ArmorItem.Type.HELMET, 1);
                attribute.put(ArmorItem.Type.BODY, 1);
            }), 9, 0f, 0f, () -> OWItems.SHARK_FIN.get(), SoundEvents.ARMOR_EQUIP_LEATHER);

    public static final Holder<ArmorMaterial> KANGAROO_BOOTS_ARMOR_MATERIAL = register("kangaroo_boots", Util.make(new EnumMap<>(ArmorItem.Type.class),
            attribute -> {
                attribute.put(ArmorItem.Type.BOOTS, 2);
                attribute.put(ArmorItem.Type.LEGGINGS, 2);
                attribute.put(ArmorItem.Type.CHESTPLATE, 2);
                attribute.put(ArmorItem.Type.HELMET, 2);
                attribute.put(ArmorItem.Type.BODY, 2);
            }), 10, 0f, 0f, () -> OWItems.KANGAROO_FOOT.get(), SoundEvents.ARMOR_EQUIP_LEATHER);

    public static final Holder<ArmorMaterial> PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL = register("primitive_diving_suit", Util.make(new EnumMap<>(ArmorItem.Type.class),
            attribute -> {
                attribute.put(ArmorItem.Type.BOOTS, 1);
                attribute.put(ArmorItem.Type.LEGGINGS, 4);
                attribute.put(ArmorItem.Type.CHESTPLATE, 5);
                attribute.put(ArmorItem.Type.HELMET, 2);
                attribute.put(ArmorItem.Type.BODY, 4);
            }), 9, 0f, 0f, () -> Items.IRON_INGOT, SoundEvents.ARMOR_EQUIP_IRON);






    private static Holder<ArmorMaterial> register(String name, EnumMap<ArmorItem.Type, Integer> typeProtection,
                                                  int enchantability, float toughness, float knockbackResistance,
                                                  Supplier<Item> ingredientItem, Holder<SoundEvent> soundEquip) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name);
        Holder<SoundEvent> equipSound = soundEquip;
        Supplier<Ingredient> ingredient = () -> Ingredient.of(ingredientItem.get());
        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(location));

        EnumMap<ArmorItem.Type, Integer> typeMap = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            typeMap.put(type, typeProtection.get(type));
        }

        return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, location,
                new ArmorMaterial(typeProtection, enchantability, equipSound, ingredient, layers, toughness, knockbackResistance));
    }
}
