package net.tiew.operationWild.quests.story.temple;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.custom.TempleGates;
import net.tiew.operationWild.block.custom.TempleRuneSocketBlock;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.quests.story.temple.outside.TempleOutdoors;

final class OWTempleShortcut {

    private static final BlockPos PATH = new BlockPos(-22, -2, 0);
    private static final BlockPos BEYOND = new BlockPos(142, -19, 6);
    private static final BlockPos SANCTUM = new BlockPos(329, -41, -5);

    private OWTempleShortcut() {
    }

    static void take(OWTempleRun run, ServerPlayer player) {
        switch (run.stage()) {
            case REACH_TEMPLE -> run.sendTo(player, run.at(PATH), Direction.EAST);
            case INSPECT_DOOR -> run.advanceTo(player, OWTempleStage.FIND_CAMP);
            case FIND_CAMP, SLAY_TIGER -> run.outdoors().target().ifPresent(target -> run.sendTo(player, target, Direction.SOUTH));
            case MEET_COLLECTOR -> run.advanceTo(player, OWTempleStage.TRACK_TIGER);
            case TRACK_TIGER -> {
                run.value("clue", TempleOutdoors.CLUES);
                run.advanceTo(player, OWTempleStage.SLAY_TIGER);
            }
            case RETURN_TO_COLLECTOR -> run.outdoors().reward(player);
            case OPEN_DOOR -> answer(run, player);
            case CROSS_CORRIDOR -> run.sendTo(player, run.at(OWTempleRun.HALL), Direction.EAST);
            case LIGHT_TORCHES -> run.flame(Integer.numberOfTrailingZeros(~run.value("flames")));
            case ENTER_SANCTUM -> {
                TempleGates.shut(run.level(), run.at(OWTempleRun.FIFTH_DOOR), 4, 6).forEach(door -> TempleGates.raise(run.level(), door));
                run.sendTo(player, run.at(BEYOND), Direction.EAST);
            }
            case TAKE_TEAR -> run.sendTo(player, run.at(SANCTUM), Direction.EAST);
            case ESCAPE, ENDING -> OWExpeditionManager.finish(player);
        }
    }

    private static void answer(OWTempleRun run, ServerPlayer player) {
        if (!run.isReady()) return;
        run.sendTo(player, run.at(OWTempleRun.LANDING), Direction.EAST);
        for (BlockPos relative : OWTempleRun.SOCKETS) {
            BlockPos socket = run.at(relative);
            BlockState state = run.level().getBlockState(socket);
            if (!(state.getBlock() instanceof TempleRuneSocketBlock)) continue;
            run.level().setBlockAndUpdate(socket, state.setValue(TempleRuneSocketBlock.RUNE, state.getValue(TempleRuneSocketBlock.WANTS)));
            run.level().scheduleTick(socket, state.getBlock(), 10);
        }
    }
}
