package net.tiew.operationWild.quests.story.temple.outside;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.misc.CollectorEntity;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.quests.story.temple.build.TempleFrame;
import net.tiew.operationWild.quests.story.temple.build.TempleGround;
import net.tiew.operationWild.quests.story.temple.build.TempleMaterial;
import net.tiew.operationWild.quests.story.temple.build.TemplePlan;

import java.util.List;

public final class TempleCamp {

    public static final int REACH = 30;
    public static final int RADIUS = 19;
    private static final int VILLAGERS = 6;
    private static final String TAG = "ow_temple_camp";

    private TempleCamp() {
    }

    public static void build(TemplePlan plan, TempleGround ground) {
        for (int f = -REACH; f <= REACH; f++) {
            for (int r = -REACH; r <= REACH; r++) {
                double distance = Math.sqrt(f * f + r * r);
                double limit = Math.max(0.0, distance - RADIUS) * 0.7;
                int natural = ground.height(f, r);
                int wanted = (int) Math.round(Mth.clamp(natural, -limit, limit));
                if (distance <= RADIUS || wanted != natural) ground.shape(plan, f, r, wanted);
                if (distance <= RADIUS) soil(plan, f, r, distance);
            }
        }
        fire(plan);
        pavilion(plan);
        tent(plan, -11, -7, Blocks.GREEN_WOOL, Blocks.BROWN_WOOL);
        tent(plan, -3, -13, Blocks.BROWN_WOOL, Blocks.WHITE_WOOL);
        tent(plan, -11, 6, Blocks.WHITE_WOOL, Blocks.BROWN_WOOL);
        tent(plan, -3, 12, Blocks.BROWN_WOOL, Blocks.GREEN_WOOL);
        pen(plan);
        palisade(plan);
        stores(plan);
    }

    private static void soil(TemplePlan plan, int f, int r, double distance) {
        float patch = TempleMaterial.patch(f + 90, 1, r + 90, 4);
        if (distance < 6.0 || patch > 0.6F) plan.set(f, -1, r, TempleMaterial.chance(f, 1, r, 71) < 0.5F ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
        else if (patch < 0.2F) plan.set(f, -1, r, Blocks.PODZOL);
        if (distance > 9.0 && TempleMaterial.chance(f, 2, r, 72) < 0.1F) plan.set(f, 0, r, Blocks.SHORT_GRASS);
    }

    private static void fire(TemplePlan plan) {
        plan.set(0, -1, 0, Blocks.HAY_BLOCK);
        plan.set(0, 0, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
        BlockState log = Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState();
        Direction.Axis along = plan.frame().forward().getAxis();
        Direction.Axis across = plan.frame().right().getAxis();
        plan.fill(-3, 0, -1, -3, 0, 1, log.setValue(RotatedPillarBlock.AXIS, across));
        plan.fill(-1, 0, -3, 1, 0, -3, log.setValue(RotatedPillarBlock.AXIS, along));
        plan.fill(-1, 0, 3, 1, 0, 3, log.setValue(RotatedPillarBlock.AXIS, along));
        for (int[] stone : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) plan.set(stone[0], 0, stone[1], Blocks.COBBLESTONE_SLAB);
    }

    private static void pavilion(TemplePlan plan) {
        int f0 = 8;
        int f1 = 15;
        int half = 5;
        plan.fill(f0, -1, -half, f1, -1, half, Blocks.JUNGLE_PLANKS);
        for (int[] post : new int[][]{{f0, -half}, {f0, half}, {f1, -half}, {f1, half}, {f0, 0}, {f1, 0}}) {
            if (post[0] == f0 && post[1] == 0) continue;
            plan.fill(post[0], 0, post[1], post[0], 4, post[1], Blocks.STRIPPED_JUNGLE_LOG);
        }
        for (int step = 0; step <= half; step++) {
            for (int side = -1; side <= 1; side += 2) {
                int r = side * (half + 1 - step);
                int y = 4 + step / 2;
                for (int f = f0 - 1; f <= f1 + 1; f++) plan.set(f, y, r, canvas(f, r));
            }
        }
        plan.fill(f0 - 1, 7, 0, f1 + 1, 7, 0, Blocks.JUNGLE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, plan.frame().forward().getAxis()));
        plan.fill(f1, 0, -half + 1, f1, 3, half - 1, Blocks.JUNGLE_PLANKS);
        plan.fill(f0 + 1, 0, -2, f1 - 1, 0, 2, Blocks.BROWN_CARPET);
        plan.fill(f0 + 2, 0, -1, f1 - 2, 0, 1, Blocks.GREEN_CARPET);
        for (int r = -half + 1; r <= -3; r++) plan.set(f1 - 1, 0, r, Blocks.BARREL);
        plan.set(f1 - 1, 1, -4, Blocks.DECORATED_POT);
        plan.set(f1 - 1, 1, -3, Blocks.SKELETON_SKULL);
        plan.set(f1 - 1, 0, 3, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, plan.frame().back()));
        plan.set(f1 - 1, 0, 4, Blocks.BARREL);
        plan.set(f1 - 1, 1, 4, Blocks.DECORATED_POT);
        plan.set(f1 - 3, 0, 4, Blocks.CARTOGRAPHY_TABLE);
        plan.set(f1 - 4, 0, 4, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, plan.frame().left()));
        plan.set(f1 - 3, 0, -4, Blocks.BONE_BLOCK);
        plan.set(f1 - 3, 1, -4, Blocks.CHISELED_TUFF_BRICKS);
        plan.set(f1 - 5, 0, -4, Blocks.CHISELED_BOOKSHELF);
        for (int side = -1; side <= 1; side += 2) hanging(plan, f0, 3, side * (half - 1));
        hanging(plan, 12, 6, 0);
    }

    private static Block canvas(int f, int r) {
        float patch = TempleMaterial.patch(f + 300, 0, r + 300, 3);
        return patch > 0.66F ? Blocks.WHITE_WOOL : patch < 0.3F ? Blocks.GREEN_WOOL : Blocks.BROWN_WOOL;
    }

    private static void hanging(TemplePlan plan, int f, int y, int r) {
        plan.set(f, y, r, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    private static void tent(TemplePlan plan, int f, int r, Block outer, Block stripe) {
        for (int df = -2; df <= 2; df++) {
            Block wool = df == 0 ? stripe : outer;
            for (int step = 0; step < 3; step++) {
                plan.set(f + df, step, r - 3 + step, wool);
                plan.set(f + df, step, r + 3 - step, wool);
            }
            plan.set(f + df, 3, r, wool);
            for (int dr = -2; dr <= 2; dr++) {
                plan.set(f + df, -1, r + dr, Blocks.JUNGLE_PLANKS);
            }
        }
        int back = f < -6 ? -2 : 2;
        for (int y = 0; y < 3; y++) plan.fill(f + back, y, r - 2 + y, f + back, y, r + 2 - y, outer);
        plan.fill(f - 1, 0, r - 1, f + 1, 0, r + 1, Blocks.WHITE_CARPET);
        plan.set(f - Integer.signum(back), 0, r + 2, Blocks.LANTERN);
    }

    private static void pen(TemplePlan plan) {
        int f0 = 3;
        int f1 = 9;
        int r0 = 11;
        int r1 = 17;
        for (int f = f0; f <= f1; f++) {
            for (int r = r0; r <= r1; r++) {
                boolean edge = f == f0 || f == f1 || r == r0 || r == r1;
                boolean broken = r == r1 && f > 4 && f < 8;
                if (edge && !broken) plan.set(f, 0, r, fence(plan, f, r, f0, f1, r0, r1));
                else plan.set(f, -1, r, TempleMaterial.chance(f, 5, r, 73) < 0.5F ? Blocks.COARSE_DIRT : Blocks.HAY_BLOCK);
            }
        }
        plan.set(5, 0, 14, OWBlocks.ANIMAL_CARCASS.get());
        plan.set(7, 0, 13, Blocks.REDSTONE_WIRE);
        plan.set(6, 0, 15, Blocks.REDSTONE_WIRE);
        plan.set(6, 0, 18, Blocks.JUNGLE_SLAB);
        plan.set(f0, 0, 14, Blocks.JUNGLE_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, plan.frame().forward()));
    }

    private static BlockState fence(TemplePlan plan, int f, int r, int f0, int f1, int r0, int r1) {
        BlockState state = Blocks.JUNGLE_FENCE.defaultBlockState();
        boolean side = r == r0 || r == r1;
        boolean end = f == f0 || f == f1;
        if (side) {
            if (f < f1) state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(plan.frame().forward()), true);
            if (f > f0) state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(plan.frame().back()), true);
        }
        if (end) {
            if (r < r1) state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(plan.frame().right()), true);
            if (r > r0) state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(plan.frame().left()), true);
        }
        return state;
    }

    private static void palisade(TemplePlan plan) {
        for (int i = 0; i < 116; i++) {
            double angle = Math.PI * 2.0 * i / 116.0;
            int f = (int) Math.round(Math.cos(angle) * (RADIUS - 0.5));
            int r = (int) Math.round(Math.sin(angle) * (RADIUS - 0.5));
            if (Math.abs(r) < 4 && f < 0 || f > 2 && f < 10 && r > 12) continue;
            int height = 2 + TempleMaterial.hash(f, 3, r) % 3;
            plan.fill(f, 0, r, f, height - 1, r, i % 2 == 0 ? Blocks.JUNGLE_LOG : Blocks.STRIPPED_JUNGLE_LOG);
        }
        for (int side = -1; side <= 1; side += 2) {
            plan.fill(-RADIUS, 0, side * 4, -RADIUS, 5, side * 4, Blocks.JUNGLE_LOG);
            plan.set(-RADIUS, 6, side * 4, Blocks.LANTERN);
        }
        plan.fill(-RADIUS, 5, -3, -RADIUS, 5, 3, Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, plan.frame().right().getAxis()));
        plan.set(-RADIUS, 6, 0, Blocks.SKELETON_SKULL);
    }

    private static void stores(TemplePlan plan) {
        plan.set(3, 0, -9, Blocks.BARREL);
        plan.set(4, 0, -9, Blocks.BARREL);
        plan.set(3, 1, -9, Blocks.BARREL);
        plan.set(4, 0, -10, Blocks.HAY_BLOCK);
        plan.set(6, 0, -13, Blocks.CRAFTING_TABLE);
        plan.set(6, 0, -12, Blocks.SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, plan.frame().right()));
        plan.set(6, 0, -14, Blocks.CAULDRON);
        for (int[] post : new int[][]{{5, -6}, {5, 6}, {-6, -5}, {-6, 5}}) {
            plan.fill(post[0], 0, post[1], post[0], 2, post[1], Blocks.JUNGLE_FENCE);
            plan.set(post[0], 3, post[1], Blocks.LANTERN);
        }
        plan.set(7, 0, -9, Blocks.JUNGLE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, plan.frame().forward()));
    }

    public static BlockPos collectorSpot(TempleFrame frame) {
        return frame.at(9, 0, 0);
    }

    public static void populate(ServerLevel level, TempleFrame frame) {
        CollectorEntity collector = OWEntityRegistry.COLLECTOR.get().create(level);
        if (collector != null) {
            Vec3 spot = Vec3.atBottomCenterOf(collectorSpot(frame));
            float yaw = frame.back().toYRot();
            collector.moveTo(spot.x, spot.y + 0.07, spot.z, yaw, 0.0F);
            collector.setYHeadRot(yaw);
            collector.setYBodyRot(yaw);
            level.addFreshEntity(collector);
        }
        trophies(level, frame);
        int[][] spots = {{-4, 1}, {2, -5}, {-8, -4}, {4, 8}, {5, -11}, {-6, 9}};
        for (int i = 0; i < VILLAGERS; i++) {
            Villager villager = EntityType.VILLAGER.create(level);
            if (villager == null) continue;
            Vec3 spot = Vec3.atBottomCenterOf(frame.at(spots[i][0], 0, spots[i][1]));
            villager.moveTo(spot.x, spot.y, spot.z, level.random.nextFloat() * 360.0F, 0.0F);
            villager.setVillagerData(villager.getVillagerData().setType(VillagerType.JUNGLE));
            villager.setPersistenceRequired();
            villager.setInvulnerable(true);
            villager.addTag(TAG);
            level.addFreshEntity(villager);
        }
    }

    private static void trophies(ServerLevel level, TempleFrame frame) {
        List<Item> shown = List.of(OWItems.CROCODILE_SCALE.get(), OWItems.TUSK.get(), OWItems.MOOSE_ANTLER.get(), OWItems.PREDATOR_TOOTH.get(), OWItems.CONDOR_FEATHER.get());
        for (int i = 0; i < shown.size(); i++) {
            ItemFrame trophy = new ItemFrame(level, frame.at(14, 2, (i - 2) * 2), frame.back());
            trophy.setItem(new ItemStack(shown.get(i)), false);
            trophy.setInvulnerable(true);
            level.addFreshEntity(trophy);
        }
    }

    public static void keepTogether(ServerLevel level, TempleFrame frame) {
        Vec3 center = Vec3.atBottomCenterOf(frame.origin());
        for (Villager villager : level.getEntitiesOfClass(Villager.class, new AABB(frame.origin()).inflate(60.0), entity -> entity.getTags().contains(TAG))) {
            if (villager.distanceToSqr(center) > 15.0 * 15.0) villager.getNavigation().moveTo(center.x, center.y, center.z, 0.6);
        }
    }
}
