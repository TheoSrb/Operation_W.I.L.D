package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerCloseLoopMixin {

    @Unique
    private static final long OW_UNLOAD_BUDGET_NANOS = 20_000_000L;

    @Unique
    private static final long OW_TASK_BUDGET_NANOS = 20_000_000L;

    @WrapOperation(method = "stopServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;tick(Ljava/util/function/BooleanSupplier;Z)V"))
    private void owBoundUnloadLoop(ServerChunkCache cache, BooleanSupplier hasTime, boolean tickChunks, Operation<Void> original) {
        long unloadDeadline = System.nanoTime() + OW_UNLOAD_BUDGET_NANOS;
        BooleanSupplier bounded = () -> System.nanoTime() < unloadDeadline && hasTime.getAsBoolean();
        original.call(cache, bounded, tickChunks);
        long taskDeadline = System.nanoTime() + OW_TASK_BUDGET_NANOS;
        while (System.nanoTime() < taskDeadline && cache.pollTask()) {
            Thread.onSpinWait();
        }
    }
}
