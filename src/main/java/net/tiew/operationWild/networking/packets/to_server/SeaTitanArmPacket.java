package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;

public record SeaTitanArmPacket(boolean right, boolean pressed) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SeaTitanArmPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan_arm"));

    public static final StreamCodec<ByteBuf, SeaTitanArmPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SeaTitanArmPacket::right,
            ByteBufCodecs.BOOL, SeaTitanArmPacket::pressed,
            SeaTitanArmPacket::new);

    @Override
    public CustomPacketPayload.Type<SeaTitanArmPacket> type() {
        return TYPE;
    }

    public static void handle(SeaTitanArmPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player().getVehicle() instanceof SeaTitanEntity titan) || titan.getControllingPassenger() != context.player()) return;
            if (packet.pressed()) titan.pressArm(packet.right());
            else titan.releaseArm(packet.right());
        });
    }
}
