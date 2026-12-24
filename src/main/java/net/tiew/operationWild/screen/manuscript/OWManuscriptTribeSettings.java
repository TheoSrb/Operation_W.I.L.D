package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.tiew.operationWild.networking.packets.to_server.DisbandTribePacket;
import net.tiew.operationWild.networking.packets.to_server.TransferChiefPacket;
import net.tiew.operationWild.networking.packets.to_server.UpdateTribeSettingsPacket;
import net.tiew.operationWild.team.OWTeam;
import net.tiew.operationWild.team.OWTribeJoinCondition;
import net.tiew.operationWild.team.OWTribeJoinRequirement;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class OWManuscriptTribeSettings extends OWManuscriptTribe {

    private static final int BLOCK_H = 42;
    private static final int SWITCH_W = 62;
    private static final int CONDITION_H = 17;
    private static final int MEMBER_H = 20;
    private static final int STEPPER = 11;
    private static final int FAST = 10;

    private final OWManuscriptScroller members = scroller(RIGHT, LIST_Y, PAGE_W, 9, MEMBER_H);
    private boolean transferring;

    OWManuscriptTribeSettings(OWManuscriptScreen book) {
        super(book);
    }

    @Override
    Tab tab() {
        return Tab.SETTINGS;
    }

    @Override
    boolean back() {
        boolean wasTransferring = transferring;
        transferring = false;
        return wasTransferring;
    }

    private static void update(OWTeam team, boolean visible, List<OWTribeJoinRequirement> requirements, boolean direct) {
        send(new UpdateTribeSettingsPacket(visible, requirements, direct));
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team) {
        header(canvas, tab().title(), false);
        List<OWTribeJoinRequirement> requirements = team.getJoinRequirements();
        block(canvas, 0, Component.translatable("owteams.dashboard.visibility"), Component.translatable("owteams.settings.visibility.desc"),
                Component.translatable(team.isPublic() ? "owteams.dashboard.public" : "owteams.dashboard.private"), true,
                () -> update(team, !team.isPublic(), requirements, team.isDirectJoin()));
        block(canvas, 1, Component.translatable("owteams.settings.direct_join"), Component.translatable("owteams.settings.direct_join.desc"),
                Component.translatable(team.isDirectJoin() ? "owteams.confirm.yes" : "owteams.confirm.no"), team.isPublic(),
                () -> update(team, team.isPublic(), requirements, !team.isDirectJoin()));
        block(canvas, 2, Component.translatable("owteams.transfer.title"), Component.translatable("owteams.settings.transfer.desc"),
                Component.translatable("owteams.settings.transfer_action"), team.getPlayerUUIDs().size() > 1, () -> transferring = !transferring);
        block(canvas, 3, Component.translatable("ow.manuscript.tribe.disband"), Component.translatable("owteams.settings.disband.desc"),
                Component.translatable("owteams.settings.disband_action"), true,
                () -> book.ask(OWManuscriptNote.confirm(Component.translatable("owteams.confirm.disband_title"),
                        Component.translatable("owteams.confirm.disband_body", team.getTeamName()), () -> send(new DisbandTribePacket()))));
        if (transferring) transfer(canvas, team);
        else conditions(canvas, team);
    }

    private void block(OWManuscriptCanvas canvas, int index, Component name, Component description, Component value, boolean active, Runnable action) {
        int y = LIST_Y + 2 + index * (BLOCK_H + 4);
        canvas.cell(LEFT, y, PAGE_W, BLOCK_H, false, false);
        canvas.label(name, LEFT + 7, y + 8, PAGE_W - SWITCH_W - 20, active ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_FADED);
        canvas.paragraph(description, LEFT + 7, y + 19, PAGE_W - SWITCH_W - 20, active ? OWManuscriptCanvas.INK_SOFT : OWManuscriptCanvas.INK_FADED, false);
        button(canvas, value, LEFT + PAGE_W - SWITCH_W - 6, y + (BLOCK_H - BUTTON_H) / 2, SWITCH_W, active, action);
    }

    private void conditions(OWManuscriptCanvas canvas, OWTeam team) {
        List<OWTribeJoinRequirement> requirements = team.getJoinRequirements();
        header(canvas, Component.translatable("owteams.cond.title"), true);
        if (!team.isPublic()) {
            canvas.lock((int) RIGHT_CENTER - 6, 104, 0);
            canvas.labelCentered(Component.translatable("owteams.dashboard.private"), RIGHT_CENTER, 124, PAGE_W, OWManuscriptCanvas.INK_SOFT);
            return;
        }
        int y = LIST_Y;
        boolean full = requirements.size() >= OWTeam.MAX_JOIN_REQUIREMENTS;
        for (OWTribeJoinCondition condition : OWTribeJoinCondition.values()) {
            if (!condition.hasThreshold()) continue;
            condition(canvas, team, condition, y, full);
            y += CONDITION_H;
        }
        Component state = requirements.isEmpty() ? Component.translatable("owteams.cond.none.band")
                : Component.translatable("owteams.cond.active_count", requirements.size(), OWTeam.MAX_JOIN_REQUIREMENTS);
        canvas.labelCentered(state, RIGHT_CENTER, y + 7, PAGE_W, requirements.isEmpty() ? OWManuscriptCanvas.INK_GREEN : OWManuscriptCanvas.INK_SOFT);
    }

    private void condition(OWManuscriptCanvas canvas, OWTeam team, OWTribeJoinCondition condition, int y, boolean full) {
        OWTribeJoinRequirement current = team.requirementFor(condition);
        boolean allowed = current != null || !full;
        int reach = current == null ? PAGE_W : PAGE_W - 62;
        boolean over = allowed ? zone(canvas, RIGHT, y, reach, CONDITION_H - 1, () -> toggle(team, condition, current)) : canvas.over(RIGHT, y, PAGE_W, CONDITION_H - 1);
        canvas.cell(RIGHT, y, PAGE_W, CONDITION_H - 1, over && allowed, false);
        canvas.checkbox(RIGHT + 2, y + 2, current != null, over && allowed);
        canvas.label(condition.getLabel(), RIGHT + 19, y + 5, reach - 24, current != null ? OWManuscriptCanvas.INK : allowed ? OWManuscriptCanvas.INK_SOFT : OWManuscriptCanvas.INK_FADED);
        if (over) canvas.tooltip(allowed ? condition.getDescription() : Component.translatable("owteams.cond.max_reached", OWTeam.MAX_JOIN_REQUIREMENTS));
        if (current == null) return;
        int right = RIGHT + PAGE_W - 3;
        stepper(canvas, team, current, right - STEPPER, y + 2, 1);
        stepper(canvas, team, current, right - 58, y + 2, -1);
        canvas.labelCentered(Component.literal(grouped(current.threshold())), right - 29, y + 5, 34, OWManuscriptCanvas.INK);
    }

    private void stepper(OWManuscriptCanvas canvas, OWTeam team, OWTribeJoinRequirement requirement, int x, int y, int direction) {
        boolean over = zone(canvas, x, y, STEPPER, STEPPER, () -> {
            int step = requirement.condition().getStep() * (Screen.hasShiftDown() ? FAST : 1);
            List<OWTribeJoinRequirement> requirements = new ArrayList<>(team.getJoinRequirements());
            requirements.replaceAll(entry -> entry.condition() == requirement.condition() ? entry.withThresholdShift(direction * step) : entry);
            update(team, team.isPublic(), requirements, team.isDirectJoin());
        });
        canvas.button(x, y, STEPPER, STEPPER, over);
        canvas.graphics().fill(x + 3, y + 5, x + 8, y + 6, OWManuscriptCanvas.INK);
        if (direction > 0) canvas.graphics().fill(x + 5, y + 3, x + 6, y + 8, OWManuscriptCanvas.INK);
    }

    private static void toggle(OWTeam team, OWTribeJoinCondition condition, OWTribeJoinRequirement current) {
        List<OWTribeJoinRequirement> requirements = new ArrayList<>(team.getJoinRequirements());
        if (current == null) requirements.add(OWTribeJoinRequirement.of(condition));
        else requirements.removeIf(entry -> entry.condition() == condition);
        update(team, team.isPublic(), requirements, team.isDirectJoin());
    }

    private void transfer(OWManuscriptCanvas canvas, OWTeam team) {
        header(canvas, Component.translatable("owteams.transfer.pick"), true);
        List<UUID> heirs = team.getPlayerUUIDs().stream().filter(member -> !team.isChief(member)).toList();
        int width = members.width(heirs.size());
        for (int i = members.first(heirs.size()); i < members.last(heirs.size()); i++) {
            UUID heir = heirs.get(i);
            String name = name(team, heir);
            int y = members.rowY(i);
            boolean over = zone(canvas, RIGHT, y, width, MEMBER_H - 2, () -> book.ask(OWManuscriptNote.confirm(Component.translatable("owteams.confirm.transfer_title"),
                    Component.translatable("owteams.confirm.transfer_body", name), () -> send(new TransferChiefPacket(heir.toString())))));
            canvas.cell(RIGHT, y, width, MEMBER_H - 2, over, false);
            canvas.face(heir, RIGHT + 4, y + 3, 12);
            canvas.label(Component.literal(name), RIGHT + 22, y + 6, width - 44, OWManuscriptCanvas.INK);
            role(canvas, team, heir, RIGHT + width - 11, y + 9);
        }
        members.bar(canvas, heirs.size());
        button(canvas, Component.translatable("gui.back"), RIGHT + HALF / 2 + 2, BUTTON_Y, HALF, true, () -> transferring = false);
    }
}
