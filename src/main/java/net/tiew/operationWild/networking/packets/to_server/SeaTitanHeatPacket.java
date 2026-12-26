package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;

public record SeaTitanHeatPacket(int percent, boolean overheated) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SeaTitanHeatPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan_heat"));

    public static final StreamCodec<ByteBuf, SeaTitanHeatPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SeaTitanHeatPacket::percent,
            ByteBufCodecs.BOOL, SeaTitanHeatPacket::overheated,
            SeaTitanHeatPacket::new);

    @Override
    public CustomPacketPayload.Type<SeaTitanHeatPacket> type() {
        return TYPE;
    }

    public static void handle(SeaTitanHeatPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof SeaTitanEntity titan && titan.getControllingPassenger() == context.player()) {
                titan.receiveHeat(packet.percent(), packet.overheated());
            }
        });
    }
}
