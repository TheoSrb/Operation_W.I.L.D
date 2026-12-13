package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

import java.io.ByteArrayOutputStream;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public record WhaleChartCellsPacket(int whaleId, int stamp, int revision, int x0, int z0, int width, int height, byte[] packed) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<WhaleChartCellsPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "whale_chart_cells"));

    public static final StreamCodec<FriendlyByteBuf, WhaleChartCellsPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.whaleId());
                buf.writeVarInt(packet.stamp());
                buf.writeVarInt(packet.revision());
                buf.writeVarInt(packet.x0());
                buf.writeVarInt(packet.z0());
                buf.writeVarInt(packet.width());
                buf.writeVarInt(packet.height());
                buf.writeByteArray(packet.packed());
            },
            buf -> new WhaleChartCellsPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readByteArray(1 << 20))
    );

    public static WhaleChartCellsPacket of(int whaleId, int stamp, int revision, int x0, int z0, int width, int height, byte[] cells) {
        Deflater deflater = new Deflater(Deflater.BEST_SPEED);
        deflater.setInput(cells);
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(64, cells.length / 8));
        byte[] buffer = new byte[4096];
        while (!deflater.finished()) out.write(buffer, 0, deflater.deflate(buffer));
        deflater.end();
        return new WhaleChartCellsPacket(whaleId, stamp, revision, x0, z0, width, height, out.toByteArray());
    }

    public byte[] cells() {
        int length = this.width * this.height;
        if (this.width <= 0 || this.height <= 0 || length > (1 << 22)) return null;
        Inflater inflater = new Inflater();
        inflater.setInput(this.packed);
        byte[] cells = new byte[length];
        try {
            int read = 0;
            while (read < length && !inflater.finished()) {
                int count = inflater.inflate(cells, read, length - read);
                if (count == 0 && (inflater.needsInput() || inflater.needsDictionary())) break;
                read += count;
            }
            return read == length ? cells : null;
        } catch (DataFormatException e) {
            return null;
        } finally {
            inflater.end();
        }
    }

    @Override
    public CustomPacketPayload.Type<WhaleChartCellsPacket> type() {
        return TYPE;
    }

    public static void handle(WhaleChartCellsPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.OWClientHooks.receiveWhaleChartCells(packet));
    }
}
