package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.tiew.operationWild.client.OWClientTribeData;
import net.tiew.operationWild.client.OWClientTribeList;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.team.OWBannerLook;
import net.tiew.operationWild.team.OWTeam;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;

abstract class OWManuscriptTribe extends OWManuscriptLeaf {

    enum Tab {
        DASHBOARD((canvas, x, y, size) -> canvas.banner(OWBannerLook.of(team()), x, y - 8.0F, 0.17F), OWManuscriptTribeHome::new),
        PERMISSIONS(sprite(24), OWManuscriptTribePermissions::new),
        REPUTATION(sprite(40), OWManuscriptTribeReputation::new),
        CHAMPIONS(sprite(104), OWManuscriptTribeChampions::new),
        ARENA(sprite(56), OWManuscriptTribeArena::new),
        SETTINGS(OWManuscriptIcon.GEAR, OWManuscriptTribeSettings::new);

        private final OWManuscriptIcon icon;
        private final Function<OWManuscriptScreen, OWManuscriptChapter> page;

        Tab(OWManuscriptIcon icon, Function<OWManuscriptScreen, OWManuscriptChapter> page) {
            this.icon = icon;
            this.page = page;
        }

        private static OWManuscriptIcon sprite(int v) {
            return (canvas, x, y, size) -> canvas.teamSprite(0, v, 16, 16, x, y, size / 16.0F);
        }

        Component title() {
            return Component.translatable("owteams." + name().toLowerCase(Locale.ROOT) + ".title");
        }

        boolean open() {
            OWTeam team = team();
            if (team == null) return false;
            return switch (this) {
                case PERMISSIONS -> isChief() || team.isDeputy(self());
                case ARENA -> OWArena.arenaUnlocked(team.getReputation()) && (isChief() || team.isArenaAccepted());
                case SETTINGS -> isChief();
                default -> true;
            };
        }

        boolean alert() {
            return this == ARENA && OWManuscriptTribeArena.pendingChests() + OWManuscriptTribeArena.pendingTribeChests() > 0;
        }

        OWManuscriptChapter page(OWManuscriptScreen book) {
            return page.apply(book);
        }
    }

    protected OWManuscriptTribe(OWManuscriptScreen book) {
        super(book);
    }

    static OWManuscriptChapter front(OWManuscriptScreen book) {
        return team() == null ? new OWManuscriptTribeList(book) : Tab.DASHBOARD.page(book);
    }

    static @Nullable OWTeam team() {
        return OWClientTribeData.get();
    }

    static @Nullable UUID self() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player == null ? null : minecraft.player.getUUID();
    }

    static boolean isChief() {
        OWTeam team = team();
        return team != null && team.isChief(self());
    }

    static void send(CustomPacketPayload packet) {
        OWNetworkHandler.sendToServer(packet);
    }

    static String name(OWTeam team, UUID member) {
        int index = team.getPlayerUUIDs().indexOf(member);
        return index >= 0 && index < team.getPlayerNames().size() ? team.getPlayerNames().get(index) : "?";
    }

    static String grouped(int number) {
        return String.format(Locale.ROOT, "%,d", number).replace(',', ' ');
    }

    static OWBannerLook look(OWClientTribeList.Entry entry) {
        return new OWBannerLook(entry.primaryColor(), entry.secondaryColor(), entry.tertiaryColor(), entry.useTertiary(),
                entry.pattern().getId(), entry.bannerShape().getId(), entry.paintPixels());
    }

    static @Nullable OWClientTribeList.Entry tribe(String name) {
        for (OWClientTribeList.Entry entry : OWClientTribeList.get()) {
            if (name.equals(entry.name())) return entry;
        }
        return null;
    }

    static void role(OWManuscriptCanvas canvas, OWTeam team, UUID member, float centerX, float centerY) {
        if (team.isChief(member)) canvas.teamSprite(0, 0, 8, 8, centerX, centerY, 1.0F);
        else if (team.isDeputy(member)) canvas.teamSprite(0, 8, 8, 8, centerX, centerY, 1.0F);
    }

    static Component roleName(OWTeam team, UUID member) {
        return Component.translatable(team.isChief(member) ? "owteams.chief_role"
                : team.isDeputy(member) ? "owteams.deputy_role" : "owteams.permissions.member_role");
    }

    abstract Tab tab();

    abstract void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team);

    @Override
    final void draw(OWManuscriptCanvas canvas, float seconds) {
        OWTeam team = team();
        if (team != null) draw(canvas, seconds, team);
    }

    @Override
    List<OWManuscriptMark> marks() {
        List<OWManuscriptMark> marks = new ArrayList<>();
        for (Tab tab : Tab.values()) {
            if (!tab.open()) continue;
            marks.add(new OWManuscriptMark(tab.icon, tab.title(), tab == tab(), tab != tab() && tab.alert(),
                    () -> book.leaf(tab.page(book), tab.ordinal() > tab().ordinal())));
        }
        return marks;
    }

    @Override
    @Nullable OWManuscriptChapter relay() {
        return tab().open() ? null : front(book);
    }
}
