package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.entity.misc.MantaVortexEntity;

public final class OWMantaClient {

    private OWMantaClient() {
    }

    public static void startVortexSound(MantaVortexEntity vortex) {
        Minecraft.getInstance().getSoundManager().play(new OWMantaVortexSound(vortex));
    }

    public static void carryLocal(MantaVortexEntity vortex) {
        Player player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) return;
        Entity root = player.getRootVehicle();
        if (root == player) vortex.carryLocal(player, false);
        else if (root.getControllingPassenger() == player) vortex.carryLocal(root, true);
    }
}
