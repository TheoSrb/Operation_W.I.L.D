package net.tiew.operationWild.entity.goals.global;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class OWRoamSwimGoal extends RandomStrollGoal {

    private static final int ATTEMPTS = 8;

    private final int range;
    private final int verticalRange;

    public OWRoamSwimGoal(PathfinderMob mob, double speed, int interval, int range, int verticalRange) {
        super(mob, speed, interval, false);
        this.range = range;
        this.verticalRange = verticalRange;
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        Vec3 fallback = null;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            Vec3 spot = BehaviorUtils.getRandomSwimmablePos(this.mob, this.range, this.verticalRange);
            if (spot == null || !isWater(spot, 0)) continue;
            if (isWater(spot, Mth.ceil(this.mob.getBbHeight()) + 1)) return spot;
            fallback = spot;
        }
        return fallback;
    }

    private boolean isWater(Vec3 spot, int above) {
        return this.mob.level().getFluidState(BlockPos.containing(spot).above(above)).is(FluidTags.WATER);
    }
}
