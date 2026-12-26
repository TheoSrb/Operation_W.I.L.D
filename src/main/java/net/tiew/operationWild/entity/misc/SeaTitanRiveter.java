package net.tiew.operationWild.entity.misc;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;

final class SeaTitanRiveter {

    private static final int SPIN_UP_TICKS = 20;
    static final int SHOT_INTERVAL = 4;
    private static final int MOTOR_SOUND_INTERVAL = 6;
    private static final int EMPTY_CLICK_INTERVAL = 10;

    private final SeaTitanEntity titan;
    private final boolean right;
    private int spinTicks;
    private boolean warned;

    SeaTitanRiveter(SeaTitanEntity titan, boolean right) {
        this.titan = titan;
        this.right = right;
    }

    void tick(@Nullable ServerPlayer pilot) {
        if (pilot == null) {
            spinTicks = 0;
            warned = false;
            titan.publishFiring(right, false);
            return;
        }
        if (spinTicks % MOTOR_SOUND_INTERVAL == 0) {
            float whirl = Math.min(1.0f, spinTicks / (float) SPIN_UP_TICKS);
            titan.playSound(SoundEvents.GRINDSTONE_USE, 0.25f + 0.1f * whirl, 1.2f + 0.8f * whirl);
        }
        if (++spinTicks <= SPIN_UP_TICKS) return;

        ItemStack rivets = titan.findAmmo(pilot, OWItems.SEATITAN_RIVET.get());
        titan.publishFiring(right, !rivets.isEmpty());
        if (rivets.isEmpty()) {
            warn(pilot);
            return;
        }
        warned = false;
        if (spinTicks % SHOT_INTERVAL != 0) return;
        rivets.consume(1, pilot);
        titan.fireRivet(pilot, right);
    }

    private void warn(ServerPlayer pilot) {
        if (spinTicks % EMPTY_CLICK_INTERVAL == 0) titan.playSound(SoundEvents.DISPENSER_FAIL, 0.4f, 1.6f);
        if (warned) return;
        warned = true;
        pilot.displayClientMessage(Component.translatable("submarine.arm.riveter.empty"), true);
    }
}
