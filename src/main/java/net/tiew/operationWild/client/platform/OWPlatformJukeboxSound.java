package net.tiew.operationWild.client.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.platform.OWPlatformSpace;

public class OWPlatformJukeboxSound extends AbstractTickableSoundInstance {

    private final BlockPos voidPos;

    public OWPlatformJukeboxSound(SoundEvent sound, BlockPos voidPos, Vec3 world) {
        super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.voidPos = voidPos.immutable();
        this.volume = 4.0F;
        this.pitch = 1.0F;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        this.x = world.x;
        this.y = world.y;
        this.z = world.z;
    }

    @Override
    public void tick() {
        Level level = Minecraft.getInstance().level;
        Vec3 world = level == null ? null : OWPlatformSpace.toWorld(level, voidPos.getX() + 0.5, voidPos.getY() + 0.5, voidPos.getZ() + 0.5);
        if (world == null) {
            stop();
            return;
        }
        BlockState state = level.getBlockState(voidPos);
        if (!(state.getBlock() instanceof JukeboxBlock) || !state.getValue(JukeboxBlock.HAS_RECORD)) {
            stop();
            return;
        }
        this.x = world.x;
        this.y = world.y;
        this.z = world.z;
    }
}
