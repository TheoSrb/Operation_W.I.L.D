package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record TranceSyncPacket(int entityId, int ticks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TranceSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "trance_sync"));

    public static final StreamCodec<FriendlyByteBuf, TranceSyncPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, TranceSyncPacket::entityId,
                    ByteBufCodecs.VAR_INT, TranceSyncPacket::ticks,
                    TranceSyncPacket::new
            );

    @Override
    public CustomPacketPayload.Type<TranceSyncPacket> type() {
        return TYPE;
    }

    public static void handle(TranceSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.OWTranceClient.receive(packet.entityId(), packet.ticks()));
    }
}
