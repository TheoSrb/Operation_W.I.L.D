package net.tiew.operationWild.note;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.tiew.operationWild.client.OWClientHooks;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;

import java.util.List;

public class AdventurerNoteItem extends BlockItem {

    public AdventurerNoteItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack of(String note) {
        ItemStack stack = new ItemStack(OWItems.ADVENTURER_NOTE.get());
        if (!note.isEmpty()) stack.set(OWDataComponentTypes.NOTE.get(), note);
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        boolean placing = player != null && player.isCreative() && player.isSecondaryUseActive();
        return placing ? super.useOn(context) : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String id = stack.get(OWDataComponentTypes.NOTE.get());
        if (OWNotes.get(id) == null) return InteractionResultHolder.pass(stack);
        if (level.isClientSide) {
            OWClientHooks.readNote(id);
        } else if (player instanceof ServerPlayer reader) {
            OWManuscriptLedger.get(reader.server).recordNote(reader, id);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        OWNote note = OWNotes.get(stack.get(OWDataComponentTypes.NOTE.get()));
        if (note == null) return;
        tooltip.add(note.heading().copy().withStyle(ChatFormatting.GOLD));
        tooltip.add(note.byline().copy().withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("ow.note.read").withStyle(ChatFormatting.DARK_GRAY));
        if (flag.isCreative()) tooltip.add(Component.translatable("ow.note.place").withStyle(ChatFormatting.DARK_GRAY));
    }
}
