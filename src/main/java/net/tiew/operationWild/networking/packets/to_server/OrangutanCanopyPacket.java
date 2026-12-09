package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;

public record OrangutanCanopyPacket(int mode, float face, int event) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OrangutanCanopyPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "orangutan_canopy"));

    public static final StreamCodec<FriendlyByteBuf, OrangutanCanopyPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, OrangutanCanopyPacket::mode,
                    ByteBufCodecs.FLOAT, OrangutanCanopyPacket::face,
                    ByteBufCodecs.VAR_INT, OrangutanCanopyPacket::event,
                    OrangutanCanopyPacket::new
            );

    @Override
    public CustomPacketPayload.Type<OrangutanCanopyPacket> type() {
        return TYPE;
    }

    public static void handle(OrangutanCanopyPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!(player.getVehicle() instanceof OrangutanEntity orangutan)) return;
            if (orangutan.getControllingPassenger() != player) return;
            orangutan.receiveCanopyState(packet.mode(), packet.face(), packet.event());
        });
    }
}
