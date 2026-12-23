package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SeaBugEntity;
import net.tiew.operationWild.entity.misc.Submarine;

import java.util.List;
import java.util.function.Supplier;

public class SubmarineItem extends Item {

    private final Supplier<? extends EntityType<? extends Submarine>> type;

    public SubmarineItem(Supplier<? extends EntityType<? extends Submarine>> type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(stack);

        BlockPos pos = hit.getBlockPos();
        if (!level.getFluidState(pos).is(Fluids.WATER)) {
            player.displayClientMessage(Component.translatable("submarine.needWater").setStyle(Style.EMPTY.withBold(true).withColor(0xFF5555)), true);
            return InteractionResultHolder.fail(stack);
        }

        EntityType<? extends Submarine> entityType = type.get();
        Vec3 spawn = findSpawn(level, player, hit, entityType);
        if (spawn == null) {
            player.displayClientMessage(Component.translatable("submarine.noRoom").setStyle(Style.EMPTY.withBold(true).withColor(0xFF5555)), true);
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            Submarine submarine = entityType.create(level);
            if (submarine == null) return InteractionResultHolder.fail(stack);
            submarine.moveTo(spawn.x, spawn.y, spawn.z, player.getYRot(), 0.0f);
            submarine.setYBodyRot(player.getYRot());
            submarine.setYHeadRot(player.getYRot());
            submarine.setOwnerUUID(player.getUUID());
            submarine.setSaddle(true);
            level.addFreshEntity(submarine);
            if (!player.isCreative()) stack.shrink(1);

            if (player instanceof ServerPlayer serverPlayer && player.getServer() != null) {
                AdvancementHolder advancement = player.getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "captain"));
                if (advancement != null) {
                    serverPlayer.getAdvancements().award(advancement, "impossible");
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static Vec3 findSpawn(Level level, Player player, BlockHitResult hit, EntityType<? extends Submarine> entityType) {
        float width = entityType.getWidth();
        float height = entityType.getHeight();
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        flat = flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize();
        Vec3 surface = hit.getLocation();
        double[] pushes = {width * 0.5 + 0.6, width * 0.5 + 1.6, width * 0.5 + 3.0};
        double[] sinks = {height * 0.65, height * 0.35, height, 0.0};
        for (double push : pushes) {
            for (double sink : sinks) {
                Vec3 base = surface.add(flat.scale(push)).subtract(0, sink, 0);
                AABB box = entityType.getSpawnAABB(base.x, base.y, base.z);
                if (level.noCollision(box) && level.containsAnyLiquid(box)) {
                    return base;
                }
            }
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("submarine.tooltip.depth", SeaBugEntity.MAX_DEPTH).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("submarine.tooltip.hull", 100).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("submarine.tooltip.speed", Component.translatable("submarine.tooltip.speed.fast")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("submarine.tooltip.controls.mouse").withStyle(ChatFormatting.DARK_GRAY));
    }
}
