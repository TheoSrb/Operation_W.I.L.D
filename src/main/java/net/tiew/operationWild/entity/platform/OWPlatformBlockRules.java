package net.tiew.operationWild.entity.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class OWPlatformBlockRules {

    private OWPlatformBlockRules() {
    }

    public static boolean hasContextualCollision(BlockState state) {
        return state.getBlock() instanceof ScaffoldingBlock || state.getBlock() instanceof PowderSnowBlock;
    }

    public static CollisionContext gridContext(Entity entity, double gridBottom) {
        ItemStack held = entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
        return new EntityCollisionContext(entity.isDescending(), gridBottom, held,
                fluid -> entity instanceof LivingEntity living && living.canStandOnFluid(fluid), entity) {
        };
    }

    public static VoxelShape contextualShape(OWPlatform platform, BlockPos cell, CollisionContext context) {
        return platform.get(cell).getCollisionShape(platform.level(), cell, context).move(cell.getX(), cell.getY(), cell.getZ());
    }
}
