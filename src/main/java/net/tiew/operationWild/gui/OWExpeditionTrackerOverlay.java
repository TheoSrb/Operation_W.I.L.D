package net.tiew.operationWild.gui;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.quests.story.OWStoryChapter;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWExpeditionTrackerOverlay {

    private static final ResourceLocation ICONS =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/story_quests/icons.png");
    private static final int X = 6;
    private static final int Y = 6;
    private static final int PADDING = 5;
    private static final int MIN_WIDTH = 110;

    private OWExpeditionTrackerOverlay() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        if (player == null || active == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        if (OWCinematicState.anyPlaying()) return;
        if (!active.inside() && !active.preparing()) return;
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;
        Component title = active.quest().title();
        BlockPos goal = goal(active);
        boolean pointing = goal != null;
        Component objective = objective(player, active, goal);
        int textW = Math.max(font.width(title), font.width(objective) + (pointing ? 14 : 0));
        int w = Math.max(MIN_WIDTH, textW + PADDING * 2);
        int h = 37;
        g.fill(X, Y, X + w, Y + h, 0x90000000);
        g.drawString(font, title, X + PADDING, Y + 5, 0xFFF2C14E);
        int textX = X + PADDING;
        if (pointing) {
            renderArrow(g, player, goal, textX + 4.5F, Y + 20.5F, event.getPartialTick().getGameTimeDeltaPartialTick(false));
            textX += 14;
        }
        g.drawString(font, objective, textX, Y + 17, 0xFFE8E8E8);
        renderSegments(g, X + PADDING, Y + 29, w - PADDING * 2, active.chapter());
    }

    private static void renderSegments(GuiGraphics g, int x, int y, int w, OWStoryChapter chapter) {
        int size = (w - (OWStoryChapter.COUNT - 1) * 2) / OWStoryChapter.COUNT;
        for (int i = 0; i < OWStoryChapter.COUNT; i++) {
            int sx = x + i * (size + 2);
            int color = i < chapter.ordinal() ? 0xFF6CC24A : i == chapter.ordinal() ? 0xFFF2C14E : 0xFF5A5A5A;
            g.fill(sx, y, sx + size, y + 3, color);
            g.fill(sx, y + 2, sx + size, y + 3, 0x50000000);
        }
    }

    private static @Nullable BlockPos goal(SyncStoryQuestsPacket.Active active) {
        if (!active.inside()) return null;
        if (active.objective().isPresent()) return active.target().orElse(null);
        return active.chapter() == OWStoryChapter.TRAIL ? active.site().orElse(null) : null;
    }

    private static Component objective(LocalPlayer player, SyncStoryQuestsPacket.Active active, @Nullable BlockPos site) {
        if (!active.inside()) return Component.translatable("owquests.objective.preparing");
        if (active.objective().isPresent()) {
            if (site == null) return active.objective().get();
            double distance = Math.sqrt(site.distToCenterSqr(player.position()));
            return Component.translatable("owquests.objective.distance", active.objective().get(), Mth.floor(distance));
        }
        if (site != null) {
            double dx = site.getX() + 0.5 - player.getX();
            double dz = site.getZ() + 0.5 - player.getZ();
            return Component.translatable("owquests.objective.trail", Mth.floor(Math.sqrt(dx * dx + dz * dz)));
        }
        return Component.translatable("owquests.objective." + active.chapter().name().toLowerCase(Locale.ROOT));
    }

    private static void renderArrow(GuiGraphics g, LocalPlayer player, BlockPos site, float x, float y, float partial) {
        double dx = site.getX() + 0.5 - Mth.lerp(partial, player.xo, player.getX());
        double dz = site.getZ() + 0.5 - Mth.lerp(partial, player.zo, player.getZ());
        float bearing = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().mulPose(Axis.ZP.rotationDegrees(Mth.wrapDegrees(bearing - player.getViewYRot(partial))));
        g.pose().translate(-4.5F, -4.5F, 0.0F);
        g.blit(ICONS, 0, 0, 32, 0, 9, 9, 64, 32);
        g.pose().popPose();
    }
}
