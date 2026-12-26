package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;

public record SeaTitanDoubleJumpPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SeaTitanDoubleJumpPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan_double_jump"));

    public static final StreamCodec<ByteBuf, SeaTitanDoubleJumpPacket> STREAM_CODEC = StreamCodec.unit(new SeaTitanDoubleJumpPacket());

    @Override
    public CustomPacketPayload.Type<SeaTitanDoubleJumpPacket> type() {
        return TYPE;
    }

    public static void handle(SeaTitanDoubleJumpPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof SeaTitanEntity titan && titan.getControllingPassenger() == context.player()) {
                titan.doubleJump();
            }
        });
    }
}
