package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;

public record SeaTitanBoostPacket(int heading) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SeaTitanBoostPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan_boost"));

    public static final StreamCodec<ByteBuf, SeaTitanBoostPacket> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(SeaTitanBoostPacket::new, SeaTitanBoostPacket::heading);

    @Override
    public CustomPacketPayload.Type<SeaTitanBoostPacket> type() {
        return TYPE;
    }

    public static void handle(SeaTitanBoostPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof SeaTitanEntity titan && titan.getControllingPassenger() == context.player()) {
                titan.boost(packet.heading());
            }
        });
    }
}
