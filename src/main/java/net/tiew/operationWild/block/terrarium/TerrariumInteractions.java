package net.tiew.operationWild.block.terrarium;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.entity.OWCarriedCompanions;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class TerrariumInteractions {

    private static final double DECORATION_MARGIN = 0.2;
    private static final double DECORATION_SPACING = 0.22;
    private static final float YAW_STEP = 22.5f;
    private static final int TARANTULAS_PER_CELL = 2;
    private static final int TARANTULAS_MAX = 12;
    private static final double PICK_REACH = 12.0;

    private TerrariumInteractions() {
    }

    static void useItem(ServerLevel level, BlockPos pos, Player player, ItemStack stack, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity clicked)) return;
        TerrariumBox box = clicked.box();
        Vec3 aim = aim(level, box, player, hit);

        if (stack.getItem() instanceof SpawnEggItem egg) {
            if (egg.getType(stack) == OWEntityRegistry.TARANTULA.get()) spawnTarantula(level, box, player, stack, aim);
            return;
        }

        TerrariumLayout.Target support = target(level, box, player, TerrariumLayout::isSupport);
        if (support != null) {
            stackDecoration(level, box, player, stack, support);
            return;
        }
        if (isSubstrate(stack) && fillSubstrate(level, box, player, stack)) return;
        addDecoration(level, box, player, stack, aim);
    }

    static void useHand(ServerLevel level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity clicked)) return;
        TerrariumBox box = clicked.box();
        Vec3 aim = aim(level, box, player, hit);

        if (player.isShiftKeyDown()) {
            if (!removeDecoration(level, box, player, aim)) removeSubstrate(level, box, player);
            return;
        }

        if (OWCarriedCompanions.getCarried(player) instanceof TarantulaEntity carried) {
            if (!hasRoom(level, box) || !carried.canPilotAttacks(player)) return;
            carried.moveIntoTerrarium(box.min(), floorPoint(level, box, aim));
            OWAdvancementAwards.grant(player, OWAdvancements.UNDER_GLASS);
            return;
        }

        takeTarantula(level, box, player, hit);
    }

    static void restoreSubstrate(Level level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity placed) || !placed.substrate().isEmpty()) return;
        TerrariumBox box = placed.box();
        if (pos.getY() != box.min().getY()) return;

        ItemStack soil = ItemStack.EMPTY;
        int best = 0;
        List<ItemStack> found = new java.util.ArrayList<>();
        for (BlockPos floor : box.floorCells()) {
            if (level.getBlockEntity(floor) instanceof TerrariumBlockEntity cell && !cell.substrate().isEmpty()) found.add(cell.substrate());
        }
        for (ItemStack candidate : found) {
            int count = (int) found.stream().filter(other -> other.is(candidate.getItem())).count();
            if (count <= best) continue;
            best = count;
            soil = candidate;
        }
        if (soil.isEmpty()) return;

        if (player.hasInfiniteMaterials()) {
            placed.setSubstrate(soil.copyWithCount(1));
            return;
        }
        Item wanted = soil.getItem();
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack owned = player.getInventory().getItem(slot);
            if (!owned.is(wanted)) continue;
            placed.setSubstrate(owned.split(1));
            return;
        }
    }

    public static boolean isSubstrate(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) return false;
        Block block = item.getBlock();
        BlockState state = block.defaultBlockState();
        return !(block instanceof EntityBlock) && state.getRenderShape() == RenderShape.MODEL
                && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)
                && state.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    private static Vec3 aim(ServerLevel level, TerrariumBox box, Player player, BlockHitResult hit) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1f);
        BlockPos min = box.min();
        double floor = min.getY() + TerrariumBox.SUBSTRATE_TOP;

        Vec3 point = hit.getLocation().add(look.scale(0.3));
        if (look.y < -0.05) {
            double t = (floor - eye.y) / look.y;
            if (t > 0 && t < 8) point = eye.add(look.scale(t));
        }
        return new Vec3(
                Mth.clamp(point.x, min.getX() + DECORATION_MARGIN, box.max().getX() + 1 - DECORATION_MARGIN),
                floor,
                Mth.clamp(point.z, min.getZ() + DECORATION_MARGIN, box.max().getZ() + 1 - DECORATION_MARGIN));
    }

    private static boolean fillSubstrate(ServerLevel level, TerrariumBox box, Player player, ItemStack stack) {
        boolean filled = false;
        SoundType sound = ((BlockItem) stack.getItem()).getBlock().defaultBlockState().getSoundType();
        for (BlockPos pos : box.floorCells()) {
            if (stack.isEmpty()) break;
            if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) || !cell.substrate().isEmpty()) continue;
            cell.setSubstrate(stack.copyWithCount(1));
            stack.consume(1, player);
            filled = true;
        }
        if (filled) level.playSound(null, player.blockPosition(), sound.getPlaceSound(), SoundSource.BLOCKS, 1.0f, 0.9f);
        return filled;
    }

    private static void removeSubstrate(ServerLevel level, TerrariumBox box, Player player) {
        boolean removed = false;
        for (BlockPos pos : box.floorCells()) {
            if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) || cell.substrate().isEmpty()) continue;
            give(player, cell.substrate().copy());
            cell.setSubstrate(ItemStack.EMPTY);
            removed = true;
        }
        if (removed) level.playSound(null, player.blockPosition(), SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 0.8f, 1.1f);
    }

    private static TerrariumLayout.Target target(ServerLevel level, TerrariumBox box, Player player, Predicate<ItemStack> filter) {
        return TerrariumLayout.pick(level, box, player.getEyePosition(), player.getViewVector(1f), PICK_REACH, filter);
    }

    private static void stackDecoration(ServerLevel level, TerrariumBox box, Player player, ItemStack stack, TerrariumLayout.Target target) {
        TerrariumBlockEntity cell = target.cell();
        TerrariumDecoration base = target.placed().decoration();
        if (cell.decorations().size() >= TerrariumLayout.MAX_DECORATIONS) return;
        TerrariumLayout.Placed top = TerrariumLayout.top(TerrariumLayout.place(cell), base.x(), base.z());
        if (top == null || !TerrariumLayout.isSupport(top.decoration().stack())) return;
        if (!TerrariumLayout.fits(cell, top.column(), top.index(), stack, box.innerHeight())) return;
        insert(level, cell, player, stack, base.x(), base.z());
    }

    private static void insert(ServerLevel level, TerrariumBlockEntity cell, Player player, ItemStack stack, float x, float z) {
        float yaw = Math.round(player.getYRot() / YAW_STEP) * YAW_STEP;
        cell.addDecoration(new TerrariumDecoration(stack.copyWithCount(1), x, z, yaw));
        stack.consume(1, player);
        level.playSound(null, cell.getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.9f, 1.0f);
    }

    private static void addDecoration(ServerLevel level, TerrariumBox box, Player player, ItemStack stack, Vec3 aim) {
        BlockPos pos = BlockPos.containing(aim.x, box.min().getY(), aim.z);
        if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell)) return;
        if (cell.decorations().size() >= TerrariumLayout.MAX_DECORATIONS) return;
        if (TerrariumLayout.columns(TerrariumLayout.place(cell)) >= TerrariumLayout.MAX_COLUMNS) return;

        float x = (float) (aim.x - pos.getX());
        float z = (float) (aim.z - pos.getZ());
        for (TerrariumDecoration other : cell.decorations()) {
            if (Math.hypot(other.x() - x, other.z() - z) < DECORATION_SPACING) return;
        }
        insert(level, cell, player, stack, x, z);
    }

    private static boolean removeDecoration(ServerLevel level, TerrariumBox box, Player player, Vec3 aim) {
        TerrariumLayout.Target aimed = target(level, box, player, stack -> true);
        TerrariumBlockEntity best = aimed == null ? null : aimed.cell();
        int bestIndex = aimed == null ? -1 : aimed.placed().index();
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : box.floorCells()) {
            if (aimed != null) break;
            if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell)) continue;
            for (int i = 0; i < cell.decorations().size(); i++) {
                TerrariumDecoration decoration = cell.decorations().get(i);
                double distance = Math.hypot(pos.getX() + decoration.x() - aim.x, pos.getZ() + decoration.z() - aim.z);
                if (distance > bestDistance) continue;
                bestDistance = distance;
                best = cell;
                bestIndex = i;
            }
        }
        if (best == null) return false;
        give(player, best.removeDecoration(bestIndex).stack().copy());
        level.playSound(null, player.blockPosition(), SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.9f, 1.0f);
        return true;
    }

    private static void give(Player player, ItemStack stack) {
        if (player.hasInfiniteMaterials() && player.getInventory().contains(stack)) return;
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    public static List<TarantulaEntity> tarantulas(ServerLevel level, TerrariumBox box) {
        net.minecraft.world.phys.AABB area = net.minecraft.world.phys.AABB.encapsulatingFullBlocks(box.min(), box.max());
        return level.getEntitiesOfClass(TarantulaEntity.class, area, tarantula -> tarantula.isAlive() && tarantula.isInTerrarium());
    }

    private static boolean hasRoom(ServerLevel level, TerrariumBox box) {
        return tarantulas(level, box).size() < Math.min(TARANTULAS_MAX, box.floorArea() * TARANTULAS_PER_CELL);
    }

    private static Vec3 floorPoint(ServerLevel level, TerrariumBox box, Vec3 aim) {
        BlockPos pos = BlockPos.containing(aim.x, box.min().getY(), aim.z);
        boolean soil = level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell && !cell.substrate().isEmpty();
        return new Vec3(aim.x, box.min().getY() + (soil ? TerrariumBox.SUBSTRATE_TOP : TerrariumBox.BASE), aim.z);
    }

    private static void spawnTarantula(ServerLevel level, TerrariumBox box, Player player, ItemStack stack, Vec3 aim) {
        if (!hasRoom(level, box)) return;
        TarantulaEntity tarantula = OWEntityRegistry.TARANTULA.get().create(level);
        if (tarantula == null) return;
        Vec3 point = floorPoint(level, box, aim);
        tarantula.moveTo(point.x, point.y, point.z, level.random.nextFloat() * 360f, 0f);
        tarantula.finalizeSpawn(level, level.getCurrentDifficultyAt(box.min()), MobSpawnType.SPAWN_EGG, null);
        if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) tarantula.setCustomName(stack.getHoverName());
        level.addFreshEntity(tarantula);
        tarantula.moveIntoTerrarium(box.min(), point);
        stack.consume(1, player);
    }

    private static void takeTarantula(ServerLevel level, TerrariumBox box, Player player, BlockHitResult hit) {
        TarantulaEntity tarantula = tarantulas(level, box).stream()
                .min(Comparator.comparingDouble(found -> found.distanceToSqr(hit.getLocation())))
                .orElse(null);
        if (tarantula == null) return;
        if (tarantula.isTame() && !tarantula.hasTribePermission(player, net.tiew.operationWild.team.OWTribePermission.CONTROL)) return;

        BlockPos outside = hit.getBlockPos().relative(hit.getDirection());
        Vec3 landing = Vec3.atBottomCenterOf(outside);
        tarantula.leaveTerrarium();
        tarantula.moveTo(landing.x, landing.y, landing.z, player.getYRot() + 180f, 0f);
        if (tarantula.isTame() && !tarantula.isBaby()) tarantula.climbOnto(player);
    }
}
