package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.tiew.operationWild.client.OWClientArenaState;
import net.tiew.operationWild.client.OWClientArenaVenueUnlocks;
import net.tiew.operationWild.client.OWClientTribeList;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.core.OWArenaVenue;
import net.tiew.operationWild.networking.ClientCoinData;
import net.tiew.operationWild.networking.packets.to_server.BuyArenaVenuePacket;
import net.tiew.operationWild.networking.packets.to_server.ChallengeTribePacket;
import net.tiew.operationWild.team.OWBannerLook;
import net.tiew.operationWild.team.OWTeam;
import org.jetbrains.annotations.Nullable;

import java.util.List;

final class OWManuscriptTribeDuel extends OWManuscriptTribe {

    private static final int CARD_W = 91;
    private static final int CARD_H = 68;
    private static final int CARD_STEP_Y = 74;
    private static final int PICTURE_H = 49;
    private static final float LOCKED = 0.4F;

    private final OWClientTribeList.Entry rival;
    private OWArena.Terrain terrain = OWArena.Terrain.TERRESTRIAL;
    private OWArenaVenue venue = OWArenaVenue.defaultFor(terrain);

    OWManuscriptTribeDuel(OWManuscriptScreen book, OWClientTribeList.Entry rival) {
        super(book);
        this.rival = rival;
    }

    @Override
    Tab tab() {
        return Tab.ARENA;
    }

    @Override
    boolean back() {
        book.leaf(Tab.ARENA.page(book), false);
        return true;
    }

    @Override
    @Nullable OWManuscriptChapter relay() {
        return OWClientArenaState.phase() == OWArena.Phase.IDLE && isChief() ? super.relay() : Tab.ARENA.page(book);
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team) {
        header(canvas, Component.translatable("owteams.arena.challenge.confirm_title"), false);
        side(canvas, OWBannerLook.of(team), team.getTeamName(), team.getReputation(), LEFT + 40);
        side(canvas, look(rival), rival.name(), rival.reputation(), LEFT + PAGE_W - 40);
        canvas.teamSprite(0, 56, 16, 16, LEFT_CENTER, 86, 2.0F);
        canvas.labelCentered(Component.translatable("owteams.arena.challenge.potential_gain", grouped(OWArena.reputationGain(team.getReputation(), rival.reputation()))),
                LEFT_CENTER, 162, PAGE_W, OWManuscriptCanvas.INK_GREEN);
        canvas.labelCentered(Component.translatable("owteams.arena.challenge.potential_prestige", OWArena.prestigeGain(team.getReputation(), rival.reputation())),
                LEFT_CENTER, 173, PAGE_W, OWManuscriptCanvas.INK_GREEN);
        canvas.labelCentered(Component.translatable("owteams.arena.terrain.choose"), LEFT_CENTER, 191, PAGE_W, OWManuscriptCanvas.INK);
        terrain(canvas, OWArena.Terrain.TERRESTRIAL, LEFT);
        terrain(canvas, OWArena.Terrain.AQUATIC, LEFT + HALF + 4);
        venues(canvas);
    }

    private static void side(OWManuscriptCanvas canvas, OWBannerLook look, String name, int reputation, float x) {
        canvas.banner(look, x, LIST_Y + 2, 1.0F);
        canvas.labelCentered(Component.literal(name), x, 140, 86, OWManuscriptCanvas.INK);
        canvas.labelCentered(Component.literal(grouped(reputation)), x, 150, 86, OWManuscriptCanvas.INK_SOFT);
    }

    private void terrain(OWManuscriptCanvas canvas, OWArena.Terrain option, int x) {
        int y = 202;
        int height = 26;
        boolean over = zone(canvas, x, y, HALF, height, () -> {
            terrain = option;
            venue = OWArenaVenue.defaultFor(option);
        });
        canvas.cell(x, y, HALF, height, over, option == terrain);
        OWManuscriptTribeArena.icon(option).draw(canvas, x + 15, y + height / 2.0F, 16);
        canvas.label(Component.translatable(option.translationKey()), x + 28, y + 10, HALF - 32, OWManuscriptCanvas.INK);
    }

    private void venues(OWManuscriptCanvas canvas) {
        header(canvas, Component.translatable("owteams.arena.venue.title"), true);
        List<OWArenaVenue> venues = OWArenaVenue.forTerrain(terrain);
        for (int i = 0; i < venues.size(); i++) {
            OWArenaVenue option = venues.get(i);
            int x = RIGHT + i % 2 * (CARD_W + 4);
            int y = LIST_Y + i / 2 * CARD_STEP_Y;
            boolean unlocked = OWClientArenaVenueUnlocks.isUnlocked(option);
            canvas.cell(x, y, CARD_W, CARD_H, zone(canvas, x, y, CARD_W, CARD_H, () -> venue = option), option == venue);
            canvas.image(option.getDisplayTexture(), x + 3, y + 3, CARD_W - 6, PICTURE_H - 2, unlocked ? 1.0F : LOCKED);
            canvas.labelCentered(option.getLabel(), x + CARD_W / 2.0F, y + PICTURE_H + 7, CARD_W - 8, unlocked ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_SOFT);
            if (!unlocked) canvas.lock(x + CARD_W / 2 - 6, y + PICTURE_H / 2 - 7, 0);
        }
        boolean unlocked = OWClientArenaVenueUnlocks.isUnlocked(venue);
        if (unlocked) canvas.coins(ClientCoinData.wildCoins, RIGHT_CENTER, 194, OWManuscriptCanvas.INK_SOFT);
        else canvas.price(venue.getPrice(), RIGHT_CENTER, 194);
        button(canvas, Component.translatable(unlocked ? "owteams.arena.venue.declare" : "owteams.banner.buy.confirm"), RIGHT + 33, BUTTON_Y, PAGE_W - 66,
                unlocked || canvas.affords(venue.getPrice()), () -> {
                    if (unlocked) send(new ChallengeTribePacket(rival.teamId(), terrain.ordinal(), venue.getId()));
                    else book.ask(OWManuscriptNote.purchase(Component.translatable("owteams.arena.venue.buy.question", venue.getLabel()), venue.getPrice(),
                            () -> send(new BuyArenaVenuePacket(venue.getId()))));
                });
    }
}
