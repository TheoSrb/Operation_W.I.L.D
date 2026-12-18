package net.tiew.operationWild.entity.piste;

import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.attacks.OWPistePassives;

import java.util.HashMap;
import java.util.Map;

/**
 * Petit registre des attaques débloquables sur la Piste (paliers {@link OWPisteNode.Type#ATTACK}).
 * Défini simplement : chaque attaque = un nom, une description et une image (icône).
 */
public final class OWPisteAttacks {

    private OWPisteAttacks() {}

    public record AttackDef(String nameKey, String descKey, ResourceLocation icon) {}

    private static final Map<Integer, AttackDef> BY_ID = new HashMap<>();

    static {
        register(0, "piste.attack.0.name", "piste.attack.0.desc", "textures/misc/attacks/tiger_passive_misc_0.png");
        register(1, "piste.attack.1.name", "piste.attack.1.desc", "textures/misc/attacks/tiger_passive_misc_1.png");
        register(2, "piste.attack.2.name", "piste.attack.2.desc", "textures/misc/attacks/red_panda_upgrading_skill_0.png");
        register(3, "piste.attack.3.name", "piste.attack.3.desc", "textures/misc/attacks/red_panda_upgrading_skill_1.png");
        register(4, "piste.attack.4.name", "piste.attack.4.desc", "textures/misc/attacks/peacock_upgrading_skill_0.png");
        register(5, "piste.attack.5.name", "piste.attack.5.desc", "textures/misc/attacks/peacock_upgrading_skill_1.png");
        register(6, "piste.attack.6.name", "piste.attack.6.desc", "textures/misc/attacks/peacock_upgrading_skill_1.png");
        register(7, "piste.attack.7.name", "piste.attack.7.desc", "textures/misc/attacks/chameleon_upgrading_skill_1.png");
        register(8, "piste.attack.8.name", "piste.attack.8.desc", "textures/misc/attacks/condor_upgrading_skill_0.png");
        register(9, "piste.attack.9.name", "piste.attack.9.desc", "textures/misc/attacks/condor_upgrading_skill_1.png");
        register(10, "piste.attack.10.name", "piste.attack.10.desc", "textures/misc/attacks/tarantula_upgrading_skill_0.png");
        register(11, "piste.attack.11.name", "piste.attack.11.desc", "textures/misc/attacks/tarantula_upgrading_skill_1.png");
        register(12, "piste.attack.12.name", "piste.attack.12.desc", "textures/misc/attacks/giraffe_upgrading_skill_0.png");
        register(13, "piste.attack.13.name", "piste.attack.13.desc", "textures/misc/attacks/giraffe_upgrading_skill_1.png");
        register(14, "piste.attack.14.name", "piste.attack.14.desc", "textures/misc/attacks/vulture_upgrading_skill_0.png");
        register(15, "piste.attack.15.name", "piste.attack.15.desc", "textures/misc/attacks/vulture_upgrading_skill_1.png");
        register(16, "piste.attack.16.name", "piste.attack.16.desc", "textures/misc/attacks/peacock_upgrading_skill_1.png");
        register(17, "piste.attack.17.name", "piste.attack.17.desc", "textures/misc/attacks/condor_upgrading_skill_1.png");
        register(18, "piste.attack.18.name", "piste.attack.18.desc", "textures/misc/attacks/mole_upgrading_skill_0.png");
        register(19, "piste.attack.19.name", "piste.attack.19.desc", "textures/misc/attacks/mole_upgrading_skill_1.png");
        register(20, "piste.attack.20.name", "piste.attack.20.desc", "textures/misc/attacks/jellyfish_upgrading_skill_0.png");
        register(21, "piste.attack.21.name", "piste.attack.21.desc", "textures/misc/attacks/jellyfish_upgrading_skill_1.png");
        register(22, "piste.attack.22.name", "piste.attack.22.desc", "textures/misc/attacks/whale_upgrading_skill_0.png");
        register(23, "piste.attack.23.name", "piste.attack.23.desc", "textures/misc/attacks/toucan_upgrading_skill_0.png");
        register(24, "piste.attack.24.name", "piste.attack.24.desc", "textures/misc/attacks/toucan_upgrading_skill_1.png");
        register(25, "piste.attack.25.name", "piste.attack.25.desc", "textures/misc/attacks/fennec_upgrading_skill_0.png");
        register(26, "piste.attack.26.name", "piste.attack.26.desc", "textures/misc/attacks/fennec_upgrading_skill_1.png");
        register(27, "piste.attack.27.name", "piste.attack.27.desc", "textures/misc/attacks/cassowary_upgrading_skill_0.png");
        register(28, "piste.attack.28.name", "piste.attack.28.desc", "textures/misc/attacks/cassowary_upgrading_skill_1.png");
    }

    private static void register(int id, String nameKey, String descKey, String iconPath) {
        BY_ID.put(id, new AttackDef(nameKey, descKey,
                ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, iconPath)));
    }

    public static AttackDef get(int id) { return BY_ID.get(id); }

    public static boolean isSelectable(int id) {
        return id != OWPistePassives.VULTURE_PENDING;
    }
}
