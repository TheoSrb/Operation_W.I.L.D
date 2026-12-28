package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.tiew.operationWild.entity.misc.PrimitiveSpearProjectileEntity;

public class ThrownSpearRenderer<T extends PrimitiveSpearProjectileEntity> extends EntityRenderer<T> {

    private static final float TIP_OVERSHOOT = 0.2f;
    private static final float TIP_HEIGHT = 0.95f;

    private final ItemRenderer itemRenderer;
    private final ItemStack plain;
    private final ItemStack enchanted;

    public ThrownSpearRenderer(EntityRendererProvider.Context context, ItemLike item) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.plain = new ItemStack(item);
        this.enchanted = new ItemStack(item);
        this.enchanted.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) - 90.0f));
        poseStack.translate(0.0f, TIP_OVERSHOOT - TIP_HEIGHT, 0.0f);
        this.itemRenderer.renderStatic(entity.isFoil() ? this.enchanted : this.plain, ItemDisplayContext.NONE, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
