package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.tiew.operationWild.client.OWClientReputationSeen;
import net.tiew.operationWild.core.OWReputation;
import net.tiew.operationWild.networking.packets.to_server.EnableTribeReputationPacket;
import net.tiew.operationWild.team.OWTeam;

final class OWManuscriptTribeReputation extends OWManuscriptTribe {

    private static final int BADGE_Y = 92;
    private static final float BADGE_SCALE = 3.0F;
    private static final int BAR_SEGMENTS = 14;
    private static final int COLUMNS = 3;
    private static final int TIER_W = 58;
    private static final int TIER_H = 58;
    private static final int TIER_GAP = 6;
    private static final float REVEAL_SECONDS = 0.6F;
    private static final float REVEAL_BUMP = 0.45F;

    private float reveal = 1.0F;

    OWManuscriptTribeReputation(OWManuscriptScreen book) {
        super(book);
    }

    @Override
    Tab tab() {
        return Tab.REPUTATION;
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team) {
        header(canvas, tab().title(), false);
        if (!team.isReputationEnabled()) {
            activation(canvas, team);
            return;
        }
        int reputation = team.getReputation();
        OWReputation.Badge badge = OWReputation.badgeFor(reputation);
        OWReputation.Badge next = OWReputation.nextBadge(badge);
        celebrate(team, badge, seconds);
        float bump = 1.0F + REVEAL_BUMP * Mth.sin(reveal * Mth.PI) * (1.0F - reveal);
        if (badge.hasSprite()) canvas.badge(badge, LEFT_CENTER, BADGE_Y, BADGE_SCALE * bump, true);
        else canvas.badge(OWReputation.Badge.GOLD_FIRST, LEFT_CENTER, BADGE_Y, BADGE_SCALE, false);
        canvas.title(Component.translatable(badge.translationKey()), LEFT_CENTER, 138, PAGE_W, OWManuscriptCanvas.INK);
        canvas.labelCentered(Component.translatable("owteams.reputation.score", grouped(reputation)), LEFT_CENTER, 152, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        canvas.bar((int) LEFT_CENTER - (BAR_SEGMENTS * 10 + 1) / 2, 170, BAR_SEGMENTS, OWReputation.progress(reputation, badge));
        Component goal = next == null ? Component.translatable("owteams.reputation.max_tier")
                : Component.literal(grouped(reputation) + " / " + grouped(next.threshold()));
        canvas.labelCentered(goal, LEFT_CENTER, 180, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        tiers(canvas, badge);
    }

    private void celebrate(OWTeam team, OWReputation.Badge badge, float seconds) {
        reveal = Math.min(1.0F, reveal + seconds / REVEAL_SECONDS);
        int seen = OWClientReputationSeen.get(team.getTeamId());
        if (seen == badge.ordinal()) return;
        OWClientReputationSeen.set(team.getTeamId(), badge.ordinal());
        if (!badge.hasSprite()) return;
        reveal = 0.0F;
        if (badge.ordinal() > seen) book.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F);
        else book.playSound(SoundEvents.BEACON_DEACTIVATE, 1.0F);
    }

    private void tiers(OWManuscriptCanvas canvas, OWReputation.Badge current) {
        header(canvas, Component.translatable("owteams.reputation.tiers"), true);
        for (OWReputation.Badge badge : OWReputation.Badge.values()) {
            if (!badge.hasSprite()) continue;
            int index = badge.ordinal() - 1;
            int x = RIGHT + index % COLUMNS * (TIER_W + TIER_GAP);
            int y = LIST_Y + index / COLUMNS * (TIER_H + TIER_GAP);
            boolean earned = badge.ordinal() <= current.ordinal();
            boolean over = canvas.over(x, y, TIER_W, TIER_H);
            canvas.cell(x, y, TIER_W, TIER_H, over, badge == current);
            canvas.badge(badge, x + TIER_W / 2.0F, y + 24, 1.5F, earned);
            canvas.labelCentered(Component.literal(grouped(badge.threshold())), x + TIER_W / 2.0F, y + 47, TIER_W - 6,
                    earned ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_FADED);
            if (over) canvas.tooltip(Component.translatable(badge.translationKey()));
        }
    }

    private void activation(OWManuscriptCanvas canvas, OWTeam team) {
        canvas.badge(OWReputation.Badge.RUBY_LAST, LEFT_CENTER, 118, BADGE_SCALE, false);
        header(canvas, Component.translatable("owteams.reputation.activate.title"), true);
        canvas.paragraph(Component.translatable("owteams.reputation.activate.desc"), RIGHT + 8, LIST_Y + 8, PAGE_W - 16, OWManuscriptCanvas.INK_SOFT, true);
        boolean allowed = isChief() || team.isDeputy(self());
        if (allowed) button(canvas, Component.translatable("owteams.reputation.activate.button"), RIGHT + 33, BUTTON_Y, PAGE_W - 66, true, () -> send(new EnableTribeReputationPacket()));
        else canvas.labelCentered(Component.translatable("owteams.reputation.activate.wait"), RIGHT_CENTER, BUTTON_Y + 6, PAGE_W, OWManuscriptCanvas.INK_SOFT);
    }
}
