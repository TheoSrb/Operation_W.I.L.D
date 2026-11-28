package net.tiew.operationWild.entity.platform;

import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.tiew.operationWild.OperationWild;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWPlatformClock {

    private static final Map<Level, long[]> CLIENT_TICKS = new WeakHashMap<>();
    private static final Map<Level, long[]> SERVER_TICKS = new WeakHashMap<>();

    private OWPlatformClock() {
    }

    private static Map<Level, long[]> side(Level level) {
        return level.isClientSide() ? CLIENT_TICKS : SERVER_TICKS;
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Pre event) {
        side(event.getLevel()).computeIfAbsent(event.getLevel(), level -> new long[1])[0]++;
    }

    public static long now(Level level) {
        long[] ticks = side(level).get(level);
        return ticks == null ? 0L : ticks[0];
    }
}
