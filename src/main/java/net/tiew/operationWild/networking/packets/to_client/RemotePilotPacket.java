package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientHooks;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;

public record RemotePilotPacket(int action, int vultureId, double x, double y, double z, float yaw, float linkRange, int reason) implements CustomPacketPayload {

    public static final int START = 0;
    public static final int CORRECT = 1;
    public static final int END = 2;

    public static final int END_RETURN = 0;
    public static final int END_LINK_BROKEN = 1;
    public static final int END_VULTURE_DEAD = 2;
    public static final int END_BODY_DEAD = 3;
    public static final int END_RECALL = 4;

    public static final CustomPacketPayload.Type<RemotePilotPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "remote_pilot"));

    public static final StreamCodec<FriendlyByteBuf, RemotePilotPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.action);
                buf.writeVarInt(packet.vultureId);
                buf.writeDouble(packet.x);
                buf.writeDouble(packet.y);
                buf.writeDouble(packet.z);
                buf.writeFloat(packet.yaw);
                buf.writeFloat(packet.linkRange);
                buf.writeVarInt(packet.reason);
            },
            buf -> new RemotePilotPacket(buf.readVarInt(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readFloat(), buf.readFloat(), buf.readVarInt())
    );

    public static RemotePilotPacket start(VultureEntity vulture, float linkRange) {
        return of(START, vulture, linkRange, 0);
    }

    public static RemotePilotPacket correction(VultureEntity vulture) {
        return of(CORRECT, vulture, 0f, 0);
    }

    public static RemotePilotPacket end(VultureEntity vulture, int reason) {
        return of(END, vulture, 0f, reason);
    }

    private static RemotePilotPacket of(int action, VultureEntity vulture, float linkRange, int reason) {
        return new RemotePilotPacket(action, vulture.getId(), vulture.getX(), vulture.getY(), vulture.getZ(), vulture.getYRot(), linkRange, reason);
    }

    @Override
    public CustomPacketPayload.Type<RemotePilotPacket> type() {
        return TYPE;
    }

    public static void handle(RemotePilotPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWClientHooks.handleRemotePilot(packet));
    }
}
