package net.tiew.operationWild.note;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;

import java.util.Collection;
import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWPickedNotes {

    private static volatile Set<String> mine = Set.of();

    private OWPickedNotes() {
    }

    public static void receive(Collection<String> notes) {
        mine = Set.copyOf(notes);
    }

    static boolean hides(Player player, String note) {
        if (player.isCreative()) return false;
        if (OWNotes.get(note) == null) return true;
        if (player.level().isClientSide) return mine.contains(note);
        return player.getServer() != null && OWManuscriptLedger.get(player.getServer()).hasPickedNote(player.getUUID(), note);
    }

    static boolean pick(ServerPlayer player, String note) {
        return player.isCreative() || OWNotes.get(note) != null && OWManuscriptLedger.get(player.server).pickNote(player, note);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) OWManuscriptLedger.get(player.server).syncPickedNotes(player);
    }
}
