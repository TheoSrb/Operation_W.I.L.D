package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;

public record ClientPressedLeftClick(boolean isScreenOpen) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClientPressedLeftClick> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "client_pressed_left_click"));

    public static final StreamCodec<FriendlyByteBuf, ClientPressedLeftClick> STREAM_CODEC =
            StreamCodec.composite(
                    StreamCodec.of(
                            (buf, value) -> buf.writeBoolean(value),
                            buf -> buf.readBoolean()
                    ),
                    ClientPressedLeftClick::isScreenOpen,
                    ClientPressedLeftClick::new
            );

    @Override
    public CustomPacketPayload.Type<ClientPressedLeftClick> type() {
        return TYPE;
    }

    public static boolean $$0 = true;


    public static void handle(ClientPressedLeftClick packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                net.tiew.operationWild.entity.animals.flying.VultureEntity piloted = net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(player);
                Entity entity = piloted != null ? piloted : player.getRootVehicle();

                if (entity instanceof OWEntity owEntity && !owEntity.hasEffect(OWEffects.FEAR_EFFECT.getDelegate()) && !owEntity.hasEffect(OWEffects.FRACTURE.getDelegate())) {
                    float vitalEnergyPercent = (float) (owEntity.getVitalEnergy() / owEntity.getVitalEnergyCapacity());

                    if (piloted == null && entity.getPassengers().indexOf(player) != 0 && !(entity instanceof CrocodileEntity)) return;
                    if (!owEntity.canPilotAttacks(player)) return;
                    if (net.tiew.operationWild.entity.misc.SlothStatus.isOutOfTime(owEntity) || net.tiew.operationWild.entity.misc.SlothStatus.isOutOfTime(player)) return;

                    if (owEntity.hasReachedAttackEnergyLimit() && vitalEnergyPercent <= 0.8f) {
                        owEntity.setHasReachedAttackEnergyLimit(false);
                    }

                    if (vitalEnergyPercent >= 1.0f) {
                        owEntity.setHasReachedAttackEnergyLimit(true);
                        if (owEntity.showTiredMessage) {
                            OWUtils.showMessage(player, Component.translatable("tooltip.entityIsTired",
                                            entity.getType().getDescription()),
                                    0xd2c7e8, false);
                            owEntity.showTiredMessage = false;
                        }
                        return;
                    }

                    if (entity.getRandom().nextInt(3) == 0) {
                        owEntity.showTiredMessage = true;
                    }

                    if (owEntity instanceof TigerEntity tiger && tiger.isPlayerGrab) {
                        tiger.playerGrabPunch();
                        return;
                    }

                    // Orque : gueule pleine, on ne mord pas. Le refus vit aussi dans setCombo, mais
                    // on sort d'ici avant de facturer les 5 points d'énergie vitale du coup.
                    if (owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.OrcaEntity orca
                            && orca.hasSwallowed()) {
                        return;
                    }

                    if (!owEntity.canStartCombo()) return;

                    if (!owEntity.isCombo() && owEntity.getVitalEnergy() <= (owEntity.getVitalEnergyCapacity() - 5) && !packet.isScreenOpen()) {
                        boolean keepCharge = owEntity.keepsAccelerationDuringCombo();
                        owEntity.setCombo(true, 1);
                        owEntity.setVitalEnergy(owEntity.getVitalEnergy() + 5);
                        if (!keepCharge) owEntity.setAcceleration(0);
                    } else if (owEntity.isPauseCombo() && owEntity.getVitalEnergy() <= (owEntity.getVitalEnergyCapacity() - 5)) {
                        owEntity.playerContinueCombo = true;
                        owEntity.setVitalEnergy(owEntity.getVitalEnergy() + 5);
                    } else if (owEntity.isCombo() && !owEntity.isPauseCombo()) {
                        owEntity.bufferComboClick();
                    }
                }
            }
        });
    }
}