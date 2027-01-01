package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.tiew.operationWild.OperationWild;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleIdolVoice {

    private static final int BEHIND = 8;
    private static final int AHEAD = 6;
    private static final int HALF_WIDTH = 28;
    private static final int HEIGHT = 38;
    private static final int SYLLABLE_TICKS = 5;
    private static final int VOWEL_TICKS = 3;
    private static final int FADE_TICKS = 4;
    private static final int SAFETY_TICKS = 10;
    private static final List<Speech> SPEECHES = new ArrayList<>();

    private TempleIdolVoice() {
    }

    static void speak(ServerLevel level, Vec3 lips, Direction out, double seconds) {
        BlockPos mouth = BlockPos.containing(lips);
        SPEECHES.removeIf(speech -> speech.level == level && speech.mouth.equals(mouth));
        List<BlockPos> grooves = new ArrayList<>();
        Direction side = out.getClockWise();
        for (BlockPos pos : BlockPos.betweenClosed(mouth.relative(out, -BEHIND).relative(side, -HALF_WIDTH), mouth.relative(out, AHEAD).relative(side, HALF_WIDTH).above(HEIGHT))) {
            if (level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof TempleIdolBlock) grooves.add(pos.immutable());
        }
        if (grooves.isEmpty()) return;
        int length = (int) Math.round(seconds * 20.0);
        grooves.forEach(pos -> level.scheduleTick(pos, level.getBlockState(pos).getBlock(), length + SAFETY_TICKS));
        SPEECHES.add(new Speech(level, mouth, grooves, length));
    }

    static boolean speaks(ServerLevel level) {
        return SPEECHES.stream().anyMatch(speech -> speech.level == level);
    }

    static void glow(ServerLevel level, BlockPos pos, int power) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof TempleIdolBlock && state.getValue(TempleIdolBlock.POWER) != power) level.setBlock(pos, state.setValue(TempleIdolBlock.POWER, power), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (SPEECHES.isEmpty()) return;
        Iterator<Speech> speeches = SPEECHES.iterator();
        while (speeches.hasNext()) {
            Speech speech = speeches.next();
            if (speech.level == event.getLevel() && speech.tick()) speeches.remove();
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SPEECHES.forEach(speech -> speech.show(0));
        SPEECHES.clear();
    }

    private static final class Speech {

        private final ServerLevel level;
        private final BlockPos mouth;
        private final List<BlockPos> grooves;
        private final int length;
        private int age;
        private int shown;
        private int stress = TempleIdolBlock.BRIGHTEST;

        private Speech(ServerLevel level, BlockPos mouth, List<BlockPos> grooves, int length) {
            this.level = level;
            this.mouth = mouth;
            this.grooves = grooves;
            this.length = length;
        }

        private boolean tick() {
            int beat = age % SYLLABLE_TICKS;
            if (beat == 0) stress = age == 0 || level.random.nextInt(3) > 0 ? TempleIdolBlock.BRIGHTEST : TempleIdolBlock.BRIGHTEST - 1;
            boolean over = age >= length;
            show(over ? 0 : age >= length - FADE_TICKS ? 1 : beat < VOWEL_TICKS ? stress : stress - 1 - level.random.nextInt(2));
            age++;
            return over;
        }

        private void show(int power) {
            int next = Math.clamp(power, 0, TempleIdolBlock.BRIGHTEST);
            if (next == shown) return;
            shown = next;
            grooves.forEach(pos -> glow(level, pos, next));
        }
    }
}
