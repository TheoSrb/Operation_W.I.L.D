package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.tiew.operationWild.entity.misc.SeaTitanArm;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SeaTitanArmItem extends Item implements OWVehicleUpgrade {

    private static final String VEHICLE = "seatitan";

    private final SeaTitanArm arm;

    public SeaTitanArmItem(SeaTitanArm arm, Properties properties) {
        super(properties);
        this.arm = arm;
    }

    @Nullable
    public static SeaTitanArm armOf(ItemStack stack) {
        return stack.getItem() instanceof SeaTitanArmItem item ? item.arm : null;
    }

    public static ItemStack iconOf(SeaTitanArm arm) {
        return new ItemStack(switch (arm) {
            case BASIC -> OWItems.SEATITAN_BASIC_ARM.get();
            case ANCHOR -> OWItems.SEATITAN_ANCHOR_ARM.get();
            case TRANQUILIZER -> OWItems.SEATITAN_TRANQUILIZER_ARM.get();
            case DRILL -> OWItems.SEATITAN_DRILL_ARM.get();
            case SHIELD -> OWItems.SEATITAN_SHIELD_ARM.get();
            case PULSE -> OWItems.SEATITAN_PULSE_ARM.get();
            case RIVETER -> OWItems.SEATITAN_RIVETER_ARM.get();
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        effects().forEach(effect -> tooltip.add(effect.withStyle(ChatFormatting.AQUA)));
        tooltip.add(Component.translatable("entity.ow." + VEHICLE).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public List<String> vehicles() {
        return List.of(VEHICLE);
    }

    @Override
    public List<MutableComponent> effects() {
        return List.of(Component.translatable("submarine.arm." + arm.id()));
    }
}
