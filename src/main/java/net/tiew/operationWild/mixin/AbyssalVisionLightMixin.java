package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LightTexture;
import net.tiew.operationWild.client.OWSpeciesPassivesClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
public abstract class AbyssalVisionLightMixin {

    @ModifyExpressionValue(method = "updateLightTexture(F)V", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getWaterVision()F"))
    private float ow$abyssalWaterVision(float original) {
        float boost = OWSpeciesPassivesClient.abyssalLight();
        if (boost <= 0f) return original;
        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && player.hasEffect(net.minecraft.world.effect.MobEffects.CONDUIT_POWER)) return original;
        return boost;
    }

    @ModifyExpressionValue(method = "updateLightTexture(F)V", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z", ordinal = 1))
    private boolean ow$abyssalConduit(boolean original) {
        return original || OWSpeciesPassivesClient.abyssalLight() > 0f;
    }
}
