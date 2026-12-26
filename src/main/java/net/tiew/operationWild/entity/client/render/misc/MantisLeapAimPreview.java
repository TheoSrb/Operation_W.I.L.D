package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.item.custom.DoubleMantisBladeItem;

public final class MantisLeapAimPreview {

    private static final float[] TARGET = {0.55f, 0.85f, 0.3f};
    private static final float ALPHA = 0.85f;

    private MantisLeapAimPreview() {}

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (mc.level == null || player == null || mc.options.hideGui || !DoubleMantisBladeItem.isStalking(player)) return;
        int charge = player.getTicksUsingItem();
        if (charge < DoubleMantisBladeItem.MIN_CHARGE_TICKS) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float power = DoubleMantisBladeItem.power(charge);
        LivingEntity prey = DoubleMantisBladeItem.findPrey(player, power);
        if (prey == null) return;
        AABB box = prey.getBoundingBox().move(prey.getPosition(partialTick).subtract(prey.position()));

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        FennecPounceAimPreview.boxEdges(buffer, event.getPoseStack().last().pose(), event.getCamera().getPosition(), box.inflate(0.05), TARGET, ALPHA);
        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }
}
