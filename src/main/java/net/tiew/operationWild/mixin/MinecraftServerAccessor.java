package net.tiew.operationWild.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.Executor;

@Mixin(MinecraftServer.class)
public interface MinecraftServerAccessor {

    @Accessor("executor")
    Executor ow$getExecutor();

    @Accessor("storageSource")
    LevelStorageSource.LevelStorageAccess ow$getStorage();
}
