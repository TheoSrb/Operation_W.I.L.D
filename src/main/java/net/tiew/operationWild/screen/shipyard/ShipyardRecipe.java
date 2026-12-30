package net.tiew.operationWild.screen.shipyard;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.item.OWItems;

import java.util.List;
import java.util.function.Supplier;

public enum ShipyardRecipe {

    SEABUG(() -> OWEntityRegistry.SEABUG.get(), () -> List.of(
            new Cost(OWItems.SEABUG_COCKPIT.get(), 1),
            new Cost(OWItems.SEABUG_HULL.get(), 1),
            new Cost(OWItems.SEABUG_PORTHOLE.get(), 1))),

    SEAWRAITH(() -> OWEntityRegistry.SEAWRAITH.get(), () -> List.of(
            new Cost(OWItems.STEEL_INGOT.get(), 24),
            new Cost(Items.GLASS, 16),
            new Cost(Items.PRISMARINE_CRYSTALS, 8),
            new Cost(Items.REDSTONE_BLOCK, 4),
            new Cost(OWItems.BATTERY.get(), 2))),

    SEATITAN(() -> OWEntityRegistry.SEATITAN.get(), () -> List.of(
            new Cost(OWItems.STEEL_INGOT.get(), 40),
            new Cost(Items.IRON_BLOCK, 8),
            new Cost(Items.PISTON, 6),
            new Cost(Items.DIAMOND, 4),
            new Cost(OWItems.BATTERY.get(), 3)));

    public record Cost(Item item, int count) {

        public int held(Inventory inventory) {
            int total = 0;
            for (ItemStack stack : inventory.items) {
                if (stack.is(item)) total += stack.getCount();
            }
            return total;
        }
    }

    private final Supplier<EntityType<? extends Submarine>> type;
    private final Supplier<List<Cost>> costs;

    ShipyardRecipe(Supplier<EntityType<? extends Submarine>> type, Supplier<List<Cost>> costs) {
        this.type = type;
        this.costs = costs;
    }

    public EntityType<? extends Submarine> type() {
        return type.get();
    }

    public List<Cost> costs() {
        return costs.get();
    }

    public boolean isAffordable(Inventory inventory) {
        return costs().stream().allMatch(cost -> cost.held(inventory) >= cost.count());
    }

    public static List<Cost> wreckCosts() {
        return List.of(
                new Cost(OWItems.STEEL_INGOT.get(), 32),
                new Cost(Items.IRON_BLOCK, 8),
                new Cost(Items.GLASS, 24),
                new Cost(Items.REDSTONE_BLOCK, 6),
                new Cost(OWItems.BATTERY.get(), 3));
    }

    public void consume(Inventory inventory) {
        for (Cost cost : costs()) {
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
}
