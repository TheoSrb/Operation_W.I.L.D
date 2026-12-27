package net.tiew.operationWild.event;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWPlacedBlocks;
import net.tiew.operationWild.core.OWTree;
import net.tiew.operationWild.item.custom.ChainsawItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class ChainsawFelling {

    public static final int MAX_FELLED_LOGS = 64;

    private static final float WOOD_SLOWDOWN = 2.5f;
    private static final float LOGS_PER_EXTRA_CUT = 6.0f;
    private static final float LONGEST_CUT = 5.0f;
    private static final int SCAN_LIFETIME = 20;

    private static final int SMALL_TREE = 20;
    private static final int GIANT_TREE = 30;
    private static final float LONGEST_FALL_TICKS = 40.0f;
    private static final int LEAF_DELAY = 6;
    private static final int LEAF_TICKS = 100;
    private static final float LEAF_SWEEP_TICKS = 30.0f;
    private static final float LOG_EXHAUSTION = 0.005f;

    private static final Map<Player, Scan> CLIENT_SCANS = new WeakHashMap<>();
    private static final Map<Player, Scan> SERVER_SCANS = new WeakHashMap<>();
    private static final List<Fall> FALLS = new ArrayList<>();
    private static boolean felling;

    private ChainsawFelling() {}

    private record Scan(BlockPos pos, long time, int logs) {}

    private static final class Fall {
        final ServerLevel level;
        final ServerPlayer player;
        final ItemStack saw;
        final BlockPos base;
        final BlockState cut;
        final List<BlockPos> logs;
        final List<BlockPos> leaves;
        int age;
        int next;
        int leafAge;
        int leafCursor;

        Fall(ServerLevel level, ServerPlayer player, ItemStack saw, BlockPos base, BlockState cut, List<BlockPos> logs, List<BlockPos> leaves) {
            this.level = level;
            this.player = player;
            this.saw = saw;
            this.base = base;
            this.cut = cut;
            this.logs = logs;
            this.leaves = leaves;
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (!(player.getMainHandItem().getItem() instanceof ChainsawItem) || !event.getState().is(BlockTags.MINEABLE_WITH_AXE)) return;
        event.setNewSpeed(event.getNewSpeed() / WOOD_SLOWDOWN);
        if (event.getPosition().isEmpty() || !event.getState().is(BlockTags.LOGS) || !fellsTrees(player)) return;
        int logs = countLogs(player, event.getPosition().get());
        if (logs > 1) event.setNewSpeed(event.getNewSpeed() / Mth.clamp(1.0f + logs / LOGS_PER_EXTRA_CUT, 1.0f, LONGEST_CUT));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (felling || !(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!event.getState().is(BlockTags.LOGS) || !fellsTrees(player)) return;

        BlockPos base = event.getPos().immutable();
        List<BlockPos> logs = new ArrayList<>(OWTree.logs(level, base, builtBlocks(level)));
        if (logs.size() < 2) return;
        logs.remove(base);
        logs.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparingDouble(pos -> pos.distSqr(base)));
        if (logs.size() >= MAX_FELLED_LOGS) logs.subList(MAX_FELLED_LOGS - 1, logs.size()).clear();
        List<BlockPos> felled = new ArrayList<>(logs);
        felled.add(base);
        List<BlockPos> leaves = OWTree.leaves(level, felled);
        Collections.shuffle(leaves);
        FALLS.add(new Fall(level, player, player.getMainHandItem(), base, event.getState(), logs, leaves));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!FALLS.isEmpty()) FALLS.removeIf(fall -> !tick(fall));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        FALLS.clear();
        SERVER_SCANS.clear();
    }

    private static boolean fellsTrees(Player player) {
        return player.getMainHandItem().getItem() instanceof ChainsawItem && !player.isShiftKeyDown();
    }

    private static int countLogs(Player player, BlockPos pos) {
        Level level = player.level();
        Map<Player, Scan> scans = level.isClientSide() ? CLIENT_SCANS : SERVER_SCANS;
        Scan scan = scans.get(player);
        long time = level.getGameTime();
        if (scan == null || !scan.pos().equals(pos) || Math.abs(time - scan.time()) >= SCAN_LIFETIME) {
            Predicate<BlockPos> excluded = level instanceof ServerLevel server ? builtBlocks(server) : log -> false;
            scan = new Scan(pos.immutable(), time, OWTree.logs(level, pos, excluded).size());
            scans.put(player, scan);
        }
        return scan.logs();
    }

    private static Predicate<BlockPos> builtBlocks(ServerLevel level) {
        OWPlacedBlocks placed = OWPlacedBlocks.get(level);
        return pos -> placed.placerOf(pos) != null;
    }

    private static boolean tick(Fall fall) {
        if (fall.next < fall.logs.size()) {
            if (fall.age++ == 0 && fall.level.getBlockState(fall.base) == fall.cut) return false;
            if (fall.saw.isEmpty() || fall.player.hasDisconnected()) return false;
            if (fall.logs.size() >= SMALL_TREE || fall.age % 2 == 0) dropLogs(fall);
            return true;
        }
        return dropLeaves(fall);
    }

    private static void dropLogs(Fall fall) {
        int count = Math.max(1, Mth.ceil(fall.logs.size() / LONGEST_FALL_TICKS));
        List<ItemStack> drops = new ArrayList<>();
        boolean heard = false;
        while (count > 0 && fall.next < fall.logs.size() && !fall.saw.isEmpty()) {
            BlockPos pos = fall.logs.get(fall.next++);
            BlockState state = fall.level.getBlockState(pos);
            if (!OWTree.isSameWood(fall.cut, state) || !breakLog(fall, pos, state, drops)) continue;
            count--;
            showBreak(fall.level, pos, state, !heard);
            heard = true;
        }
        for (ItemStack drop : drops) Block.popResource(fall.level, fall.base, drop);
        if (fall.next >= fall.logs.size() && fall.logs.size() + 1 >= GIANT_TREE) OWAdvancementAwards.grant(fall.player, OWAdvancements.TIMBER);
    }

    private static boolean breakLog(Fall fall, BlockPos pos, BlockState state, List<ItemStack> drops) {
        ServerPlayer player = fall.player;
        felling = true;
        try {
            if (CommonHooks.fireBlockBreak(fall.level, player.gameMode.getGameModeForPlayer(), player, pos, state).isCanceled()) return false;
        } finally {
            felling = false;
        }
        if (!player.hasInfiniteMaterials()) {
            for (ItemStack drop : Block.getDrops(state, fall.level, pos, null, player, fall.saw)) merge(drops, drop);
        }
        fall.level.removeBlock(pos, false);
        fall.level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
        player.causeFoodExhaustion(LOG_EXHAUSTION);
        fall.saw.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        return true;
    }

    private static void merge(List<ItemStack> drops, ItemStack drop) {
        for (ItemStack stack : drops) {
            if (!ItemStack.isSameItemSameComponents(stack, drop)) continue;
            int moved = Math.min(drop.getCount(), stack.getMaxStackSize() - stack.getCount());
            stack.grow(moved);
            drop.shrink(moved);
        }
        if (!drop.isEmpty()) drops.add(drop);
    }

    private static void showBreak(ServerLevel level, BlockPos pos, BlockState state, boolean audible) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                16, 0.3, 0.3, 0.3, 0.05);
        if (!audible) return;
        SoundType sound = state.getSoundType(level, pos, null);
        level.playSound(null, pos, sound.getBreakSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0f) / 2.0f, sound.getPitch() * 0.8f);
    }

    private static boolean dropLeaves(Fall fall) {
        if (fall.leaves.isEmpty() || ++fall.leafAge > LEAF_TICKS) return false;
        if (fall.leafAge < LEAF_DELAY) return true;
        int count = Math.min(fall.leaves.size(), Mth.ceil(fall.leaves.size() / LEAF_SWEEP_TICKS));
        for (int i = 0; i < count; i++) {
            BlockPos pos = fall.leaves.get(fall.leafCursor++ % fall.leaves.size());
            if (!fall.level.isLoaded(pos)) continue;
            BlockState state = fall.level.getBlockState(pos);
            if (state.is(BlockTags.LEAVES) && state.isRandomlyTicking()) state.randomTick(fall.level, pos, fall.level.random);
        }
        return true;
    }
}
