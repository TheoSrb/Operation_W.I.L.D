package net.tiew.operationWild.entity.vehicle;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

public class OWBoatTypes {
    private static final String NAMESPACE = "ow";

    public static final EnumProxy<Boat.Type> REDWOOD = new EnumProxy<>(Boat.Type.class,
            block("redwood_planks"),
            NAMESPACE + ":redwood",
            item("redwood_boat"),
            item("redwood_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);

    public static final EnumProxy<Boat.Type> EBONY = new EnumProxy<>(Boat.Type.class,
            block("ebony_planks"),
            NAMESPACE + ":ebony",
            item("ebony_boat"),
            item("ebony_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);

    public static final EnumProxy<Boat.Type> CYPRESS = new EnumProxy<>(Boat.Type.class,
            block("cypress_planks"),
            NAMESPACE + ":cypress",
            item("cypress_boat"),
            item("cypress_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);
    public static final EnumProxy<Boat.Type> BAOBAB = new EnumProxy<>(Boat.Type.class,
            block("baobab_planks"),
            NAMESPACE + ":baobab",
            item("baobab_boat"),
            item("baobab_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);
    public static final EnumProxy<Boat.Type> PINE = new EnumProxy<>(Boat.Type.class,
            block("pine_planks"),
            NAMESPACE + ":pine",
            item("pine_boat"),
            item("pine_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);
    public static final EnumProxy<Boat.Type> LARCH = new EnumProxy<>(Boat.Type.class,
            block("larch_planks"),
            NAMESPACE + ":larch",
            item("larch_boat"),
            item("larch_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);
    public static final EnumProxy<Boat.Type> PALM = new EnumProxy<>(Boat.Type.class,
            block("palm_planks"),
            NAMESPACE + ":palm",
            item("palm_boat"),
            item("palm_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);
    public static final EnumProxy<Boat.Type> WILLOW = new EnumProxy<>(Boat.Type.class,
            block("willow_planks"),
            NAMESPACE + ":willow",
            item("willow_boat"),
            item("willow_chest_boat"),
            (Supplier<Item>) () -> Items.STICK,
            false);

    private static Supplier<Block> block(String path) {
        return () -> BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(NAMESPACE, path));
    }

    private static Supplier<Item> item(String path) {
        return () -> BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(NAMESPACE, path));
    }
}
