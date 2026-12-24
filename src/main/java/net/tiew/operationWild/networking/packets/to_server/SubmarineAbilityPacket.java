package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.Submarine;

public record SubmarineAbilityPacket(int slot) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SubmarineAbilityPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "submarine_ability"));

    public static final StreamCodec<ByteBuf, SubmarineAbilityPacket> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(SubmarineAbilityPacket::new, SubmarineAbilityPacket::slot);

    @Override
    public CustomPacketPayload.Type<SubmarineAbilityPacket> type() {
        return TYPE;
    }

    public static void handle(SubmarineAbilityPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof Submarine submarine && submarine.getControllingPassenger() == context.player()) {
                submarine.useAbility(packet.slot());
            }
        });
    }
}
