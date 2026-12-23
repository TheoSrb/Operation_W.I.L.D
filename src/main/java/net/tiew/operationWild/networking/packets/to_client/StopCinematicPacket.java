package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientHooks;

public record StopCinematicPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StopCinematicPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "stop_cinematic"));

    public static final StreamCodec<FriendlyByteBuf, StopCinematicPacket> STREAM_CODEC = StreamCodec.unit(new StopCinematicPacket());

    @Override
    public CustomPacketPayload.Type<StopCinematicPacket> type() {
        return TYPE;
    }

    public static void handle(StopCinematicPacket packet, IPayloadContext context) {
        context.enqueueWork(OWClientHooks::stopCinematic);
    }
}
