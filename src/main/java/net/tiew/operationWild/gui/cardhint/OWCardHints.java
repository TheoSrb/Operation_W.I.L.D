package net.tiew.operationWild.gui.cardhint;

import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.attacks.OWAttack;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;

import java.util.ArrayList;
import java.util.List;

public final class OWCardHints {

    @FunctionalInterface
    public interface Condition {
        boolean test(OWEntity entity, OWAttack attack, Player player);
    }

    private record Entry(int attackId, Condition condition, OWCardHint hint) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();

    static {
        register(OWAttacksHandler.PRIMAL_DIVE_ID, OWCardHint.blocking(OWCardHintIcon.WATER_DROP),
                (entity, attack, player) -> entity instanceof CrocodileEntity croc
                        && !croc.isInWaterForPrimalDive()
                        && !OWAttackLogic.isCrocTargeting
                        && OWAttackLogic.getCrocGrabActiveProgress(croc) <= 0f
                        && isReady(entity, attack));
        register(OWAttacksHandler.WHALE_SECONDARY_ID, OWCardHint.blocking(OWCardHintIcon.WATER_DROP),
                (entity, attack, player) -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale
                        && !whale.isInWater() && !whale.isSiphonActive() && isReady(entity, attack));
        register(OWAttacksHandler.SLOTH_MOSS_BALL_ID, OWCardHint.blocking(OWCardHintIcon.MOSS_TUFT),
                (entity, attack, player) -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity sloth
                        && sloth.isCarried() && !sloth.hasMossAmmo() && sloth.getMossThrowTimer() <= 0);
    }

    private OWCardHints() {}

    public static void register(int attackId, OWCardHint hint, Condition condition) {
        ENTRIES.add(new Entry(attackId, condition, hint));
    }

    public static OWCardHint find(OWEntity entity, OWAttack attack, Player player) {
        int id = attack.getId();
        for (Entry entry : ENTRIES) {
            if (entry.attackId() == id && entry.condition().test(entity, attack, player)) return entry.hint();
        }
        return null;
    }

    public static boolean isReady(OWEntity entity, OWAttack attack) {
        return attack.isUnlocked(entity)
                && OWAttackLogic.getCooldownProgress(entity.getId(), attack.getId()) <= 0f;
    }
}
