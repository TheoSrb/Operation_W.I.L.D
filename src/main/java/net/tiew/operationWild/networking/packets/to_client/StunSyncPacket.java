package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record StunSyncPacket(int entityId, int ticks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StunSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "stun_sync"));

    public static final StreamCodec<FriendlyByteBuf, StunSyncPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, StunSyncPacket::entityId,
                    ByteBufCodecs.VAR_INT, StunSyncPacket::ticks,
                    StunSyncPacket::new
            );

    @Override
    public CustomPacketPayload.Type<StunSyncPacket> type() {
        return TYPE;
    }

    public static void handle(StunSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.OWStunClient.receive(packet.entityId(), packet.ticks()));
    }
}
