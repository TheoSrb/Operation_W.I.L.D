package net.tiew.operationWild.note.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.tiew.operationWild.note.AdventurerNoteBlockEntity;

public class AdventurerNoteRenderer implements BlockEntityRenderer<AdventurerNoteBlockEntity> {

    public AdventurerNoteRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AdventurerNoteBlockEntity note, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Player reader = Minecraft.getInstance().player;
        if (note.getLevel() == null || reader != null && note.isGoneFor(reader)) return;
        Minecraft.getInstance().getBlockRenderer().renderBatched(note.getBlockState(), note.getBlockPos(), note.getLevel(), poseStack,
                buffers.getBuffer(RenderType.cutout()), false, note.getLevel().random, ModelData.EMPTY, RenderType.cutout());
    }
}
