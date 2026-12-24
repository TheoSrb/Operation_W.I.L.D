package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.tiew.operationWild.entity.misc.SeaBugEntity;
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;
import net.tiew.operationWild.entity.misc.SeaWraithEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SubmarineModuleItem extends Item {

    private static final String BOOST_KEY = "key.sprint";
    private static final String[] ABILITY_KEYS = {"key.ow.attack_1", "key.ow.slide"};
    private static final Map<SubmarineModule, Item> ITEMS = new EnumMap<>(SubmarineModule.class);

    private final SubmarineModule module;

    public SubmarineModuleItem(SubmarineModule module, Properties properties) {
        super(properties);
        this.module = module;
        ITEMS.put(module, this);
    }

    public SubmarineModule getModule() {
        return module;
    }

    @Nullable
    public static SubmarineModule moduleOf(ItemStack stack) {
        return stack.getItem() instanceof SubmarineModuleItem item ? item.module : null;
    }

    public static ItemStack iconOf(SubmarineModule module) {
        return new ItemStack(ITEMS.get(module));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        switch (module) {
            case HULL_REINFORCEMENT_1 -> addDepthLines(tooltip, 1);
            case HULL_REINFORCEMENT_2 -> addDepthLines(tooltip, Submarine.SECOND_HULL_FACTOR);
            default -> {
                tooltip.add(description().withStyle(ChatFormatting.AQUA));
                tooltip.add(vehicleNames().withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private MutableComponent description() {
        String key = "submarine.module." + module.id();
        if (module == SubmarineModule.HORIZONTAL_BOOST) return Component.translatable(key, Component.keybind(BOOST_KEY));
        int slot = module.getAbilitySlot();
        return slot < 0 ? Component.translatable(key) : Component.translatable(key, Component.keybind(ABILITY_KEYS[slot]));
    }

    private MutableComponent vehicleNames() {
        MutableComponent names = Component.empty();
        for (String vehicle : module.getVehicles()) {
            if (!names.getSiblings().isEmpty()) names.append(", ");
            names.append(Component.translatable("entity.ow." + vehicle));
        }
        return names;
    }

    private static void addDepthLines(List<Component> tooltip, int factor) {
        tooltip.add(Component.translatable("submarine.module.max_depth").withStyle(ChatFormatting.AQUA));
        tooltip.add(depthBonus("entity.ow.seabug", SeaBugEntity.REINFORCED_DEPTH_BONUS * factor));
        tooltip.add(depthBonus("entity.ow.seawraith", SeaWraithEntity.REINFORCED_DEPTH_BONUS * factor));
        tooltip.add(depthBonus("entity.ow.seacrawler", SeaCrawlerEntity.REINFORCED_DEPTH_BONUS * factor));
    }

    private static Component depthBonus(String vehicle, int bonus) {
        return Component.translatable("submarine.module.depth_bonus", Component.translatable(vehicle), bonus).withStyle(ChatFormatting.GRAY);
    }
}
