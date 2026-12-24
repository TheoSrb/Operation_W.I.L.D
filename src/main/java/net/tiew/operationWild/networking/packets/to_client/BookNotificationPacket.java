package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.manuscript.OWManuscriptNotice;

public record BookNotificationPacket(OWManuscriptNotice notice, String icon, Component subject) implements CustomPacketPayload {

    public static final Type<BookNotificationPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "book_notification"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BookNotificationPacket> STREAM_CODEC = StreamCodec.composite(
            OWManuscriptNotice.STREAM_CODEC, BookNotificationPacket::notice,
            ByteBufCodecs.STRING_UTF8, BookNotificationPacket::icon,
            ComponentSerialization.STREAM_CODEC, BookNotificationPacket::subject,
            BookNotificationPacket::new);

    @Override
    public Type<BookNotificationPacket> type() {
        return TYPE;
    }

    public static void handle(BookNotificationPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.OWClientHooks.notifyBook(packet));
    }
}
