package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.core.OWUtils;

public record OWRunningPacket(boolean isSprintKeyDown) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OWRunningPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ow_running_packet"));

    public static final StreamCodec<FriendlyByteBuf, OWRunningPacket> STREAM_CODEC =
            StreamCodec.composite(
                    StreamCodec.of(
                            (buf, value) -> buf.writeBoolean(value),
                            buf -> buf.readBoolean()
                    ),
                    OWRunningPacket::isSprintKeyDown,
                    OWRunningPacket::new
            );

    @Override
    public CustomPacketPayload.Type<OWRunningPacket> type() {
        return TYPE;
    }

    private static final java.util.Set<java.util.UUID> TIRED_NOTIFIED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public static void handle(OWRunningPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                net.tiew.operationWild.entity.animals.flying.VultureEntity piloted = net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(player);
                Entity entity = piloted != null ? piloted : player.getRootVehicle();

                if (entity instanceof OWEntity owEntity) {
                    if (piloted == null && owEntity.getPassengers().indexOf(player) != 0) return;

                    float vitalEnergyRestant = (float) (owEntity.getVitalEnergy() / owEntity.getVitalEnergyCapacity());

                    if (owEntity.hasReachedEnergyLimit() && vitalEnergyRestant <= 0.8f) {
                        owEntity.setHasReachedEnergyLimit(false);
                    }

                    boolean canSprint = true;
                    if (owEntity.hasReachedEnergyLimit()) {
                        canSprint = false;
                    }

                    if (vitalEnergyRestant >= 1.0f) {
                        owEntity.setHasReachedEnergyLimit(true);
                        canSprint = false;

                        if (TIRED_NOTIFIED.add(player.getUUID())) {
                            OWUtils.showMessage(player, Component.translatable("tooltip.entityIsTired", entity.getType().getDescription()), 0xd2c7e8, false);
                        }
                    }

                    if (canSprint && entity.getRandom().nextInt(3) == 0) TIRED_NOTIFIED.remove(player.getUUID());

                    owEntity.canShowVitalEnergyLack = !canSprint;

                    if (owEntity.isChargingAttack) canSprint = false;

                    if (canSprint && packet.isSprintKeyDown() && owEntity.getVitalEnergy() < owEntity.getVitalEnergyCapacity() && owEntity.isRideEquipped()
                            && owEntity.getControllingPassenger() != null
                            && (piloted != null ? piloted.getPilotForward() > 0 : owEntity.getControllingPassenger().zza > 0
                                    || owEntity.ridesEvenlyAllWays() && (owEntity.getControllingPassenger().zza != 0 || owEntity.getControllingPassenger().xxa != 0))) {
                        owEntity.setRunning(true);
                        owEntity.setAcceleration(owEntity.getAcceleration() + owEntity.sprintAccelerationMultiplier());
                    } else {
                        owEntity.setRunning(false);
                        owEntity.setAcceleration(0);
                    }
                }
            }
        });
    }
}