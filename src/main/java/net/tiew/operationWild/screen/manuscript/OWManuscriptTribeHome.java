package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.core.OWReputation;
import net.tiew.operationWild.networking.packets.to_server.InvitePlayerToTribePacket;
import net.tiew.operationWild.networking.packets.to_server.KickMemberPacket;
import net.tiew.operationWild.networking.packets.to_server.LeaveTribePacket;
import net.tiew.operationWild.networking.packets.to_server.SetDeputyPacket;
import net.tiew.operationWild.team.OWBannerLook;
import net.tiew.operationWild.team.OWTeam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

final class OWManuscriptTribeHome extends OWManuscriptTribe {

    private static final int ROW_H = 17;
    private static final int TOOL = 13;
    private static final int POLE_Y = TOP + 18;
    private static final int BANNER_Y = POLE_Y + 4;
    private static final int BADGE_Y = 199;
    private static final int DATE_Y = 222;
    private static final double INVITE_RANGE = 64.0D;
    private static final int[] POLE = {0xFF8A5A34, 0xFF6E4427, 0xFF4E2E1A};

    private final OWManuscriptScroller rows = scroller(RIGHT, LIST_Y, PAGE_W, 10, ROW_H);
    private final Set<UUID> invited = new HashSet<>();
    private boolean inviting;

    OWManuscriptTribeHome(OWManuscriptScreen book) {
        super(book);
    }

    @Override
    Tab tab() {
        return Tab.DASHBOARD;
    }

    @Override
    boolean back() {
        boolean wasInviting = inviting;
        inviting = false;
        return wasInviting;
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team) {
        emblem(canvas, team);
        if (inviting && isChief()) invitations(canvas, team);
        else members(canvas, team);
    }

    private void emblem(OWManuscriptCanvas canvas, OWTeam team) {
        header(canvas, Component.literal(team.getTeamName()), false);
        for (int i = 0; i < POLE.length; i++) {
            canvas.graphics().fill((int) LEFT_CENTER - 54, POLE_Y + i * 2, (int) LEFT_CENTER + 54, POLE_Y + i * 2 + 2, POLE[i]);
        }
        canvas.graphics().fill((int) LEFT_CENTER - 58, POLE_Y - 1, (int) LEFT_CENTER - 54, POLE_Y + 7, OWManuscriptCanvas.INK_GREEN);
        canvas.graphics().fill((int) LEFT_CENTER + 54, POLE_Y - 1, (int) LEFT_CENTER + 58, POLE_Y + 7, OWManuscriptCanvas.INK_GREEN);
        canvas.banner(OWBannerLook.of(team), LEFT_CENTER, BANNER_Y, 1.5F);
        if (team.isReputationEnabled()) {
            OWReputation.Badge badge = OWReputation.badgeFor(team.getReputation());
            Component score = Component.translatable("owteams.reputation.score", grouped(team.getReputation()));
            float width = canvas.labelWidth(score) + (badge.hasSprite() ? 28.0F : 0.0F);
            float x = LEFT_CENTER - width / 2.0F;
            canvas.badge(badge, x + 11.5F, BADGE_Y, 1.0F, true);
            float text = badge.hasSprite() ? x + 28.0F : x;
            canvas.label(Component.translatable(badge.translationKey()), text, BADGE_Y - 8, 110, OWManuscriptCanvas.INK);
            canvas.label(score, text, BADGE_Y + 2, 130, OWManuscriptCanvas.INK_SOFT);
        }
        canvas.labelCentered(Component.translatable("owteams.info.created", team.getFormattedCreationDate()), LEFT_CENTER, DATE_Y, PAGE_W, OWManuscriptCanvas.INK_FADED);
    }

    private void members(OWManuscriptCanvas canvas, OWTeam team) {
        List<UUID> members = team.getPlayerUUIDs();
        header(canvas, Component.translatable("ow.manuscript.count", Component.translatable("ow.manuscript.tribe.members"), members.size(), team.getMaxPlayers()), true);
        for (int i = rows.first(members.size()); i < rows.last(members.size()); i++) member(canvas, team, members.get(i), rows.rowY(i), rows.width(members.size()));
        rows.bar(canvas, members.size());
        boolean chief = isChief();
        if (chief) button(canvas, Component.translatable("owteams.dashboard.invite"), RIGHT, BUTTON_Y, HALF, members.size() < team.getMaxPlayers(), () -> inviting = true);
        button(canvas, Component.translatable("owteams.dashboard.leave"), chief ? RIGHT + HALF + 4 : RIGHT + HALF / 2 + 2, BUTTON_Y, HALF, true,
                () -> book.ask(OWManuscriptNote.confirm(Component.translatable("owteams.confirm.leave_title"),
                        Component.translatable("owteams.dashboard.leave_body", team.getTeamName()), () -> send(new LeaveTribePacket()))));
    }

    private void member(OWManuscriptCanvas canvas, OWTeam team, UUID member, int y, int width) {
        String name = name(team, member);
        canvas.cell(RIGHT, y, width, ROW_H - 1, canvas.over(RIGHT, y, width, ROW_H), false);
        canvas.face(member, RIGHT + 3, y + 3, 10);
        canvas.label(Component.literal(name), RIGHT + 18, y + 5, width - 74, OWManuscriptCanvas.INK);
        float crown = RIGHT + 18 + Math.min(width - 74, canvas.labelWidth(Component.literal(name))) + 9;
        role(canvas, team, member, crown, y + 8);
        if (canvas.over(crown - 5, y + 3, 10, 10) && (team.isChief(member) || team.isDeputy(member))) canvas.tooltip(roleName(team, member));
        boolean deputy = team.isDeputy(member);
        boolean chief = isChief();
        int x = RIGHT + width - TOOL - 2;
        if (!team.isChief(member) && !member.equals(self()) && (chief || team.isDeputy(self()) && !deputy)) {
            boolean over = zone(canvas, x, y + 1, TOOL, TOOL + 1, () -> book.ask(OWManuscriptNote.confirm(Component.translatable("owteams.confirm.kick_title", name),
                    Component.translatable("owteams.confirm.kick_body"), () -> send(new KickMemberPacket(member.toString())))));
            if (over) canvas.cell(x, y + 1, TOOL, TOOL + 1, true, false);
            canvas.cross(x + 3, y + 5);
            if (over) canvas.tooltip(Component.translatable("ow.manuscript.tribe.kick"));
            x -= TOOL + 2;
        }
        if (!chief || team.isChief(member)) return;
        String rank = deputy ? "demote" : "promote";
        boolean over = zone(canvas, x, y + 1, TOOL, TOOL + 1, () -> book.ask(OWManuscriptNote.confirm(Component.translatable("owteams.confirm." + rank + "_title"),
                Component.translatable("owteams.confirm." + rank + "_body", name), () -> send(new SetDeputyPacket(member.toString(), !deputy)))));
        canvas.cell(x, y + 1, TOOL, TOOL + 1, over, deputy);
        canvas.teamSprite(0, 8, 8, 8, x + TOOL / 2.0F, y + 8, 1.0F);
        if (over) canvas.tooltip(Component.translatable("ow.manuscript.tribe." + rank));
    }

    private void invitations(OWManuscriptCanvas canvas, OWTeam team) {
        header(canvas, Component.translatable("owteams.scan_player.title"), true);
        List<Player> players = nearby(team);
        if (players.isEmpty()) canvas.labelCentered(Component.translatable("owteams.scan_player.empty"), RIGHT_CENTER, 120, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        for (int i = rows.first(players.size()); i < rows.last(players.size()); i++) {
            Player player = players.get(i);
            int y = rows.rowY(i);
            int width = rows.width(players.size());
            boolean sent = invited.contains(player.getUUID());
            boolean over = !sent && zone(canvas, RIGHT, y, width, ROW_H - 1, () -> {
                invited.add(player.getUUID());
                send(new InvitePlayerToTribePacket(player.getUUID()));
            });
            canvas.cell(RIGHT, y, width, ROW_H - 1, over, false);
            canvas.face(player.getUUID(), RIGHT + 3, y + 3, 10);
            canvas.label(player.getName(), RIGHT + 18, y + 5, width - 44, sent ? OWManuscriptCanvas.INK_GREEN : OWManuscriptCanvas.INK);
            if (sent) canvas.tick(RIGHT + width - 17, y + 2);
            else canvas.teamButton(0, 166, RIGHT + width - 11, y + 8, 0.75F);
        }
        rows.bar(canvas, players.size());
        button(canvas, Component.translatable("gui.back"), RIGHT + HALF / 2 + 2, BUTTON_Y, HALF, true, () -> inviting = false);
    }

    private static List<Player> nearby(OWTeam team) {
        Minecraft minecraft = Minecraft.getInstance();
        List<Player> found = new ArrayList<>();
        if (minecraft.level == null || minecraft.player == null) return found;
        for (Player player : minecraft.level.players()) {
            if (player != minecraft.player && !team.isMember(player.getUUID()) && player.closerThan(minecraft.player, INVITE_RANGE)) found.add(player);
        }
        found.sort(Comparator.comparing(player -> player.getName().getString(), String.CASE_INSENSITIVE_ORDER));
        return found;
    }
}
