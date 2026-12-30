package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class UpgradeSchematicItem extends Item {

    public UpgradeSchematicItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(SubmarineModule module) {
        ItemStack stack = new ItemStack(OWItems.UPGRADE_SCHEMATIC.get());
        stack.set(OWDataComponentTypes.UPGRADE_MODULE.get(), module.id());
        return stack;
    }

    public static float modelValue(SubmarineModule module) {
        return (module.ordinal() + 1) / 100.0f;
    }

    @Nullable
    public static SubmarineModule moduleOf(ItemStack stack) {
        String id = stack.get(OWDataComponentTypes.UPGRADE_MODULE.get());
        for (SubmarineModule module : SubmarineModule.values()) {
            if (module.id().equals(id)) return module;
        }
        return null;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        SubmarineModule module = moduleOf(stack);
        if (module == null || entity.tickCount % 20 != 0 || !(entity instanceof ServerPlayer player)) return;
        OWManuscriptLedger.get(player.server).discoverUpgrade(player, SubmarineModuleItem.iconOf(module).getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        SubmarineModule module = moduleOf(stack);
        if (module != null) tooltip.add(SubmarineModuleItem.iconOf(module).getHoverName().copy().withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("schematic.hint").withStyle(ChatFormatting.GRAY));
    }
}
