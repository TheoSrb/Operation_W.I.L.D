package net.tiew.operationWild.entity.misc;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class MoleMining {

    private static final float BASE_BONUS = 1.5f;
    private static final float MAX_BONUS = 2.0f;

    private MoleMining() {
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!event.getState().is(BlockTags.MINEABLE_WITH_SHOVEL) && !event.getState().is(OWTags.Blocks.MOLE_DIGGABLE)) return;
        MoleEntity mole = carriedMole(event.getEntity());
        if (mole == null) return;
        float bonus = Math.min(MAX_BONUS, BASE_BONUS + mole.getLevel() / 100f);
        event.setNewSpeed(event.getNewSpeed() * bonus);
    }

    private static MoleEntity carriedMole(Player player) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof MoleEntity mole && mole.isTame() && !mole.isClimbing()) return mole;
        }
        return null;
    }
}
