package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.networking.packets.to_server.SetMemberPermissionPacket;
import net.tiew.operationWild.team.OWTeam;
import net.tiew.operationWild.team.OWTribePermission;

import java.util.List;
import java.util.UUID;

final class OWManuscriptTribePermissions extends OWManuscriptTribe {

    private static final int ROW_H = 20;
    private static final int PORTRAIT = 32;
    private static final int RULES_Y = 96;
    private static final int RULE_H = 26;

    private final OWManuscriptScroller rows = scroller(LEFT, LIST_Y, PAGE_W, 9, ROW_H);
    private int selected;

    OWManuscriptTribePermissions(OWManuscriptScreen book) {
        super(book);
    }

    @Override
    Tab tab() {
        return Tab.PERMISSIONS;
    }

    private static OWManuscriptIcon icon(OWTribePermission permission) {
        return switch (permission) {
            case CONTROL -> OWManuscriptIcon.item(() -> Items.SADDLE);
            case INVENTORY -> OWManuscriptIcon.item(() -> Items.CHEST);
            case RENAME -> OWManuscriptIcon.item(() -> Items.NAME_TAG);
            case LEVEL_UP -> OWManuscriptIcon.item(() -> Items.EXPERIENCE_BOTTLE);
            case SKINS -> OWManuscriptIcon.HANGER;
        };
    }

    private static boolean editable(OWTeam team, UUID member) {
        return !team.isChief(member) && (isChief() || team.isDeputy(self()) && !team.isDeputy(member));
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team) {
        header(canvas, tab().title(), false);
        List<UUID> members = team.getPlayerUUIDs();
        if (members.isEmpty()) return;
        selected = Math.min(selected, members.size() - 1);
        int width = rows.width(members.size());
        for (int i = rows.first(members.size()); i < rows.last(members.size()); i++) {
            int index = i;
            UUID member = members.get(i);
            int y = rows.rowY(i);
            canvas.cell(LEFT, y, width, ROW_H - 2, zone(canvas, LEFT, y, width, ROW_H - 2, () -> selected = index), i == selected);
            canvas.face(member, LEFT + 4, y + 3, 12);
            canvas.label(Component.literal(name(team, member)), LEFT + 22, y + 6, width - 44, OWManuscriptCanvas.INK);
            role(canvas, team, member, LEFT + width - 11, y + 9);
        }
        rows.bar(canvas, members.size());
        sheet(canvas, team, members.get(selected));
    }

    private void sheet(OWManuscriptCanvas canvas, OWTeam team, UUID member) {
        header(canvas, Component.literal(name(team, member)), true);
        canvas.outline((int) RIGHT_CENTER - PORTRAIT / 2 - 1, LIST_Y, PORTRAIT + 2, PORTRAIT + 2, OWManuscriptCanvas.INK);
        canvas.face(member, RIGHT_CENTER - PORTRAIT / 2.0F, LIST_Y + 1, PORTRAIT);
        Component role = roleName(team, member);
        canvas.labelCentered(role, RIGHT_CENTER, LIST_Y + PORTRAIT + 7, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        role(canvas, team, member, RIGHT_CENTER + canvas.labelWidth(role) / 2.0F + 8, LIST_Y + PORTRAIT + 10);
        boolean chief = team.isChief(member);
        boolean editable = editable(team, member);
        int y = RULES_Y;
        for (OWTribePermission permission : OWTribePermission.values()) {
            boolean over = editable ? zone(canvas, RIGHT, y, PAGE_W, RULE_H - 2,
                    () -> send(new SetMemberPermissionPacket(member.toString(), team.getPermissions(member) ^ permission.bit())))
                    : canvas.over(RIGHT, y, PAGE_W, RULE_H - 2);
            boolean granted = chief || team.hasPermissionBit(member, permission.bit());
            canvas.cell(RIGHT, y, PAGE_W, RULE_H - 2, over && editable, false);
            icon(permission).draw(canvas, RIGHT + 14, y + 12, 16);
            canvas.label(permission.getLabel(), RIGHT + 30, y + 9, PAGE_W - 54, granted ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_FADED);
            canvas.checkbox(RIGHT + PAGE_W - 18, y + 6, granted, over && editable);
            if (over) canvas.tooltip(permission.getDescription());
            y += RULE_H;
        }
        if (chief) canvas.labelCentered(Component.translatable("owteams.permissions.full_access"), RIGHT_CENTER, y - 1, PAGE_W, OWManuscriptCanvas.INK_GREEN);
    }
}
