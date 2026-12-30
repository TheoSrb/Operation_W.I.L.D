package net.tiew.operationWild.block.terrarium;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity;
import org.jetbrains.annotations.Nullable;

public final class TarantulaTerrariumLife {

    private static final double WALK_SPEED = 0.035;
    private static final double CLIMB_SPEED = 0.028;
    private static final float TURN_STEP = 14f;
    private static final int CLIMB_CHANCE = 4;
    private static final int PAUSE_MIN = 20;
    private static final int PAUSE_SPREAD = 110;

    private Vec3 target;
    private Direction wall;
    private double climbHeight;
    private boolean descending;
    private int pause;

    public void reset() {
        target = null;
        wall = null;
        descending = false;
        pause = PAUSE_MIN;
    }

    public @Nullable Direction tick(TarantulaEntity tarantula, TerrariumBox box) {
        RandomSource random = tarantula.getRandom();
        double half = tarantula.getBbWidth() * 0.5 + TerrariumBox.GLASS + 0.001;
        double minX = box.min().getX() + half;
        double maxX = box.max().getX() + 1 - half;
        double minZ = box.min().getZ() + half;
        double maxZ = box.max().getZ() + 1 - half;
        double floor = floorHeight(tarantula, box);
        double ceiling = box.max().getY() + 1 - TerrariumBox.GLASS - tarantula.getBbHeight() - 0.02;

        Vec3 position = tarantula.position();
        double x = Mth.clamp(position.x, minX, maxX);
        double z = Mth.clamp(position.z, minZ, maxZ);
        double y = Mth.clamp(position.y, floor, ceiling);

        if (wall != null && target == null) {
            if (pause > 0) {
                pause--;
            } else {
                double goal = descending ? floor : climbHeight;
                y = Mth.approach((float) y, (float) goal, (float) CLIMB_SPEED);
                if (Math.abs(y - goal) < 0.002) {
                    if (descending) {
                        wall = null;
                        descending = false;
                    } else {
                        descending = true;
                    }
                    pause = PAUSE_MIN + random.nextInt(PAUSE_SPREAD);
                }
            }
            face(tarantula, wall == null ? tarantula.getYRot() : wall.toYRot());
            tarantula.setPos(x, y, z);
            return wall != null && y > floor + 0.01 ? wall : null;
        }

        y = Math.max(floor, y - 0.08);
        if (pause > 0) {
            pause--;
        } else if (target == null) {
            target = pickTarget(random, minX, maxX, minZ, maxZ, floor);
            if (ceiling - floor > 0.15 && random.nextInt(CLIMB_CHANCE) == 0) {
                wall = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                climbHeight = floor + 0.15 + random.nextDouble() * (ceiling - floor - 0.15);
                target = switch (wall) {
                    case NORTH -> new Vec3(target.x, floor, minZ);
                    case SOUTH -> new Vec3(target.x, floor, maxZ);
                    case WEST -> new Vec3(minX, floor, target.z);
                    default -> new Vec3(maxX, floor, target.z);
                };
            }
        } else {
            double dx = Mth.clamp(target.x, minX, maxX) - x;
            double dz = Mth.clamp(target.z, minZ, maxZ) - z;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance <= WALK_SPEED) {
                x += dx;
                z += dz;
                target = null;
                if (wall == null) pause = PAUSE_MIN + random.nextInt(PAUSE_SPREAD);
                else pause = 6;
            } else {
                float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
                face(tarantula, yaw);
                if (Math.abs(Mth.wrapDegrees(yaw - tarantula.getYRot())) < 40f) {
                    x += dx / distance * WALK_SPEED;
                    z += dz / distance * WALK_SPEED;
                }
            }
        }
        tarantula.setPos(x, y, z);
        return null;
    }

    public boolean isDescending() {
        return descending;
    }

    private static Vec3 pickTarget(RandomSource random, double minX, double maxX, double minZ, double maxZ, double floor) {
        return new Vec3(Mth.lerp(random.nextDouble(), minX, maxX), floor, Mth.lerp(random.nextDouble(), minZ, maxZ));
    }

    private static double floorHeight(TarantulaEntity tarantula, TerrariumBox box) {
        BlockPos pos = BlockPos.containing(tarantula.getX(), box.min().getY(), tarantula.getZ());
        boolean soil = tarantula.level().getBlockEntity(pos) instanceof TerrariumBlockEntity cell && !cell.substrate().isEmpty();
        return box.min().getY() + (soil ? TerrariumBox.SUBSTRATE_TOP : TerrariumBox.BASE);
    }

    private static void face(TarantulaEntity tarantula, float yaw) {
        float turned = Mth.approachDegrees(tarantula.getYRot(), yaw, TURN_STEP);
        tarantula.setYRot(turned);
        tarantula.yBodyRot = turned;
        tarantula.setYHeadRot(turned);
    }
}
