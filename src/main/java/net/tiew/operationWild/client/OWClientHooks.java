package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.component.SoulData;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.event.ClientEvents;
import net.tiew.operationWild.screen.entity.OWTeamsInterface;
import net.tiew.operationWild.screen.resurrection.ResurrectionAmuletScreen;

/**
 * Actions purement client déclenchées depuis du code commun (items, entités). Regrouper ici les
 * références aux classes client (Screen, Minecraft…) évite de les référencer directement dans une
 * classe commune : sinon la vérification du bytecode de cette classe force le chargement d'une
 * classe client et fait planter le serveur dédié (RuntimeDistCleaner).
 *
 * <p>Appeler ces méthodes uniquement derrière un garde de côté (ex. {@code level.isClientSide}) :
 * la résolution de l'appel est paresseuse, donc {@code OWClientHooks} n'est jamais chargé sur le
 * serveur tant que la méthode n'est pas exécutée.</p>
 */
@OnlyIn(Dist.CLIENT)
public final class OWClientHooks {

    private OWClientHooks() {}

    public static void playCinematic(net.tiew.operationWild.networking.packets.to_client.PlayCinematicPacket packet) {
        net.tiew.operationWild.client.cinematic.OWCinematicPlayer.request(packet);
    }

    public static void stopCinematic() {
        net.tiew.operationWild.client.cinematic.OWCinematicPlayer.stop();
    }

    /**
     * La touche de saut est-elle tenue ? Lue sur les options plutôt que sur {@code LivingEntity#jumping},
     * qui est protégé et donc hors de portée depuis la monture — c'est le cavalier qu'on interroge,
     * pas soi-même. Même source que le pilotage du submersible.
     */
    public static void openWhaleChart(net.tiew.operationWild.networking.packets.to_client.WhaleChartPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(packet.whaleId()) instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale)) return;
        net.tiew.operationWild.entity.misc.WhaleVoyageChart chart = net.tiew.operationWild.entity.misc.WhaleChartCache.accept(packet);
        if (chart == null) return;
        if (mc.screen instanceof net.tiew.operationWild.gui.WhaleVoyageScreen open && open.whale() == whale) {
            open.refresh(packet, chart);
            return;
        }
        if (mc.screen != null || packet.update()) return;
        mc.setScreen(new net.tiew.operationWild.gui.WhaleVoyageScreen(whale, packet, chart));
    }

    public static void receiveWhaleChartCells(net.tiew.operationWild.networking.packets.to_client.WhaleChartCellsPacket packet) {
        int[] region = net.tiew.operationWild.entity.misc.WhaleChartCache.accept(packet);
        if (region != null && Minecraft.getInstance().screen instanceof net.tiew.operationWild.gui.WhaleVoyageScreen open
                && open.whale().getId() == packet.whaleId()) {
            open.regionChanged(region[0], region[1], region[2], region[3]);
        }
    }

    public static boolean isJumpKeyDown() {
        return Minecraft.getInstance().options.keyJump.isDown();
    }

    public static void handleRemotePilot(net.tiew.operationWild.networking.packets.to_client.RemotePilotPacket packet) {
        OWRemotePilotClient.handle(packet);
    }

    public static void tickRemotePilot(net.tiew.operationWild.entity.animals.flying.VultureEntity vulture) {
        OWRemotePilotClient.tickVulture(vulture);
    }

    public static final int GLIDE_STOP = 0;
    public static final int GLIDE_START = 1;
    public static final int GLIDE_TAKEOFF = 2;

    public static boolean isScreenOpen() {
        return Minecraft.getInstance().screen != null;
    }

    public static void sendCanopy(int mode, float face, int event) {
        net.tiew.operationWild.networking.OWNetworkHandler.sendToServer(
                new net.tiew.operationWild.networking.packets.to_server.OrangutanCanopyPacket(mode, face, event));
    }

    public static void sendMantisCling(int mode, org.joml.Quaternionf orientation, int event) {
        net.tiew.operationWild.networking.OWNetworkHandler.sendToServer(
                new net.tiew.operationWild.networking.packets.to_server.MantisClingPacket(mode, orientation, event));
    }

    public static void sendGlide(int action) {
        net.tiew.operationWild.networking.OWNetworkHandler.sendToServer(
                new net.tiew.operationWild.networking.packets.to_server.OWGlidePacket(action));
    }

    public static final int FLIGHT_TAKEOFF = 0;
    public static final int FLIGHT_STATE = 1;
    public static final int FLIGHT_LAND = 2;

    public static void sendFlight(int action, int state) {
        net.tiew.operationWild.networking.OWNetworkHandler.sendToServer(
                new net.tiew.operationWild.networking.packets.to_server.OWFlightPacket(action, state));
    }

    public static void startFlightWind(net.tiew.operationWild.entity.OWSemiFlyingEntity flyer) {
        Minecraft.getInstance().getSoundManager().play(new OWFlightWindSound(flyer));
    }

    public static boolean isSlideKeyDown() {
        return net.tiew.operationWild.core.OWKeysBinding.OW_SLIDE.isDown();
    }

    public static void sendSlide(boolean start) {
        net.tiew.operationWild.networking.OWNetworkHandler.sendToServer(
                new net.tiew.operationWild.networking.packets.to_server.OWSlidePacket(start));
    }

    public static void openResurrectionAmulet(java.util.UUID preselectedSoul) {
        Minecraft.getInstance().setScreen(new ResurrectionAmuletScreen(preselectedSoul));
    }

    public static void onRitualStartResult(boolean success, String denialKey) {
        if (Minecraft.getInstance().screen instanceof ResurrectionAmuletScreen screen) {
            screen.onServerResult(success, denialKey);
        } else if (!success && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable(denialKey).withStyle(net.minecraft.ChatFormatting.RED), true);
        }
    }

    public static void readNote(String id) {
        net.tiew.operationWild.note.OWNote note = net.tiew.operationWild.note.OWNotes.get(id);
        if (note != null) Minecraft.getInstance().setScreen(new net.tiew.operationWild.note.client.OWNoteScreen(note));
    }

    public static void notifyBook(net.tiew.operationWild.networking.packets.to_client.BookNotificationPacket packet) {
        if (packet.notice().news() != null) ClientEvents.isNotifiedOWBook = true;
        if (packet.notice() == net.tiew.operationWild.manuscript.OWManuscriptNotice.SKIN) return;
        Minecraft.getInstance().getToasts().addToast(new net.tiew.operationWild.screen.manuscript.OWManuscriptToast(
                packet.notice(), packet.icon(), packet.subject()));
    }

    /** Déclenche l'effet visuel de tir au cœur sur l'entité donnée. */
    public static void triggerHeartHit(int entityId) {
        ClientEvents.triggerHeartHit(entityId);
    }

    /** Prévient l'écran de tribu ouvert qu'une entité est déjà dans une autre tribu. */
    public static void notifyEntityAlreadyInTeam(String targetNickname, String currentTeamName) {
        Screen current = Minecraft.getInstance().screen;
        if (current instanceof OWTeamsInterface teamsInterface) {
            teamsInterface.onEntityAlreadyInTeam(targetNickname, currentTeamName);
        }
    }

    /** Résout une entité par son id réseau dans le monde client, ou {@code null}. */
    public static net.minecraft.world.entity.Entity clientEntity(int entityId) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? null : level.getEntity(entityId);
    }

    /** Résout une {@link OWEntity} par son id réseau dans le monde client, ou {@code null}. */
    public static OWEntity clientOWEntity(int entityId) {
        return clientEntity(entityId) instanceof OWEntity e ? e : null;
    }

    /** Retire l'entité (côté client) de sa tribu. */
    public static void clearClientTeam(int entityId) {
        OWEntity e = clientOWEntity(entityId);
        if (e != null) e.currentTeam = null;
    }

    /** Annule la prédiction client d'une attaque que le serveur a refusée. */
    public static void onAttackRejected(int entityId, int attackId) {
        net.tiew.operationWild.entity.attacks.OWAttackLogic.rollbackRejectedAttack(entityId, attackId);
    }
}
