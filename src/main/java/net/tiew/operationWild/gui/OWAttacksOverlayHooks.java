package net.tiew.operationWild.gui;

import net.minecraft.client.Minecraft;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.attacks.OWAttack;
import net.tiew.operationWild.entity.attacks.OWAttackIds;

public final class OWAttacksOverlayHooks {

    private OWAttacksOverlayHooks() {}

    public static boolean isBlocked(OWEntity entity, OWAttack attack) {
        if (attack.getId() == OWAttackIds.KOMODO_ULTIMATE && entity instanceof KomodoDragonEntity komodo) {
            return attack.isUnlocked(entity) && !komodo.isErupting() && !komodo.canStartEruption();
        }
        if (attack.getId() == OWAttackIds.WHALE_ULTIMATE && entity instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale) {
            return !whale.isInWater();
        }
        if (entity instanceof OarfishEntity oarfish) {
            if (attack.getId() == OWAttackIds.OARFISH_SECONDARY) return !oarfish.isCoiling() && oarfish.getCoilCooldown() <= 0 && !oarfish.isInWater();
            if (attack.getId() == OWAttackIds.OARFISH_ULTIMATE) {
                return attack.isUnlocked(entity) && !oarfish.isTsunamiActive() && (!oarfish.isInWater() || oarfish.isCoiling());
            }
        }
        return false;
    }

    public static boolean overrides(OWEntity entity, OWAttack attack) {
        return (attack.getId() == OWAttackIds.KOMODO_SECONDARY_2 && entity instanceof KomodoDragonEntity)
                || (attack.getId() == OWAttackIds.OARFISH_SECONDARY && entity instanceof OarfishEntity);
    }

    public static float fill(OWEntity entity, OWAttack attack, float fill) {
        if (attack.getId() == OWAttackIds.KOMODO_SECONDARY_2) return 1f;
        if (attack.getId() == OWAttackIds.OARFISH_SECONDARY && entity instanceof OarfishEntity oarfish) {
            if (oarfish.isCoiling()) return oarfish.coilHoldProgress();
            int cooldown = oarfish.getCoilCooldown();
            return cooldown > 0 ? 1f - (float) cooldown / OWAttacksConstants.Oarfish.COIL_COOLDOWN_TICKS : 1f;
        }
        return fill;
    }

    public static boolean glowing(OWEntity entity, OWAttack attack, boolean glowing) {
        if (attack.getId() == OWAttackIds.KOMODO_SECONDARY_2 && entity instanceof KomodoDragonEntity komodo) return komodo.hasGazeLock();
        if (attack.getId() == OWAttackIds.OARFISH_SECONDARY && entity instanceof OarfishEntity oarfish) {
            if (oarfish.isCoiling()) return true;
            if (oarfish.getCoilCooldown() > 0 || Minecraft.getInstance().player == null) return false;
            net.minecraft.world.entity.LivingEntity aimed = oarfish.pickCoilTarget(Minecraft.getInstance().player);
            return aimed != null && oarfish.coilBlockReason(aimed) == null;
        }
        return glowing;
    }
}
