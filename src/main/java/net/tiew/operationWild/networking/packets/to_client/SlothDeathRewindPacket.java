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

public record SlothDeathRewindPacket(int ticks, Component message) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SlothDeathRewindPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_death_rewind"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SlothDeathRewindPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SlothDeathRewindPacket::ticks,
                    ComponentSerialization.TRUSTED_STREAM_CODEC, SlothDeathRewindPacket::message,
                    SlothDeathRewindPacket::new
            );

    @Override
    public CustomPacketPayload.Type<SlothDeathRewindPacket> type() {
        return TYPE;
    }

    public static void handle(SlothDeathRewindPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.screen.player.SlothDeathRewindScreen.receive(packet.ticks(), packet.message()));
    }
}
