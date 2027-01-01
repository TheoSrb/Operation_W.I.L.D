package net.tiew.operationWild.block.custom;

import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.tiew.operationWild.OperationWild;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleHands {

    private TempleHands() {
    }

    @SubscribeEvent
    public static void onUseWhileSneaking(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isShiftKeyDown() || event.getEntity().isCreative()) return;
        if (answersHand(event.getLevel().getBlockState(event.getPos()).getBlock())) event.setUseBlock(TriState.TRUE);
    }

    private static boolean answersHand(Block block) {
        return block instanceof TempleVotiveBlock || block instanceof TempleBrazierBlock || block instanceof TempleLeverBlock || block instanceof TempleSluiceBlock || block instanceof TempleTotemBlock;
    }
}
