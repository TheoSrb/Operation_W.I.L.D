package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;

public record WhaleVoyagePacket(int whaleId, int action, int first, int second) implements CustomPacketPayload {

    public static final int ACTION_OPEN_CHART = 0;
    public static final int ACTION_CANCEL = 1;
    public static final int ACTION_TARGET = 2;

    public WhaleVoyagePacket(int whaleId, int action) {
        this(whaleId, action, 0, 0);
    }

    public static final CustomPacketPayload.Type<WhaleVoyagePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "whale_voyage"));

    public static final StreamCodec<FriendlyByteBuf, WhaleVoyagePacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, WhaleVoyagePacket::whaleId,
                    ByteBufCodecs.VAR_INT, WhaleVoyagePacket::action,
                    ByteBufCodecs.INT, WhaleVoyagePacket::first,
                    ByteBufCodecs.INT, WhaleVoyagePacket::second,
                    WhaleVoyagePacket::new
            );

    @Override
    public CustomPacketPayload.Type<WhaleVoyagePacket> type() {
        return TYPE;
    }

    public static void handle(WhaleVoyagePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!(player.level().getEntity(packet.whaleId()) instanceof WhaleEntity whale) || !whale.isVoyageCaptain(player)) return;
            if (packet.action() == ACTION_OPEN_CHART) whale.sendVoyageChart(player, packet.first(), packet.second());
            else if (packet.action() == ACTION_CANCEL) whale.stopVoyage("ow.whale.voyage.cancelled");
            else if (packet.action() == ACTION_TARGET) whale.setVoyageTarget(player, packet.first(), packet.second());
        });
    }
}
