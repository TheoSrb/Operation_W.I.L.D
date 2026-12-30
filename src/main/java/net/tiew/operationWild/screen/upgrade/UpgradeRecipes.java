package net.tiew.operationWild.screen.upgrade;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.screen.shipyard.ShipyardRecipe.Cost;

import java.util.List;

public final class UpgradeRecipes {

    private UpgradeRecipes() {
    }

    public static List<Cost> costs(SubmarineModule module) {
        return switch (module) {
            case HULL_REINFORCEMENT_1 -> List.of(cost(steel(), 8), cost(Items.IRON_INGOT, 8), cost(Items.PRISMARINE_SHARD, 6));
            case HULL_REINFORCEMENT_2 -> List.of(cost(OWItems.HULL_REINFORCEMENT_MODULE_1.get(), 1), cost(steel(), 16), cost(Items.DIAMOND, 3), cost(OWBlocks.ABYSSAL_FLOWER.asItem(), 3));
            case ELECTRIC_INSULATION -> List.of(cost(Items.COPPER_INGOT, 12), cost(OWItems.STINGING_FILAMENT.get(), 4), cost(steel(), 4));
            case POWER_SAVER -> List.of(cost(Items.REDSTONE, 16), cost(OWItems.BIOLUMINESCENT_JELLY.get(), 2), cost(Items.COPPER_INGOT, 8));
            case RECHARGE_TURBINE -> List.of(cost(Items.COPPER_INGOT, 12), cost(Items.REDSTONE, 12), cost(OWItems.STEEL_INGOT.get(), 8), cost(OWItems.BATTERY.get(), 1));
            case AUTO_REPAIR -> List.of(cost(steel(), 12), cost(OWItems.CRAB_CLAW_WRENCH.get(), 5), cost(Items.REDSTONE, 12), cost(Items.DIAMOND, 1));
            case LONG_RANGE_LIGHTS -> List.of(cost(Items.GLOWSTONE_DUST, 8), cost(Items.GLASS, 6), cost(Items.IRON_INGOT, 4));
            case SILENT_LIGHTS -> List.of(cost(OWItems.STEEL_INGOT.get(), 6), cost(OWItems.BIOLUMINESCENT_BULB.get(), 9), cost(OWItems.ANGLERFISH_LANTERN.get(), 2));
            case STEAM_PURGE -> List.of(cost(Items.COPPER_INGOT, 12), cost(Items.PISTON, 2), cost(Items.BLAZE_POWDER, 4), cost(steel(), 6));
            case RACING_PROPELLER -> List.of(cost(Items.IRON_INGOT, 12), cost(Items.PHANTOM_MEMBRANE, 2), cost(Items.REDSTONE, 8));
            case LIGHT_DECOY -> List.of(cost(Items.GLOWSTONE_DUST, 12), cost(Items.GLOW_INK_SAC, 4), cost(Items.IRON_INGOT, 6));
            case EMERGENCY_EJECTION -> List.of(cost(Items.PISTON, 2), cost(Items.GUNPOWDER, 8), cost(steel(), 6));
            case SILENT_ENGINE -> List.of(cost(steel(), 8), cost(Items.SLIME_BALL, 8), cost(Items.WHITE_WOOL, 4), cost(Items.REDSTONE, 8));
            case SONAR -> List.of(cost(Items.AMETHYST_SHARD, 8), cost(Items.COPPER_INGOT, 12), cost(Items.REDSTONE, 12));
            case INK_CLOUD -> List.of(cost(Items.INK_SAC, 16), cost(Items.PISTON, 1), cost(steel(), 6));
            case EXTENDED_HOLD -> List.of(cost(steel(), 12), cost(Items.BARREL, 4), cost(Items.IRON_INGOT, 8));
            case CHARGING_STATION -> List.of(cost(Items.GOLD_INGOT, 8), cost(Items.REDSTONE_BLOCK, 2), cost(OWItems.BATTERY.get(), 2));
            case OXYGEN_HALO -> List.of(cost(Items.PRISMARINE_CRYSTALS, 12), cost(Items.GLASS, 8), cost(Items.SEA_LANTERN, 2), cost(steel(), 6));
            case MOTHER_BEACON -> List.of(cost(Items.COMPASS, 1), cost(Items.AMETHYST_SHARD, 6), cost(Items.GOLD_INGOT, 6), cost(Items.SEA_LANTERN, 1));
            case HEAVY_SOLES -> List.of(cost(Items.IRON_BLOCK, 4), cost(steel(), 10), cost(Items.SLIME_BALL, 4));
            case CAPACITOR -> List.of(cost(Items.COPPER_INGOT, 16), cost(Items.GOLD_INGOT, 8), cost(OWItems.BATTERY.get(), 1));
            case TERRAIN_SCANNER -> List.of(cost(Items.AMETHYST_SHARD, 6), cost(Items.GOLD_INGOT, 6), cost(OWItems.OWL_EYE.get(), 7), cost(Items.REDSTONE, 12));
            case DOUBLE_JUMP -> List.of(cost(Items.PISTON, 4), cost(steel(), 10), cost(Items.PHANTOM_MEMBRANE, 2));
            case VERSATILITY -> List.of(cost(steel(), 16), cost(Items.DIAMOND, 4), cost(Items.PISTON, 4), cost(Items.BLAZE_POWDER, 6));
            case AUXILIARY_TANK -> List.of(cost(OWItems.FUEL_CAN.get(), 2), cost(steel(), 10), cost(Items.COPPER_INGOT, 8));
        };
    }

    public static boolean isAffordable(SubmarineModule module, Inventory inventory) {
        return costs(module).stream().allMatch(cost -> cost.held(inventory) >= cost.count());
    }

    public static void consume(SubmarineModule module, Inventory inventory) {
        for (Cost cost : costs(module)) {
            int left = cost.count();
            for (ItemStack stack : inventory.items) {
                if (left <= 0) break;
                if (!stack.is(cost.item())) continue;
                int taken = Math.min(left, stack.getCount());
                stack.shrink(taken);
                left -= taken;
            }
        }
        inventory.setChanged();
    }

    private static Item steel() {
        return OWItems.STEEL_INGOT.get();
    }

    private static Cost cost(Item item, int count) {
        return new Cost(item, count);
    }
}
