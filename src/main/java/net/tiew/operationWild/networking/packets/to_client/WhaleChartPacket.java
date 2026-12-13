package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record WhaleChartPacket(int whaleId, int originX, int originZ, int stamp, int revision, boolean voyaging,
                               int targetX, int targetZ, int[] route, boolean sounding, boolean update) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<WhaleChartPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "whale_chart"));

    public static final StreamCodec<FriendlyByteBuf, WhaleChartPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.whaleId());
                buf.writeInt(packet.originX());
                buf.writeInt(packet.originZ());
                buf.writeVarInt(packet.stamp());
                buf.writeVarInt(packet.revision());
                buf.writeBoolean(packet.voyaging());
                buf.writeInt(packet.targetX());
                buf.writeInt(packet.targetZ());
                buf.writeVarIntArray(packet.route());
                buf.writeBoolean(packet.sounding());
                buf.writeBoolean(packet.update());
            },
            buf -> new WhaleChartPacket(buf.readVarInt(), buf.readInt(), buf.readInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readBoolean(), buf.readInt(), buf.readInt(), buf.readVarIntArray(), buf.readBoolean(), buf.readBoolean())
    );

    @Override
    public CustomPacketPayload.Type<WhaleChartPacket> type() {
        return TYPE;
    }

    public static void handle(WhaleChartPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.OWClientHooks.openWhaleChart(packet));
    }
}
