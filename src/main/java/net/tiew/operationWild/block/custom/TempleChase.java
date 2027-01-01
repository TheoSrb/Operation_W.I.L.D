package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.tiew.operationWild.OperationWild;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleChase {

    private static final int REACH_ACROSS = 72;
    private static final int REACH_HIGH = 14;
    private static final int FIRST_GATE_TICKS = 34;
    private static final int GATE_TICKS = 62;
    private static final int REST_TICKS = 120;
    private static final double RUN_WIDTH = 4.0;

    private static final List<Chase> CHASES = new ArrayList<>();

    private TempleChase() {
    }

    private static final class Chase {
        private final ServerLevel level;
        private final BlockPos snare;
        private final List<BlockPos> gates;
        private int age;

        private Chase(ServerLevel level, BlockPos snare, List<BlockPos> gates) {
            this.level = level;
            this.snare = snare;
            this.gates = gates;
        }

        private boolean tick() {
            int next = age - FIRST_GATE_TICKS;
            if (next >= 0 && next % GATE_TICKS == 0 && next / GATE_TICKS < gates.size()) {
                BlockPos gate = gates.get(next / GATE_TICKS);
                TempleGates.lower(level, gate);
                level.playSound(null, gate, SoundEvents.WARDEN_DIG, SoundSource.BLOCKS, 3.0F, 0.5F);
            }
            age++;
            if (age < FIRST_GATE_TICKS + gates.size() * GATE_TICKS + REST_TICKS || age % 20 != 0 || someoneRuns()) return false;
            reset();
            return true;
        }

        private boolean someoneRuns() {
            BlockPos last = gates.get(gates.size() - 1);
            AABB run = AABB.encapsulatingFullBlocks(gates.get(0), last).inflate(0.0, 1.0, RUN_WIDTH);
            return level.players().stream().anyMatch(player -> TempleGates.plays(player) && run.contains(player.position()));
        }

        private void reset() {
            gates.forEach(gate -> TempleGates.raise(level, gate));
            TempleSnareBlock.press(level, snare, false);
        }
    }

    static void abort(ServerLevel level, BlockPos around) {
        for (Iterator<Chase> chases = CHASES.iterator(); chases.hasNext(); ) {
            Chase chase = chases.next();
            if (chase.level != level || !chase.snare.closerThan(around, REACH_ACROSS * 2)) continue;
            chase.reset();
            chases.remove();
        }
    }

    static void start(ServerLevel level, BlockPos snare) {
        if (CHASES.stream().anyMatch(chase -> chase.level == level && chase.snare.closerThan(snare, REACH_ACROSS))) return;
        List<BlockPos> gates = TempleGates.raised(level, snare, REACH_ACROSS, REACH_HIGH);
        gates.removeIf(gate -> Math.abs(gate.getZ() - snare.getZ()) > RUN_WIDTH && Math.abs(gate.getX() - snare.getX()) > RUN_WIDTH);
        if (gates.isEmpty()) return;
        TempleSnareBlock.press(level, snare, true);
        level.playSound(null, snare, SoundEvents.RAID_HORN.value(), SoundSource.BLOCKS, 10.0F, 0.5F);
        level.playSound(null, snare, SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, SoundSource.BLOCKS, 1.0F, 0.5F);
        CHASES.add(new Chase(level, snare, gates));
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (CHASES.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        for (Iterator<Chase> chases = CHASES.iterator(); chases.hasNext(); ) {
            Chase chase = chases.next();
            if (chase.level == level && chase.tick()) chases.remove();
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        CHASES.forEach(Chase::reset);
        CHASES.clear();
    }
}
