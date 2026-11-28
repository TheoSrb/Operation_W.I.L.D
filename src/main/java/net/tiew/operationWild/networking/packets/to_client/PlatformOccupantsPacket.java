package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.platform.OWPlatformOccupants;

import java.util.ArrayList;
import java.util.List;

public record PlatformOccupantsPacket(int carrierId, List<OWPlatformOccupants.Occupant> occupants) implements CustomPacketPayload {

    public static final Type<PlatformOccupantsPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "platform_occupants"));

    public static final StreamCodec<FriendlyByteBuf, PlatformOccupantsPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.carrierId());
                buf.writeVarInt(packet.occupants().size());
                for (OWPlatformOccupants.Occupant occupant : packet.occupants()) {
                    buf.writeVarInt(occupant.entityId());
                    buf.writeFloat(occupant.x());
                    buf.writeFloat(occupant.y());
                    buf.writeFloat(occupant.z());
                    buf.writeFloat(occupant.yaw());
                    buf.writeFloat(occupant.headYaw());
                }
            },
            buf -> {
                int carrierId = buf.readVarInt();
                int count = Math.min(buf.readVarInt(), 256);
                List<OWPlatformOccupants.Occupant> occupants = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    occupants.add(new OWPlatformOccupants.Occupant(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                            buf.readFloat(), buf.readFloat()));
                }
                return new PlatformOccupantsPacket(carrierId, occupants);
            });

    @Override
    public Type<PlatformOccupantsPacket> type() {
        return TYPE;
    }

    public static void handle(PlatformOccupantsPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() == null) return;
            OWPlatformOccupants.receive(context.player().level(), packet.carrierId(), packet.occupants());
        });
    }
}
