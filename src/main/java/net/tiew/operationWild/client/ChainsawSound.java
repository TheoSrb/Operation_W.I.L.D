package net.tiew.operationWild.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.sound.OWSounds;

@OnlyIn(Dist.CLIENT)
public class ChainsawSound extends AbstractTickableSoundInstance {

    private static final float VOLUME = 0.7f;
    private static final float LOW_PITCH = 0.5f;
    private static final float REV_PITCH = 0.32f;

    private final Player player;

    public ChainsawSound(Player player) {
        super(OWSounds.CHAINSAW_ENGINE.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0f;
        this.pitch = LOW_PITCH;
        follow();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (player.isRemoved() || !ChainsawClient.hasEngine(player)) {
            stop();
            return;
        }
        float power = ChainsawClient.power(player, 1.0f);
        volume = VOLUME * power;
        pitch = LOW_PITCH + REV_PITCH * power + (random.nextFloat() - 0.5f) * 0.03f;
        follow();
    }

    private void follow() {
        x = player.getX();
        y = player.getY() + 1.0;
        z = player.getZ();
    }
}
