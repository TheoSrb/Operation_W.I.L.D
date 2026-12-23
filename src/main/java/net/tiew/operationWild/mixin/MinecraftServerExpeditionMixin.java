package net.tiew.operationWild.mixin;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.concurrent.Executor;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerExpeditionMixin {

    @WrapOperation(method = "createLevels", at = @At(value = "NEW",
            target = "(Lnet/minecraft/server/MinecraftServer;Ljava/util/concurrent/Executor;Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;Lnet/minecraft/world/level/storage/ServerLevelData;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/dimension/LevelStem;Lnet/minecraft/server/level/progress/ChunkProgressListener;ZJLjava/util/List;ZLnet/minecraft/world/RandomSequences;)Lnet/minecraft/server/level/ServerLevel;"))
    private ServerLevel ow$mirrorOverworld(MinecraftServer server, Executor executor, LevelStorageSource.LevelStorageAccess storage,
                                           ServerLevelData data, ResourceKey<Level> dimension, LevelStem stem, ChunkProgressListener listener,
                                           boolean debug, long zoomSeed, List<CustomSpawner> spawners, boolean tickTime,
                                           RandomSequences sequences, Operation<ServerLevel> original) {
        if (OWDimensions.EXPEDITION.equals(dimension)) {
            LevelStem overworld = server.registryAccess().registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.OVERWORLD);
            if (overworld != null) stem = overworld;
            spawners = ImmutableList.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner());
        }
        return original.call(server, executor, storage, data, dimension, stem, listener, debug, zoomSeed, spawners, tickTime, sequences);
    }
}
