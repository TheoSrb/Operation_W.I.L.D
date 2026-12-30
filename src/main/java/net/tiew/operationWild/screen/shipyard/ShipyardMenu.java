package net.tiew.operationWild.screen.shipyard;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.screen.OWMenuRegister;

public class ShipyardMenu extends AbstractContainerMenu {

    private static final int SEARCH_RADIUS = 10;
    private static final int SEARCH_DEPTH = 8;
    private static final int WATER_CHECK_INTERVAL = 20;

    public static final int INVENTORY_X = 48;
    public static final int INVENTORY_Y = 154;
    public static final int HOTBAR_Y = 212;

    private final ContainerLevelAccess access;
    private final DataSlot waterMask = DataSlot.standalone();
    private final DataSlot unlockedMask = DataSlot.standalone();
    private final Player owner;
    private int ticksToWaterCheck;

    public ShipyardMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public ShipyardMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(OWMenuRegister.SHIPYARD_MENU.get(), containerId);
        this.access = access;
        this.owner = inventory.player;
        for (int slot = 0; slot < 27; slot++) {
            this.addSlot(new Slot(inventory, slot + 9, INVENTORY_X + slot % 9 * 18, INVENTORY_Y + slot / 9 * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            this.addSlot(new Slot(inventory, slot, INVENTORY_X + slot * 18, HOTBAR_Y));
        }
        this.addDataSlot(waterMask);
        this.addDataSlot(unlockedMask);
        unlockedMask.set(1 << ShipyardRecipe.SEABUG.ordinal());
        checkState();
    }

    public boolean hasWaterFor(ShipyardRecipe recipe) {
        return (waterMask.get() & 1 << recipe.ordinal()) != 0;
    }

    public boolean isUnlocked(ShipyardRecipe recipe) {
        return (unlockedMask.get() & 1 << recipe.ordinal()) != 0;
    }

    private static boolean hasUnlocked(Level level, Player player, ShipyardRecipe recipe) {
        if (recipe == ShipyardRecipe.SEABUG || player.isCreative()) return true;
        return level.getServer() != null && OWManuscriptLedger.get(level.getServer()).hasPlan(player.getUUID(), recipe.type());
    }

    private void checkState() {
        access.execute((level, pos) -> {
            int unlocked = 0;
            for (ShipyardRecipe recipe : ShipyardRecipe.values()) {
                if (hasUnlocked(level, owner, recipe)) unlocked |= 1 << recipe.ordinal();
            }
            unlockedMask.set(unlocked);
            int mask = 0;
            for (ShipyardRecipe recipe : ShipyardRecipe.values()) {
                if (findSpawn(level, pos, recipe.type()) != null) mask |= 1 << recipe.ordinal();
            }
            waterMask.set(mask);
        });
    }

    @Override
    public void broadcastChanges() {
        if (++ticksToWaterCheck >= WATER_CHECK_INTERVAL) {
            ticksToWaterCheck = 0;
            checkState();
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id >= ShipyardRecipe.values().length) return false;
        ShipyardRecipe recipe = ShipyardRecipe.values()[id];
        if (!player.isCreative() && !recipe.isAffordable(player.getInventory())) return false;
        return access.evaluate((level, pos) -> build(level, pos, player, recipe), false);
    }

    private boolean build(Level level, BlockPos pos, Player player, ShipyardRecipe recipe) {
        if (!(level instanceof ServerLevel serverLevel) || !hasUnlocked(level, player, recipe)) return false;
        EntityType<? extends Submarine> type = recipe.type();
        Vec3 spawn = findSpawn(level, pos, type);
        if (spawn == null) {
            player.displayClientMessage(Component.translatable("shipyard.noWater").withColor(0xFF5555), true);
            return false;
        }
        Submarine submarine = type.create(level);
        if (submarine == null) return false;
        float yaw = player.getYRot();
        submarine.moveTo(spawn.x, spawn.y, spawn.z, yaw, 0.0f);
        submarine.setYBodyRot(yaw);
        submarine.setYHeadRot(yaw);
        submarine.setOwnerUUID(player.getUUID());
        submarine.setSaddle(true);
        submarine.startAssembly();
        level.addFreshEntity(submarine);
        if (!player.isCreative()) recipe.consume(player.getInventory());

        serverLevel.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0f, 0.8f);
        serverLevel.playSound(null, submarine.blockPosition(), SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS, 1.5f, 1.0f);
        AABB box = submarine.getBoundingBox();
        serverLevel.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, spawn.x, box.getCenter().y, spawn.z, 120,
                box.getXsize() * 0.4, box.getYsize() * 0.4, box.getZsize() * 0.4, 0.1);
        serverLevel.sendParticles(ParticleTypes.SPLASH, spawn.x, box.maxY, spawn.z, 80, box.getXsize() * 0.5, 0.2, box.getZsize() * 0.5, 0.2);

        if (player instanceof ServerPlayer serverPlayer) {
            AdvancementHolder advancement = serverLevel.getServer().getAdvancements()
                    .get(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "captain"));
            if (advancement != null) serverPlayer.getAdvancements().award(advancement, "impossible");
        }
        player.closeContainer();
        return true;
    }

    private static Vec3 findSpawn(Level level, BlockPos origin, EntityType<? extends Submarine> type) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int nearest = (int) Math.ceil(type.getWidth() * 0.5f) + 1;
        for (int distance = nearest; distance <= SEARCH_RADIUS; distance++) {
            for (int drop = 0; drop <= SEARCH_DEPTH; drop++) {
                for (int dx = -distance; dx <= distance; dx++) {
                    for (int dz = -distance; dz <= distance; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) continue;
                        cursor.setWithOffset(origin, dx, 1 - drop, dz);
                        if (!level.getFluidState(cursor).is(Fluids.WATER)) continue;
                        double x = cursor.getX() + 0.5;
                        double y = cursor.getY();
                        double z = cursor.getZ() + 0.5;
                        AABB box = type.getSpawnAABB(x, y, z);
                        if (level.noCollision(box) && level.containsAnyLiquid(box)) return new Vec3(x, y, z);
                    }
                }
            }
        }
        return null;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index < 27 ? this.moveItemStackTo(stack, 27, this.slots.size(), false) : this.moveItemStackTo(stack, 0, 27, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(access, player, OWBlocks.SUBMARINE_SHIPYARD.get());
    }
}
