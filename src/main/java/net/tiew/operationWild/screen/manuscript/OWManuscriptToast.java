package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.gui.OWDailyQuestToast;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptNotice;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;

public final class OWManuscriptToast implements Toast {

    private static final int WIDTH = 160;
    private static final int HEIGHT = 32;
    private static final int TEXT_X = 33;
    private static final int TITLE_Y = 6;
    private static final int SUBJECT_Y = 17;
    private static final int ICON_X = 17;
    private static final int ICON_SIZE = 16;
    private static final int JADE = 0xFF72AD54;
    private static final long DISPLAY_MS = 5000L;

    private final OWManuscriptNotice notice;
    private final String icon;
    private final Component subject;

    public OWManuscriptToast(OWManuscriptNotice notice, String icon, Component subject) {
        this.notice = notice;
        this.icon = icon;
        this.subject = subject;
    }

    @Override
    public int width() {
        return WIDTH;
    }

    @Override
    public int height() {
        return HEIGHT;
    }

    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent toasts, long visibleFor) {
        Font font = toasts.getMinecraft().font;
        boolean leaving = visibleFor >= DISPLAY_MS * toasts.getNotificationDisplayTimeMultiplier();
        graphics.pose().pushPose();
        graphics.pose().translate(glide(graphics, leaving), 0.0F, 0.0F);
        OWDailyQuestToast.drawPanel(graphics, WIDTH, HEIGHT, JADE);
        OWDailyQuestToast.drawSlot(graphics, HEIGHT);
        drawIcon(new OWManuscriptCanvas(graphics, font, 1.0F, -1.0, -1.0));
        int room = WIDTH - TEXT_X - 6;
        graphics.drawString(font, OWDailyQuestToast.fit(font, notice.title(), room), TEXT_X, TITLE_Y, OWDailyQuestToast.MUTED, false);
        graphics.drawString(font, OWDailyQuestToast.fit(font, subject, room), TEXT_X, SUBJECT_Y, OWDailyQuestToast.TEXT, false);
        graphics.pose().popPose();
        return leaving ? Visibility.HIDE : Visibility.SHOW;
    }

    private static float glide(GuiGraphics graphics, boolean leaving) {
        float shown = Mth.clamp((graphics.guiWidth() - graphics.pose().last().pose().m30()) / WIDTH, 0.0F, 1.0F);
        float time = Mth.sqrt(leaving ? 1.0F - shown : shown);
        float eased = leaving ? 1.0F - time * time * time * (time * (time * 6.0F - 15.0F) + 10.0F) : 1.0F - (float) Math.pow(1.0F - time, 4.0);
        return (shown - eased) * WIDTH;
    }

    private void drawIcon(OWManuscriptCanvas canvas) {
        float y = HEIGHT / 2.0F;
        switch (notice) {
            case SPECIES, VARIANT, SKIN -> {
                OWManuscriptSpecies species = OWManuscriptSpecies.byId(icon);
                if (species != null) canvas.head(species.type(), ICON_X, y, ICON_SIZE, true);
            }
            case BOSS -> canvas.itemCentered(new ItemStack(OWItems.PREDATOR_TOOTH.get()), ICON_X, y, ICON_SIZE);
            case SADDLE, UPGRADE -> canvas.itemCentered(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(icon))), ICON_X, y, ICON_SIZE);
            case BIOME -> OWManuscriptSection.BIOMES.icon().draw(canvas, ICON_X, y, ICON_SIZE);
            case VEHICLE -> OWManuscriptSection.VEHICLES.icon().draw(canvas, ICON_X, y, ICON_SIZE);
            case NOTE -> OWManuscriptSection.NOTES.icon().draw(canvas, ICON_X, y, ICON_SIZE);
            case QUEST -> OWManuscriptSection.QUESTS.icon().draw(canvas, ICON_X, y, ICON_SIZE);
            case INVITE, REQUEST, MEMBER -> OWManuscriptSection.TRIBE.icon().draw(canvas, ICON_X, y, ICON_SIZE);
            case CHALLENGE, MATCH -> canvas.itemCentered(new ItemStack(Items.IRON_SWORD), ICON_X, y, ICON_SIZE);
        }
    }
}
