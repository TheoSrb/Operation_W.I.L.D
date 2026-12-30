package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;

public record ManuscriptActionPacket(String seen) implements CustomPacketPayload {

    private static final int MAX_LENGTH = 256;

    public static final Type<ManuscriptActionPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "manuscript_action"));

    public static final StreamCodec<ByteBuf, ManuscriptActionPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MAX_LENGTH), ManuscriptActionPacket::seen, ManuscriptActionPacket::new);

    public static ManuscriptActionPacket open() {
        return new ManuscriptActionPacket("");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ManuscriptActionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            OWManuscriptLedger ledger = OWManuscriptLedger.get(player.server);
            if (packet.seen.isEmpty()) ledger.sync(player);
            else ledger.markSeen(player, packet.seen);
        });
    }
}
