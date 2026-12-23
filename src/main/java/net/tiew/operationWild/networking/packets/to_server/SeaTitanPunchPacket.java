package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;

public record SeaTitanPunchPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SeaTitanPunchPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan_punch"));

    public static final StreamCodec<FriendlyByteBuf, SeaTitanPunchPacket> STREAM_CODEC = StreamCodec.unit(new SeaTitanPunchPacket());

    @Override
    public CustomPacketPayload.Type<SeaTitanPunchPacket> type() {
        return TYPE;
    }

    public static void handle(SeaTitanPunchPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof SeaTitanEntity titan && titan.getControllingPassenger() == context.player()) {
                titan.punch();
            }
        });
    }
}
