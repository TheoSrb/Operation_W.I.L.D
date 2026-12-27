package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.tiew.operationWild.entity.misc.SeaBugEntity;
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import net.tiew.operationWild.entity.misc.SeaWraithEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SubmarineModuleItem extends Item implements OWVehicleUpgrade {

    private static final String JUMP_KEY = "key.jump";
    private static final String[] ABILITY_KEYS = {"key.ow.attack_1", "key.ow.slide", "key.ow.attack_1"};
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
        List<MutableComponent> effects = effects();
        tooltip.add(effects.getFirst().withStyle(ChatFormatting.AQUA));
        effects.stream().skip(1).forEach(effect -> tooltip.add(effect.withStyle(ChatFormatting.GRAY)));
        if (effects.size() == 1) tooltip.add(vehicleNames().withStyle(ChatFormatting.GRAY));
    }

    @Override
    public List<String> vehicles() {
        return module.getVehicles();
    }

    @Override
    public List<MutableComponent> effects() {
        return switch (module) {
            case HULL_REINFORCEMENT_1 -> depthEffects(1);
            case HULL_REINFORCEMENT_2 -> depthEffects(Submarine.SECOND_HULL_FACTOR);
            default -> List.of(description());
        };
    }

    private MutableComponent description() {
        String key = "submarine.module." + module.id();
        if (module == SubmarineModule.DOUBLE_JUMP) return Component.translatable(key, Component.keybind(JUMP_KEY));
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

    private static List<MutableComponent> depthEffects(int factor) {
        return List.of(
                Component.translatable("submarine.module.max_depth"),
                depthBonus("entity.ow.seabug", SeaBugEntity.REINFORCED_DEPTH_BONUS * factor),
                depthBonus("entity.ow.seawraith", SeaWraithEntity.REINFORCED_DEPTH_BONUS * factor),
                depthBonus("entity.ow.seacrawler", SeaCrawlerEntity.REINFORCED_DEPTH_BONUS * factor),
                depthBonus("entity.ow.seatitan", SeaTitanEntity.REINFORCED_DEPTH_BONUS * factor));
    }

    private static MutableComponent depthBonus(String vehicle, int bonus) {
        return Component.translatable("submarine.module.depth_bonus", Component.translatable(vehicle), bonus);
    }
}
