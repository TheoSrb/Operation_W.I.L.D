package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.tiew.operationWild.screen.upgrade.UpgradeTableMenu;

public class SubmarineUpgradeTableBlock extends Block {

    public SubmarineUpgradeTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, opener) -> new UpgradeTableMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                Component.translatable("container.submarine_upgrade_table")));
        return InteractionResult.CONSUME;
    }
}
