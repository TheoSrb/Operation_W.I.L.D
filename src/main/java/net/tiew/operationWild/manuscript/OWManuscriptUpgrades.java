package net.tiew.operationWild.manuscript;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.entity.misc.SeaTitanArm;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.item.custom.OWVehicleUpgrade;
import net.tiew.operationWild.item.custom.SeaTitanArmItem;
import net.tiew.operationWild.item.custom.SubmarineModuleItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

public final class OWManuscriptUpgrades {

    private OWManuscriptUpgrades() {
    }

    public static List<Item> all() {
        return Stream.concat(
                Stream.of(SubmarineModule.values()).map(SubmarineModuleItem::iconOf),
                Stream.of(SeaTitanArm.values()).filter(arm -> arm != SeaTitanArm.BASIC).map(SeaTitanArmItem::iconOf)
        ).map(ItemStack::getItem).toList();
    }

    public static List<Item> shared() {
        return all().stream().filter(upgrade -> vehicles(upgrade).size() == OWManuscriptVehicles.types().size()).toList();
    }

    public static List<Item> sharedBySome() {
        return all().stream().filter(upgrade -> vehicles(upgrade).size() > 1 && vehicles(upgrade).size() < OWManuscriptVehicles.types().size()).toList();
    }

    public static List<Item> exclusiveTo(String vehicle) {
        return all().stream().filter(upgrade -> vehicles(upgrade).equals(List.of(vehicle))).toList();
    }

    public static List<String> vehicles(Item upgrade) {
        return upgrade instanceof OWVehicleUpgrade fitted ? fitted.vehicles() : List.of();
    }

    public static @Nullable Item byId(ResourceLocation id) {
        return all().stream().filter(upgrade -> id(upgrade).equals(id)).findFirst().orElse(null);
    }

    public static ResourceLocation id(Item upgrade) {
        return BuiltInRegistries.ITEM.getKey(upgrade);
    }
}
