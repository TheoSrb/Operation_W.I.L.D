package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record ChameleonBalmSyncPacket(int entityId, boolean hidden) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ChameleonBalmSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "chameleon_balm_sync"));

    public static final StreamCodec<FriendlyByteBuf, ChameleonBalmSyncPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, ChameleonBalmSyncPacket::entityId,
                    ByteBufCodecs.BOOL, ChameleonBalmSyncPacket::hidden,
                    ChameleonBalmSyncPacket::new
            );

    @Override
    public CustomPacketPayload.Type<ChameleonBalmSyncPacket> type() {
        return TYPE;
    }

    public static void handle(ChameleonBalmSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.OWChameleonBalmClient.receive(packet.entityId(), packet.hidden()));
    }
}
