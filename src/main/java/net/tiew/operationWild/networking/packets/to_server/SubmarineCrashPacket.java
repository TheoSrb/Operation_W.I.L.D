package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.Submarine;

public record SubmarineCrashPacket(float impactSpeed) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SubmarineCrashPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "submarine_crash"));

    public static final StreamCodec<ByteBuf, SubmarineCrashPacket> STREAM_CODEC = ByteBufCodecs.FLOAT.map(SubmarineCrashPacket::new, SubmarineCrashPacket::impactSpeed);

    @Override
    public CustomPacketPayload.Type<SubmarineCrashPacket> type() {
        return TYPE;
    }

    public static void handle(SubmarineCrashPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof Submarine submarine && submarine.getControllingPassenger() == context.player()) {
                submarine.crash(packet.impactSpeed());
            }
        });
    }
}
