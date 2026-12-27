package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LightTexture;
import net.tiew.operationWild.client.OWSpeciesPassivesClient;
import net.tiew.operationWild.event.OWFogEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
public abstract class AbyssalVisionLightMixin {

    @Unique
    private static float ow$boost() {
        return Math.max(OWSpeciesPassivesClient.abyssalLight(), Math.max(OWFogEvents.scarletLight(), OWFogEvents.abyssLight()));
    }

    @ModifyExpressionValue(method = "updateLightTexture(F)V", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getWaterVision()F"))
    private float ow$abyssalWaterVision(float original) {
        float boost = ow$boost();
        if (boost <= 0f) return original;
        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && player.hasEffect(net.minecraft.world.effect.MobEffects.CONDUIT_POWER)) return original;
        return boost;
    }

    @ModifyExpressionValue(method = "updateLightTexture(F)V", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z", ordinal = 1))
    private boolean ow$abyssalConduit(boolean original) {
        return original || ow$boost() > 0f;
    }
}
