package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

import java.util.List;

public record MoleOreSensePacket(List<BlockPos> ores, int ticks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoleOreSensePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "mole_ore_sense"));

    public static final StreamCodec<FriendlyByteBuf, MoleOreSensePacket> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), MoleOreSensePacket::ores,
                    ByteBufCodecs.VAR_INT, MoleOreSensePacket::ticks,
                    MoleOreSensePacket::new
            );

    @Override
    public CustomPacketPayload.Type<MoleOreSensePacket> type() {
        return TYPE;
    }

    public static void handle(MoleOreSensePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.entity.client.render.misc.MoleOreSenseRenderer.receive(packet.ores(), packet.ticks()));
    }
}
