package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import org.joml.Quaternionf;

public record MantisClingPacket(int mode, Quaternionf orientation, int event) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MantisClingPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "mantis_cling"));

    public static final StreamCodec<FriendlyByteBuf, MantisClingPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, MantisClingPacket::mode,
                    ByteBufCodecs.QUATERNIONF, MantisClingPacket::orientation,
                    ByteBufCodecs.VAR_INT, MantisClingPacket::event,
                    MantisClingPacket::new
            );

    @Override
    public CustomPacketPayload.Type<MantisClingPacket> type() {
        return TYPE;
    }

    public static void handle(MantisClingPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!(player.getVehicle() instanceof PrayingMantisEntity mantis)) return;
            if (mantis.getControllingPassenger() != player) return;
            mantis.receiveCling(packet.mode(), packet.orientation(), packet.event());
        });
    }
}
