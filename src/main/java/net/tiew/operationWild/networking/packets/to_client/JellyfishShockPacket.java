package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record JellyfishShockPacket(int jellyfishId, boolean jolt) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<JellyfishShockPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "jellyfish_shock"));

    public static final StreamCodec<FriendlyByteBuf, JellyfishShockPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, JellyfishShockPacket::jellyfishId,
                    ByteBufCodecs.BOOL, JellyfishShockPacket::jolt,
                    JellyfishShockPacket::new
            );

    @Override
    public CustomPacketPayload.Type<JellyfishShockPacket> type() {
        return TYPE;
    }

    public static void handle(JellyfishShockPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.JellyfishShockClient.receive(packet.jellyfishId(), packet.jolt()));
    }
}
