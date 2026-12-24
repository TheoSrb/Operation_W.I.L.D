package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.tiew.operationWild.client.OWClientTribeData;
import net.tiew.operationWild.client.OWClientTribeList;
import net.tiew.operationWild.core.OWReputation;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.JoinTribePacket;
import org.jetbrains.annotations.Nullable;

import java.util.List;

final class OWManuscriptTribeList extends OWManuscriptLeaf {

    private static final int ROW_H = 24;
    private static final int BANNER_Y = TOP + 17;
    private static final int DETAILS_Y = BANNER_Y + 99;
    private static final int CONDITIONS_Y = DETAILS_Y + 27;

    private final OWManuscriptScroller rows = scroller(LEFT, LIST_Y, PAGE_W, 7, ROW_H);
    private int selected;

    OWManuscriptTribeList(OWManuscriptScreen book) {
        super(book);
    }

    @Override
    @Nullable OWManuscriptChapter relay() {
        return OWClientTribeData.hasTribe() ? OWManuscriptTribe.front(book) : null;
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        header(canvas, Component.translatable("owteams.list.title"), false);
        if (!OWClientTribeData.isReceived()) {
            canvas.labelCentered(Component.translatable("owteams.menu.loading"), LEFT_CENTER, 120, PAGE_W, OWManuscriptCanvas.INK_FADED);
            return;
        }
        button(canvas, Component.translatable("owteams.list.create"), LEFT, BUTTON_Y, PAGE_W, true,
                () -> book.leaf(new OWManuscriptTribeShape(book, new OWManuscriptDraft()), true));
        List<OWClientTribeList.Entry> tribes = OWClientTribeList.get();
        if (tribes.isEmpty()) {
            canvas.labelCentered(Component.translatable("owteams.list.empty"), LEFT_CENTER, 120, PAGE_W, OWManuscriptCanvas.INK_SOFT);
            return;
        }
        selected = Math.min(selected, tribes.size() - 1);
        for (int i = rows.first(tribes.size()); i < rows.last(tribes.size()); i++) row(canvas, tribes, i);
        rows.bar(canvas, tribes.size());
        sheet(canvas, tribes.get(selected));
    }

    private void row(OWManuscriptCanvas canvas, List<OWClientTribeList.Entry> tribes, int index) {
        OWClientTribeList.Entry tribe = tribes.get(index);
        int y = rows.rowY(index);
        int width = rows.width(tribes.size());
        canvas.cell(LEFT, y, width, ROW_H - 2, zone(canvas, LEFT, y, width, ROW_H - 2, () -> selected = index), index == selected);
        canvas.banner(OWManuscriptTribe.look(tribe), LEFT + 11, y + 2, 0.19F);
        canvas.label(Component.literal(tribe.name()), LEFT + 24, y + 4, width - 50, OWManuscriptCanvas.INK);
        canvas.label(Component.translatable("owteams.list.members", tribe.memberCount()), LEFT + 24, y + 13, width - 50, OWManuscriptCanvas.INK_SOFT);
        canvas.badge(OWReputation.badgeFor(tribe.reputation()), LEFT + width - 13, y + 11, 0.75F, true);
    }

    private void sheet(OWManuscriptCanvas canvas, OWClientTribeList.Entry tribe) {
        header(canvas, Component.literal(tribe.name()), true);
        canvas.banner(OWManuscriptTribe.look(tribe), RIGHT_CENTER, BANNER_Y, 1.0F);
        OWReputation.Badge badge = OWReputation.badgeFor(tribe.reputation());
        canvas.badge(badge, RIGHT_CENTER + 58, BANNER_Y + 46, 1.5F, true);
        if (badge.hasSprite() && canvas.over(RIGHT_CENTER + 40, BANNER_Y + 28, 36, 36)) canvas.tooltip(Component.translatable(badge.translationKey()));
        canvas.labelCentered(Component.translatable("owteams.list.chief", tribe.chiefName()), RIGHT_CENTER, DETAILS_Y, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        canvas.labelCentered(Component.translatable("owteams.list.members", tribe.memberCount()), RIGHT_CENTER, DETAILS_Y + 11, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        if (!tribe.isPublic()) {
            canvas.lock((int) RIGHT_CENTER - 6, CONDITIONS_Y + 4, 0);
            canvas.labelCentered(Component.translatable("owteams.list.private"), RIGHT_CENTER, CONDITIONS_Y + 24, PAGE_W, OWManuscriptCanvas.INK_SOFT);
            return;
        }
        if (tribe.joinRequirements().isEmpty()) {
            canvas.labelCentered(Component.translatable("owteams.list.no_condition"), RIGHT_CENTER, CONDITIONS_Y + 6, PAGE_W, OWManuscriptCanvas.INK_GREEN);
        }
        int y = CONDITIONS_Y;
        for (OWClientTribeList.Req requirement : tribe.joinRequirements()) {
            if (requirement.met()) canvas.tick(RIGHT + 12, y - 3);
            else canvas.cross(RIGHT + 14, y);
            canvas.label(requirement.requirement().describe(), RIGHT + 30, y, PAGE_W - 34, requirement.met() ? OWManuscriptCanvas.INK_GREEN : OWManuscriptCanvas.INK_SOFT);
            y += 15;
        }
        button(canvas, Component.translatable(tribe.directJoin() ? "owteams.list.join" : "owteams.list.request"), RIGHT + 33, BUTTON_Y, PAGE_W - 66,
                tribe.allConditionsMet(), () -> OWNetworkHandler.sendToServer(new JoinTribePacket(tribe.teamId())));
    }
}
