package net.tiew.operationWild.client;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.pose.OWPoseMath;
import net.tiew.operationWild.item.custom.NightVisionBinocularsItem;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class NightVisionClient {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation CHAIN = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "shaders/post/night_vision.json");

    private static final float RAISE_RATE = 0.2f;
    private static final float LOWER_RATE = 0.25f;
    private static final float OPEN_RATE = 0.14f;
    private static final float CLOSE_RATE = 0.4f;
    private static final float HIDE_HAND = 0.85f;
    private static final float ZOOM = 0.55f;
    private static final double SENSITIVITY = 0.6;

    private static final int BLINK_TICKS = 6;
    private static final int MIN_BLINK_DELAY = 180;
    private static final int EXTRA_BLINK_DELAY = 260;

    private static final float LIGHT_GAIN = 5.5f;
    private static final float LIGHT_FLOOR = 0.17f;

    private static float raise;
    private static float raiseO;
    private static float open;
    private static float openO;
    private static int blinkIn = MIN_BLINK_DELAY;
    private static @Nullable PostChain chain;
    private static boolean broken;
    private static int width;
    private static int height;

    private NightVisionClient() {}

    public static boolean isActive() {
        return raise >= 1f;
    }

    private static boolean isLooking(@Nullable LocalPlayer player) {
        return player != null && player.isAlive() && Minecraft.getInstance().options.getCameraType().isFirstPerson()
                && NightVisionBinocularsItem.isLooking(player);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        raiseO = raise;
        openO = open;
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) {
            raise = raiseO = open = openO = 0f;
            closeChain();
            return;
        }

        if (isLooking(mc.player)) {
            if (raise >= 1f) open = OWPoseMath.approach(open, 1f, OPEN_RATE);
            raise = OWPoseMath.approach(raise, 1f, RAISE_RATE);
        } else {
            open = OWPoseMath.approach(open, 0f, CLOSE_RATE);
            if (open <= 0f) raise = OWPoseMath.approach(raise, 0f, LOWER_RATE);
        }

        if (!isActive()) {
            blinkIn = MIN_BLINK_DELAY;
            if (raise <= 0f) closeChain();
        } else if (--blinkIn <= -BLINK_TICKS) {
            blinkIn = MIN_BLINK_DELAY + mc.player.getRandom().nextInt(EXTRA_BLINK_DELAY);
        }
    }

    static float eyelids(float partialTick) {
        float opening = OWPoseMath.smoothStep(Mth.lerp(partialTick, openO, open));
        float blink = blinkIn < 0 ? Mth.sin(Mth.clamp((partialTick - blinkIn - 1) / BLINK_TICKS, 0f, 1f) * Mth.PI) : 0f;
        return Math.max(1f - opening, blink);
    }

    public static int amplify(int color) {
        if (!isActive()) return color;
        float red = (color & 255) / 255f;
        float green = (color >> 8 & 255) / 255f;
        float blue = (color >> 16 & 255) / 255f;
        float light = Math.max(0.004f, Math.max(red, Math.max(green, blue)));
        float boosted = Math.max(LIGHT_FLOOR, 1f - (float) Math.exp(-LIGHT_GAIN * light));
        float scale = boosted / light;
        return color & 0xFF000000 | channel(blue * scale) << 16 | channel(green * scale) << 8 | channel(red * scale);
    }

    private static int channel(float value) {
        return Mth.clamp(Math.round(value * 255f), 0, 255);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !isActive()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        PostChain effect = chain();
        if (effect == null) return;

        if (width != mc.getWindow().getWidth() || height != mc.getWindow().getHeight()) {
            width = mc.getWindow().getWidth();
            height = mc.getWindow().getHeight();
            effect.resize(width, height);
        }
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        effect.setUniform("Clock", (mc.player.tickCount + partialTick) % 512f);

        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();
        effect.process(mc.getTimer().getGameTimeDeltaTicks());
        mc.getMainRenderTarget().bindWrite(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }

    private static @Nullable PostChain chain() {
        if (chain != null || broken) return chain;
        Minecraft mc = Minecraft.getInstance();
        try {
            chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(), CHAIN);
            width = 0;
        } catch (IOException | JsonSyntaxException exception) {
            broken = true;
            LOGGER.warn("Night vision is unavailable", exception);
        }
        return chain;
    }

    private static void closeChain() {
        if (chain == null) return;
        chain.close();
        chain = null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFov(ComputeFovModifierEvent event) {
        if (isActive()) event.setNewFovModifier(ZOOM);
    }

    @SubscribeEvent
    public static void onTurn(CalculatePlayerTurnEvent event) {
        if (!isActive() || event.getCinematicCameraEnabled()) return;
        double scaled = event.getMouseSensitivity() * 0.6 + 0.2;
        event.setMouseSensitivity((scaled * Math.cbrt(SENSITIVITY) - 0.2) / 0.6);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderHand(RenderHandEvent event) {
        float shown = OWPoseMath.smoothStep(Mth.lerp(event.getPartialTick(), raiseO, raise));
        LocalPlayer player = Minecraft.getInstance().player;
        if (shown <= 0f || player == null) return;
        if (shown > HIDE_HAND) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getItemStack().getItem() instanceof NightVisionBinocularsItem)) return;
        boolean right = (player.getMainArm() == HumanoidArm.RIGHT) == (event.getHand() == InteractionHand.MAIN_HAND);
        PoseStack poseStack = event.getPoseStack();
        poseStack.translate((right ? -0.5f : 0.5f) * shown, 0.42f * shown, 0.12f * shown);
    }
}
