package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.platform.OWPlatformOccupants;

public record PlatformStandPacket(int carrierId, float x, float y, float z, float yaw, float headYaw) implements CustomPacketPayload {

    public static final Type<PlatformStandPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "platform_stand"));

    public static final StreamCodec<FriendlyByteBuf, PlatformStandPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.carrierId());
                buf.writeFloat(packet.x());
                buf.writeFloat(packet.y());
                buf.writeFloat(packet.z());
                buf.writeFloat(packet.yaw());
                buf.writeFloat(packet.headYaw());
            },
            buf -> new PlatformStandPacket(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat()));

    @Override
    public Type<PlatformStandPacket> type() {
        return TYPE;
    }

    public static void handle(PlatformStandPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) OWPlatformOccupants.reportStand(player, packet);
        });
    }
}
