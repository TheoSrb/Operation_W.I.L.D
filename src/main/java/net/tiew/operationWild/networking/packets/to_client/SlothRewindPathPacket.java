package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SlothRewind.Frame;

import java.util.ArrayList;
import java.util.List;

public record SlothRewindPathPacket(int duration, List<Frame> path) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SlothRewindPathPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_rewind_path"));

    public static final StreamCodec<FriendlyByteBuf, SlothRewindPathPacket> STREAM_CODEC =
            StreamCodec.of(SlothRewindPathPacket::write, SlothRewindPathPacket::read);

    private static void write(FriendlyByteBuf buf, SlothRewindPathPacket packet) {
        buf.writeVarInt(packet.duration);
        buf.writeVarInt(packet.path.size());
        for (Frame frame : packet.path) {
            buf.writeDouble(frame.x());
            buf.writeDouble(frame.y());
            buf.writeDouble(frame.z());
            buf.writeFloat(frame.yRot());
            buf.writeFloat(frame.xRot());
        }
    }

    private static SlothRewindPathPacket read(FriendlyByteBuf buf) {
        int duration = buf.readVarInt();
        int size = Math.min(buf.readVarInt(), 512);
        List<Frame> path = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            double x = buf.readDouble(), y = buf.readDouble(), z = buf.readDouble();
            float yRot = buf.readFloat(), xRot = buf.readFloat();
            path.add(new Frame(x, y, z, yRot, xRot, yRot, yRot));
        }
        return new SlothRewindPathPacket(duration, path);
    }

    @Override
    public CustomPacketPayload.Type<SlothRewindPathPacket> type() {
        return TYPE;
    }

    public static void handle(SlothRewindPathPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.SlothRewindClient.start(packet.duration(), packet.path()));
    }
}
