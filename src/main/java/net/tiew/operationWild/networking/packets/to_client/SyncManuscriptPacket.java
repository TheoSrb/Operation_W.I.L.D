package net.tiew.operationWild.networking.packets.to_client;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.manuscript.OWFoundNote;
import net.tiew.operationWild.manuscript.OWManuscriptCompanion;
import net.tiew.operationWild.manuscript.OWManuscriptPage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record SyncManuscriptPacket(Map<String, OWManuscriptPage> pages, List<OWManuscriptCompanion> companions, Finds finds,
                                   List<String> news, Map<String, List<ResourceLocation>> habitats, int saddles) implements CustomPacketPayload {

    public static final Type<SyncManuscriptPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sync_manuscript"));

    private static final StreamCodec<ByteBuf, List<String>> STRINGS = ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list());

    public record Finds(List<String> bosses, List<ResourceLocation> biomes, List<String> vehicles, List<ResourceLocation> upgrades,
                        List<OWFoundNote> notes) {
        private static final StreamCodec<ByteBuf, Finds> STREAM_CODEC = StreamCodec.composite(
                STRINGS, Finds::bosses,
                ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), Finds::biomes,
                STRINGS, Finds::vehicles,
                ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), Finds::upgrades,
                OWFoundNote.STREAM_CODEC.apply(ByteBufCodecs.list()), Finds::notes,
                Finds::new);
    }

    public static final StreamCodec<ByteBuf, SyncManuscriptPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, OWManuscriptPage.STREAM_CODEC), SyncManuscriptPacket::pages,
            OWManuscriptCompanion.STREAM_CODEC.apply(ByteBufCodecs.list()), SyncManuscriptPacket::companions,
            Finds.STREAM_CODEC, SyncManuscriptPacket::finds,
            STRINGS, SyncManuscriptPacket::news,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list())), SyncManuscriptPacket::habitats,
            ByteBufCodecs.VAR_INT, SyncManuscriptPacket::saddles,
            SyncManuscriptPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncManuscriptPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWClientManuscript.receive(packet));
    }
}
