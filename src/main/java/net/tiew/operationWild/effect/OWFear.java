package net.tiew.operationWild.effect;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

public final class OWFear {

    private static final int AWAY_ATTEMPTS = 4;
    private static final Map<Mob, Scare> SCARES = new WeakHashMap<>();

    private OWFear() {}

    public static boolean scareAway(Mob mob, Vec3 source, int ticks) {
        if (!mob.addEffect(new MobEffectInstance(OWEffects.FEAR_EFFECT.getDelegate(), ticks, 0, false, false))) return false;
        SCARES.put(mob, new Scare(source, mob.level().getGameTime() + ticks));
        mob.setTarget(null);
        mob.getNavigation().stop();
        return true;
    }

    @Nullable
    public static Vec3 fleeDestination(PathfinderMob mob, int range, int vertical) {
        Scare scare = SCARES.get(mob);
        if (scare != null && mob.level().getGameTime() > scare.until()) {
            SCARES.remove(mob);
            scare = null;
        }
        if (scare != null) {
            for (int i = 0; i < AWAY_ATTEMPTS; i++) {
                Vec3 away = DefaultRandomPos.getPosAway(mob, range, vertical, scare.source());
                if (away != null) return away;
            }
        }
        return DefaultRandomPos.getPos(mob, range, vertical);
    }

    private record Scare(Vec3 source, long until) {}
}
