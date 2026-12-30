package net.tiew.operationWild.screen;

import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.screen.blocks.DNAAnalyserMenu;
import net.tiew.operationWild.screen.blocks.SaddlerMenu;
import net.tiew.operationWild.screen.entity.OWInventoryMenu;
import net.tiew.operationWild.screen.entity.submarine.SubmarineInventoryMenu;

public class OWMenuRegister {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, OperationWild.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<OWInventoryMenu>> OW_INVENTORY_MENU =
            MENUS.register("ow_inventory_menu", () -> new MenuType<>(
                    (containerId, playerInventory) -> new OWInventoryMenu(containerId, playerInventory, new ItemStackHandler(3)),
                    FeatureFlags.VANILLA_SET
            ));

    public static final DeferredHolder<MenuType<?>, MenuType<SubmarineInventoryMenu>> SUBMARINE_INVENTORY_MENU =
            MENUS.register("submarine_inventory_menu", () -> IMenuTypeExtension.create(SubmarineInventoryMenu::fromNetwork));

    public static final DeferredHolder<MenuType<?>, MenuType<SaddlerMenu>> SADDLER_MENU =
            MENUS.register("saddler_menu", () -> new MenuType<>(SaddlerMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<DNAAnalyserMenu>> DNA_ANALYSER_MENU =
            MENUS.register("dna_analyser_menu", () -> new MenuType<>(
                    (containerId, playerInventory) -> new DNAAnalyserMenu(containerId, playerInventory, new ItemStackHandler(1)),
                    FeatureFlags.VANILLA_SET
            ));

    public static final DeferredHolder<MenuType<?>, MenuType<net.tiew.operationWild.screen.shipyard.ShipyardMenu>> SHIPYARD_MENU =
            MENUS.register("shipyard_menu", () -> new MenuType<>(net.tiew.operationWild.screen.shipyard.ShipyardMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<net.tiew.operationWild.screen.upgrade.UpgradeTableMenu>> UPGRADE_TABLE_MENU =
            MENUS.register("upgrade_table_menu", () -> new MenuType<>(net.tiew.operationWild.screen.upgrade.UpgradeTableMenu::new, FeatureFlags.VANILLA_SET));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}