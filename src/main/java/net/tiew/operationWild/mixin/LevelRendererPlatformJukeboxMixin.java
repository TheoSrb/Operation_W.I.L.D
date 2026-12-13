package net.tiew.operationWild.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.platform.OWPlatformJukeboxSound;
import net.tiew.operationWild.entity.platform.OWPlatformSpace;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.Map;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererPlatformJukeboxMixin {

    @Shadow
    @Final
    private Map<BlockPos, SoundInstance> playingJukeboxSongs;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Nullable
    private ClientLevel level;

    @Shadow
    private void stopJukeboxSong(BlockPos pos) {
    }

    @Inject(method = "playJukeboxSong", at = @At("HEAD"), cancellable = true)
    private void ow$playOnPlatform(Holder<JukeboxSong> song, BlockPos pos, CallbackInfo ci) {
        if (level == null || !OWPlatformSpace.isVoidY(pos.getY())) return;
        ci.cancel();
        stopJukeboxSong(pos);
        Vec3 world = OWPlatformSpace.toWorld(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (world == null) return;
        JukeboxSong value = song.value();
        SoundInstance sound = new OWPlatformJukeboxSound(value.soundEvent().value(), pos, world);
        playingJukeboxSongs.put(pos.immutable(), sound);
        minecraft.getSoundManager().play(sound);
        minecraft.gui.setNowPlaying(value.description());
    }
}
