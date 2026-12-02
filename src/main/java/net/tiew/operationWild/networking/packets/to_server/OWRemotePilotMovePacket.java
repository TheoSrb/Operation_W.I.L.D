package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWRemotePilots;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;

public record OWRemotePilotMovePacket(Vec3 position, float yaw, float headYaw, float pitch, boolean onGround,
                                      float forward, float strafe, float lookYaw, float lookPitch) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OWRemotePilotMovePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "remote_pilot_move"));

    public static final StreamCodec<FriendlyByteBuf, OWRemotePilotMovePacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVec3(packet.position);
                buf.writeFloat(packet.yaw);
                buf.writeFloat(packet.headYaw);
                buf.writeFloat(packet.pitch);
                buf.writeBoolean(packet.onGround);
                buf.writeFloat(packet.forward);
                buf.writeFloat(packet.strafe);
                buf.writeFloat(packet.lookYaw);
                buf.writeFloat(packet.lookPitch);
            },
            buf -> new OWRemotePilotMovePacket(buf.readVec3(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat())
    );

    @Override
    public CustomPacketPayload.Type<OWRemotePilotMovePacket> type() {
        return TYPE;
    }

    private boolean isFinite() {
        return Float.isFinite(yaw) && Float.isFinite(headYaw) && Float.isFinite(pitch) && Float.isFinite(forward)
                && Float.isFinite(strafe) && Float.isFinite(lookYaw) && Float.isFinite(lookPitch);
    }

    public static void handle(OWRemotePilotMovePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || !packet.isFinite()) return;
            VultureEntity vulture = OWRemotePilots.pilotedBy(player);
            if (vulture == null) return;
            vulture.acceptPilotMove(player, packet.position(), packet.yaw(), packet.headYaw(), packet.pitch(), packet.onGround(),
                    packet.forward(), packet.strafe(), packet.lookYaw(), packet.lookPitch());
        });
    }
}
