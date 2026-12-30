package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;

import java.util.List;
import java.util.function.Supplier;

public class SubmarinePlanItem extends Item {

    private final Supplier<? extends EntityType<?>> vehicle;

    public SubmarinePlanItem(Supplier<? extends EntityType<?>> vehicle, Properties properties) {
        super(properties);
        this.vehicle = vehicle;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (!OWManuscriptLedger.get(serverPlayer.server).unlockPlan(player.getUUID(), vehicle.get())) {
                player.displayClientMessage(Component.translatable("shipyard.plan.known").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }
            player.displayClientMessage(Component.translatable("shipyard.plan.unlocked", vehicle.get().getDescription()).withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0f, 1.0f);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.2f);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("shipyard.plan.hint").withStyle(ChatFormatting.GRAY));
    }
}
