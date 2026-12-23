package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerExpeditionKeepInventoryMixin {

    @WrapOperation(method = "restoreFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean ow$restoreInventoryFromExpedition(GameRules rules, GameRules.Key<GameRules.BooleanValue> key,
                                                      Operation<Boolean> original, @Local(argsOnly = true) ServerPlayer that) {
        return original.call(rules, key) || that.level().dimension().equals(OWDimensions.EXPEDITION);
    }
}
