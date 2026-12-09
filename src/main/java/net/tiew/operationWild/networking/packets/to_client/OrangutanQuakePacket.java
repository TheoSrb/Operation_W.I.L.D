package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record OrangutanQuakePacket(double x, double y, double z, float dirX, float dirZ, float radius, int mode) implements CustomPacketPayload {

    public static final int WAVE = 0;
    public static final int RING = 1;

    public static final CustomPacketPayload.Type<OrangutanQuakePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "orangutan_quake"));

    public static final StreamCodec<FriendlyByteBuf, OrangutanQuakePacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeDouble(packet.x());
                buf.writeDouble(packet.y());
                buf.writeDouble(packet.z());
                buf.writeFloat(packet.dirX());
                buf.writeFloat(packet.dirZ());
                buf.writeFloat(packet.radius());
                buf.writeVarInt(packet.mode());
            },
            buf -> new OrangutanQuakePacket(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt()));

    @Override
    public CustomPacketPayload.Type<OrangutanQuakePacket> type() {
        return TYPE;
    }

    public static void handle(OrangutanQuakePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.entity.client.render.misc.OrangutanQuakeRenderer.receive(packet));
    }
}
