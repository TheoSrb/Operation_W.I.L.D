package net.tiew.operationWild.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.custom.BurrowerClawsItem;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class BurrowerClawsDigging {

    private static final float SLOWDOWN_PER_EXTRA_BLOCK = 0.75f;
    private static final double REACH_MARGIN = 1.0;

    private static boolean digging;

    private BurrowerClawsDigging() {}

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (event.getPosition().isEmpty() || !digsWide(player, event.getState())) return;
        BlockPos center = event.getPosition().get();
        long extra = around(center, facing(player, center).getAxis()).stream().filter(pos -> canDig(player.level(), pos)).count();
        event.setNewSpeed(event.getNewSpeed() / (1.0f + extra * SLOWDOWN_PER_EXTRA_BLOCK));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (digging || !(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!digsWide(player, event.getState())) return;

        BlockPos center = event.getPos().immutable();
        List<BlockPos> targets = around(center, facing(player, center).getAxis());
        digging = true;
        try {
            for (BlockPos pos : targets) {
                if (!(player.getMainHandItem().getItem() instanceof BurrowerClawsItem)) return;
                dig(level, player, pos);
            }
        } finally {
            digging = false;
        }
    }

    private static List<BlockPos> around(BlockPos center, Direction.Axis axis) {
        List<BlockPos> positions = new ArrayList<>(8);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                positions.add(switch (axis) {
                    case X -> center.offset(0, a, b);
                    case Y -> center.offset(a, 0, b);
                    case Z -> center.offset(a, b, 0);
                });
            }
        }
        return positions;
    }

    private static boolean canDig(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return isLoose(state) && state.getDestroySpeed(level, pos) >= 0;
    }

    private static void dig(ServerLevel level, ServerPlayer player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!canDig(level, pos) || !level.mayInteract(player, pos)) return;
        if (!player.gameMode.destroyBlock(pos)) return;
        level.sendParticles(player, new BlockParticleOption(ParticleTypes.BLOCK, state), false,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.05);
    }

    private static boolean digsWide(Player player, BlockState state) {
        return player.getMainHandItem().getItem() instanceof BurrowerClawsItem && !player.isShiftKeyDown() && isLoose(state);
    }

    private static boolean isLoose(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_SHOVEL) && !(state.getBlock() instanceof BrushableBlock);
    }

    private static Direction facing(Player player, BlockPos center) {
        HitResult hit = player.pick(player.blockInteractionRange() + REACH_MARGIN, 1.0f, false);
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK && block.getBlockPos().equals(center)) return block.getDirection();
        return Direction.orderedByNearest(player)[0];
    }
}
