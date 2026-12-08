package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record MoleMoundPacket(double x, double y, double z, int state) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoleMoundPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "mole_mound"));

    public static final StreamCodec<FriendlyByteBuf, MoleMoundPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, MoleMoundPacket::x,
                    ByteBufCodecs.DOUBLE, MoleMoundPacket::y,
                    ByteBufCodecs.DOUBLE, MoleMoundPacket::z,
                    ByteBufCodecs.VAR_INT, MoleMoundPacket::state,
                    MoleMoundPacket::new
            );

    public MoleMoundPacket(Vec3 at, int state) {
        this(at.x, at.y, at.z, state);
    }

    @Override
    public CustomPacketPayload.Type<MoleMoundPacket> type() {
        return TYPE;
    }

    public static void handle(MoleMoundPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.entity.client.render.misc.MoleMoundRenderer.receive(
                new Vec3(packet.x(), packet.y(), packet.z()), packet.state()));
    }
}
