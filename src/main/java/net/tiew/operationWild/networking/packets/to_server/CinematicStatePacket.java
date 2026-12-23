package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematicSessions;

public record CinematicStatePacket(int id, int state) implements CustomPacketPayload {

    public static final int LOADING = 0;
    public static final int PLAYING = 1;
    public static final int FINISHED = 2;

    public static final CustomPacketPayload.Type<CinematicStatePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "cinematic_state"));

    public static final StreamCodec<FriendlyByteBuf, CinematicStatePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CinematicStatePacket::id,
            ByteBufCodecs.VAR_INT, CinematicStatePacket::state,
            CinematicStatePacket::new
    );

    @Override
    public CustomPacketPayload.Type<CinematicStatePacket> type() {
        return TYPE;
    }

    public static void handle(CinematicStatePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) OWCinematicSessions.onClientState(player, packet.id(), packet.state());
        });
    }
}
