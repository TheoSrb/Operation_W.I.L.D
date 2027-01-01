package net.tiew.operationWild.networking;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.Clear;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import net.tiew.operationWild.networking.packets.to_client.*;
import net.tiew.operationWild.networking.packets.to_server.*;

public class OWNetworkHandler {
    public static final String PROTOCOL_VERSION = "1";

    public static void register(RegisterPayloadHandlersEvent event) {
        // Populate the attack registry before any packets can be received
        if (FMLEnvironment.dist.isClient()) {
            OWAttacksHandler.registerAll();
        }

        final PayloadRegistrar registrar = event.registrar(OperationWild.MOD_ID)
                .versioned(PROTOCOL_VERSION);

        // To Server packets
        registrar.playToServer(OpenOWInventoryPacket.TYPE, OpenOWInventoryPacket.STREAM_CODEC, OpenOWInventoryPacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.KodiakForagePacket.TYPE, net.tiew.operationWild.networking.packets.to_server.KodiakForagePacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.KodiakForagePacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.SpiderCrabJumpPacket.TYPE, net.tiew.operationWild.networking.packets.to_server.SpiderCrabJumpPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.SpiderCrabJumpPacket::handle);
        registrar.playToServer(RedPandaDismountPacket.TYPE, RedPandaDismountPacket.STREAM_CODEC, RedPandaDismountPacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.ReleaseGrapplingHookPacket.TYPE, net.tiew.operationWild.networking.packets.to_server.ReleaseGrapplingHookPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.ReleaseGrapplingHookPacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.WhaleVoyagePacket.TYPE, net.tiew.operationWild.networking.packets.to_server.WhaleVoyagePacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.WhaleVoyagePacket::handle);
        registrar.playToServer(ClientPressedLeftClick.TYPE, ClientPressedLeftClick.STREAM_CODEC, ClientPressedLeftClick::handle);
        registrar.playToServer(ClientPressedRightClick.TYPE, ClientPressedRightClick.STREAM_CODEC, ClientPressedRightClick::handle);
        registrar.playToServer(LevelUpOWInventoryPacket.TYPE, LevelUpOWInventoryPacket.STREAM_CODEC, LevelUpOWInventoryPacket::handle);
        registrar.playToServer(OWRunningPacket.TYPE, OWRunningPacket.STREAM_CODEC, OWRunningPacket::handle);
        registrar.playToServer(OWSlidePacket.TYPE, OWSlidePacket.STREAM_CODEC, OWSlidePacket::handle);
        registrar.playToServer(SeaTitanArmPacket.TYPE, SeaTitanArmPacket.STREAM_CODEC, SeaTitanArmPacket::handle);
        registrar.playToServer(SeaTitanBoostPacket.TYPE, SeaTitanBoostPacket.STREAM_CODEC, SeaTitanBoostPacket::handle);
        registrar.playToServer(SeaTitanHeatPacket.TYPE, SeaTitanHeatPacket.STREAM_CODEC, SeaTitanHeatPacket::handle);
        registrar.playToServer(SeaTitanDoubleJumpPacket.TYPE, SeaTitanDoubleJumpPacket.STREAM_CODEC, SeaTitanDoubleJumpPacket::handle);
        registrar.playToServer(SubmarineAbilityPacket.TYPE, SubmarineAbilityPacket.STREAM_CODEC, SubmarineAbilityPacket::handle);
        registrar.playToServer(SubmarineCrashPacket.TYPE, SubmarineCrashPacket.STREAM_CODEC, SubmarineCrashPacket::handle);
        registrar.playToServer(OWGlidePacket.TYPE, OWGlidePacket.STREAM_CODEC, OWGlidePacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.OrangutanCanopyPacket.TYPE, net.tiew.operationWild.networking.packets.to_server.OrangutanCanopyPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.OrangutanCanopyPacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.MantisClingPacket.TYPE, net.tiew.operationWild.networking.packets.to_server.MantisClingPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.MantisClingPacket::handle);
        registrar.playToServer(OWFlightPacket.TYPE, OWFlightPacket.STREAM_CODEC, OWFlightPacket::handle);
        registrar.playToServer(OWRemotePilotMovePacket.TYPE, OWRemotePilotMovePacket.STREAM_CODEC, OWRemotePilotMovePacket::handle);
        registrar.playToServer(SaddleShieldPosePacket.TYPE, SaddleShieldPosePacket.STREAM_CODEC, SaddleShieldPosePacket::handle);
        registrar.playToServer(OWVariantsSkinsPacket.TYPE, OWVariantsSkinsPacket.STREAM_CODEC, OWVariantsSkinsPacket::handle);
        registrar.playToServer(SkinBuyingPacket.TYPE, SkinBuyingPacket.STREAM_CODEC, SkinBuyingPacket::handle);
        registrar.playToServer(ConsumeItemPacket.TYPE, ConsumeItemPacket.STREAM_CODEC, ConsumeItemPacket::handle);
        registrar.playToServer(OpenDailyQuestScreen.TYPE, OpenDailyQuestScreen.STREAM_CODEC, OpenDailyQuestScreen::handle);
        registrar.playToServer(RerollDailyQuestPacket.TYPE, RerollDailyQuestPacket.STREAM_CODEC, RerollDailyQuestPacket::handle);
        registrar.playToServer(SendUltimateCapacityPacket.TYPE, SendUltimateCapacityPacket.STREAM_CODEC, SendUltimateCapacityPacket::handle);
        registrar.playToServer(CreateNewFilePacket.TYPE, CreateNewFilePacket.STREAM_CODEC, CreateNewFilePacket::handle);
        registrar.playToServer(ManuscriptActionPacket.TYPE, ManuscriptActionPacket.STREAM_CODEC, ManuscriptActionPacket::handle);
        registrar.playToServer(OWEntityGrabManagerPacket.TYPE, OWEntityGrabManagerPacket.STREAM_CODEC, OWEntityGrabManagerPacket::handle);
        registrar.playToServer(OWCraftSaddlePacket.TYPE, OWCraftSaddlePacket.STREAM_CODEC, OWCraftSaddlePacket::handle);
        registrar.playToServer(OWNameEntityPacket.TYPE, OWNameEntityPacket.STREAM_CODEC, OWNameEntityPacket::handle);
        registrar.playToServer(OWSelectSecondaryAttackPacket.TYPE, OWSelectSecondaryAttackPacket.STREAM_CODEC, OWSelectSecondaryAttackPacket::handle);
        registrar.playToServer(OWEntityTogglePacket.TYPE, OWEntityTogglePacket.STREAM_CODEC, OWEntityTogglePacket::handle);
        registrar.playToServer(OWAttackPacket.TYPE, OWAttackPacket.STREAM_CODEC, OWAttackPacket::handle);
        registrar.playToServer(CreateOWTeamPacket.TYPE, CreateOWTeamPacket.STREAM_CODEC, CreateOWTeamPacket::handle);
        registrar.playToServer(RemoveEntityFromTeamPacket.TYPE, RemoveEntityFromTeamPacket.STREAM_CODEC, RemoveEntityFromTeamPacket::handle);
        registrar.playToServer(RemovePlayerFromTeamPacket.TYPE, RemovePlayerFromTeamPacket.STREAM_CODEC, RemovePlayerFromTeamPacket::handle);
        registrar.playToServer(InvitePlayerToTeamPacket.TYPE, InvitePlayerToTeamPacket.STREAM_CODEC, InvitePlayerToTeamPacket::handle);
        registrar.playToServer(AddEntityToTeamPacket.TYPE, AddEntityToTeamPacket.STREAM_CODEC, AddEntityToTeamPacket::handle);
        registrar.playToServer(DeleteOWTeamPacket.TYPE, DeleteOWTeamPacket.STREAM_CODEC, DeleteOWTeamPacket::handle);
        registrar.playToServer(CreateOWTeamWithParamsPacket.TYPE, CreateOWTeamWithParamsPacket.STREAM_CODEC, CreateOWTeamWithParamsPacket::handle);
        registrar.playToServer(StartRitualPacket.TYPE, StartRitualPacket.STREAM_CODEC, StartRitualPacket::handle);
        registrar.playToServer(AbandonRitualPacket.TYPE, AbandonRitualPacket.STREAM_CODEC, AbandonRitualPacket::handle);
        registrar.playToServer(OWPisteAdvancePacket.TYPE, OWPisteAdvancePacket.STREAM_CODEC, OWPisteAdvancePacket::handle);
        registrar.playToServer(ToggleWaypointPacket.TYPE, ToggleWaypointPacket.STREAM_CODEC, ToggleWaypointPacket::handle);
        registrar.playToServer(PlatformActionPacket.TYPE, PlatformActionPacket.STREAM_CODEC, PlatformActionPacket::handle);
        registrar.playToServer(PlatformStandPacket.TYPE, PlatformStandPacket.STREAM_CODEC, PlatformStandPacket::handle);

        // Tribu player-centric (refonte)
        registrar.playToServer(OpenTribeMenuPacket.TYPE, OpenTribeMenuPacket.STREAM_CODEC, OpenTribeMenuPacket::handle);
        registrar.playToServer(CreateTribePacket.TYPE, CreateTribePacket.STREAM_CODEC, CreateTribePacket::handle);
        registrar.playToServer(JoinTribePacket.TYPE, JoinTribePacket.STREAM_CODEC, JoinTribePacket::handle);
        registrar.playToServer(LeaveTribePacket.TYPE, LeaveTribePacket.STREAM_CODEC, LeaveTribePacket::handle);
        registrar.playToServer(DisbandTribePacket.TYPE, DisbandTribePacket.STREAM_CODEC, DisbandTribePacket::handle);
        registrar.playToServer(TransferChiefPacket.TYPE, TransferChiefPacket.STREAM_CODEC, TransferChiefPacket::handle);
        registrar.playToServer(UpdateTribeSettingsPacket.TYPE, UpdateTribeSettingsPacket.STREAM_CODEC, UpdateTribeSettingsPacket::handle);
        registrar.playToServer(UpdateTribeBannerPacket.TYPE, UpdateTribeBannerPacket.STREAM_CODEC, UpdateTribeBannerPacket::handle);
        registrar.playToServer(KickMemberPacket.TYPE, KickMemberPacket.STREAM_CODEC, KickMemberPacket::handle);
        registrar.playToServer(InvitePlayerToTribePacket.TYPE, InvitePlayerToTribePacket.STREAM_CODEC, InvitePlayerToTribePacket::handle);
        registrar.playToServer(SetDeputyPacket.TYPE, SetDeputyPacket.STREAM_CODEC, SetDeputyPacket::handle);
        registrar.playToServer(SetMemberPermissionPacket.TYPE, SetMemberPermissionPacket.STREAM_CODEC, SetMemberPermissionPacket::handle);
        registrar.playToServer(BuyBannerShapePacket.TYPE, BuyBannerShapePacket.STREAM_CODEC, BuyBannerShapePacket::handle);
        registrar.playToServer(BuyArenaVenuePacket.TYPE, BuyArenaVenuePacket.STREAM_CODEC, BuyArenaVenuePacket::handle);
        registrar.playToServer(EnableTribeReputationPacket.TYPE, EnableTribeReputationPacket.STREAM_CODEC, EnableTribeReputationPacket::handle);
        registrar.playToServer(AcceptArenaPacket.TYPE, AcceptArenaPacket.STREAM_CODEC, AcceptArenaPacket::handle);
        registrar.playToServer(SelectChampionPacket.TYPE, SelectChampionPacket.STREAM_CODEC, SelectChampionPacket::handle);
        registrar.playToServer(ClaimArenaChestPacket.TYPE, ClaimArenaChestPacket.STREAM_CODEC, ClaimArenaChestPacket::handle);
        registrar.playToServer(ChallengeTribePacket.TYPE, ChallengeTribePacket.STREAM_CODEC, ChallengeTribePacket::handle);
        registrar.playToServer(RespondArenaChallengePacket.TYPE, RespondArenaChallengePacket.STREAM_CODEC, RespondArenaChallengePacket::handle);
        registrar.playToServer(SelectArenaFighterPacket.TYPE, SelectArenaFighterPacket.STREAM_CODEC, SelectArenaFighterPacket::handle);
        registrar.playToServer(ConfirmArenaFightersPacket.TYPE, ConfirmArenaFightersPacket.STREAM_CODEC, ConfirmArenaFightersPacket::handle);
        registrar.playToServer(CancelArenaPacket.TYPE, CancelArenaPacket.STREAM_CODEC, CancelArenaPacket::handle);

        registrar.playToServer(StoryQuestActionPacket.TYPE, StoryQuestActionPacket.STREAM_CODEC, StoryQuestActionPacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.StoryQuestDepartPacket.TYPE, net.tiew.operationWild.networking.packets.to_server.StoryQuestDepartPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.StoryQuestDepartPacket::handle);

        // To Client packets
        registrar.playToClient(OWEntityUtilsToClient.TYPE, OWEntityUtilsToClient.STREAM_CODEC, OWEntityUtilsToClient::handle);
        registrar.playToClient(OWQuestProgressToClient.TYPE, OWQuestProgressToClient.STREAM_CODEC, OWQuestProgressToClient::handle);
        registrar.playToClient(OWPacketSendToClient.TYPE, OWPacketSendToClient.STREAM_CODEC, OWPacketSendToClient::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.OWEnergyLackToClient.TYPE, net.tiew.operationWild.networking.packets.to_client.OWEnergyLackToClient.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.OWEnergyLackToClient::handle);
        registrar.playToClient(BookNotificationPacket.TYPE, BookNotificationPacket.STREAM_CODEC, BookNotificationPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.StunSyncPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.StunSyncPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.StunSyncPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.TranceSyncPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.TranceSyncPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.TranceSyncPacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.ToucanGlidePacket.TYPE, net.tiew.operationWild.networking.packets.to_server.ToucanGlidePacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.ToucanGlidePacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.JellyfishShockPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.JellyfishShockPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.JellyfishShockPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.ElectricMaceShockPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.ElectricMaceShockPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.ElectricMaceShockPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.MoleMoundPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.MoleMoundPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.MoleMoundPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket.TYPE, net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.MoleOreSensePacket.TYPE, net.tiew.operationWild.networking.packets.to_client.MoleOreSensePacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.MoleOreSensePacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.SlothStatusPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.SlothStatusPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.SlothStatusPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.SlothDeathRewindPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.SlothDeathRewindPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.SlothDeathRewindPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.OrcaSonarChasersPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.OrcaSonarChasersPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.OrcaSonarChasersPacket::handle);
        registrar.playToServer(net.tiew.operationWild.networking.packets.to_server.SlothDeathGiveUpPacket.TYPE, net.tiew.operationWild.networking.packets.to_server.SlothDeathGiveUpPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_server.SlothDeathGiveUpPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.SlothRewindPathPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.SlothRewindPathPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.SlothRewindPathPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.KodiakFuryPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.KodiakFuryPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.KodiakFuryPacket::handle);
        registrar.playToClient(SyncKillDataPacket.TYPE, SyncKillDataPacket.STREAM_CODEC, SyncKillDataPacket::handle);
        registrar.playToClient(OWFoodPacketClient.TYPE, OWFoodPacketClient.STREAM_CODEC, OWFoodPacketClient::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.TarantulaCocoonPacket.TYPE,
                net.tiew.operationWild.networking.packets.to_client.TarantulaCocoonPacket.STREAM_CODEC,
                net.tiew.operationWild.networking.packets.to_client.TarantulaCocoonPacket::handle);
        registrar.playToClient(SyncPickedNotesPacket.TYPE, SyncPickedNotesPacket.STREAM_CODEC, SyncPickedNotesPacket::handle);
        registrar.playToClient(SyncManuscriptPacket.TYPE, SyncManuscriptPacket.STREAM_CODEC, SyncManuscriptPacket::handle);
        registrar.playToClient(OpenChooseNameScreen.TYPE, OpenChooseNameScreen.STREAM_CODEC, (packet, context) -> OpenChooseNameScreenHandler.handle(packet, context));
        registrar.playToClient(TigerLeapStatePacket.TYPE, TigerLeapStatePacket.STREAM_CODEC, TigerLeapStatePacket::handle);
        registrar.playToClient(OWAttackRejectedPacket.TYPE, OWAttackRejectedPacket.STREAM_CODEC, OWAttackRejectedPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.WhaleChartPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.WhaleChartPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.WhaleChartPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.WhaleChartCellsPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.WhaleChartCellsPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.WhaleChartCellsPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.RiderLaunchPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.RiderLaunchPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.RiderLaunchPacket::handle);
        registrar.playToClient(HeartShotPacket.TYPE, HeartShotPacket.STREAM_CODEC, HeartShotPacket::handle);
        registrar.playToClient(RemotePilotPacket.TYPE, RemotePilotPacket.STREAM_CODEC, RemotePilotPacket::handle);
        registrar.playToClient(ElephantFootstepPacket.TYPE, ElephantFootstepPacket.STREAM_CODEC, ElephantFootstepPacket::handle);
        registrar.playToClient(VerticalHopPacket.TYPE, VerticalHopPacket.STREAM_CODEC, VerticalHopPacket::handle);
        registrar.playToClient(HippopotamusCrushPacket.TYPE, HippopotamusCrushPacket.STREAM_CODEC, HippopotamusCrushPacket::handle);
        registrar.playToClient(WalrusBlubberPacket.TYPE, WalrusBlubberPacket.STREAM_CODEC, WalrusBlubberPacket::handle);
        registrar.playToClient(FeedingPacket.TYPE, FeedingPacket.STREAM_CODEC, FeedingPacket::handle);
        registrar.playToClient(SyncOWTeamPacket.TYPE, SyncOWTeamPacket.STREAM_CODEC, SyncOWTeamPacket::handle);
        registrar.playToClient(ClearOWTeamPacket.TYPE, ClearOWTeamPacket.STREAM_CODEC, ClearOWTeamPacket::handle);
        registrar.playToClient(OWEntityAlreadyInTeamPacket.TYPE, OWEntityAlreadyInTeamPacket.STREAM_CODEC, OWEntityAlreadyInTeamPacket::handle);
        registrar.playToClient(MessageHurtMultipart.TYPE, MessageHurtMultipart.STREAM_CODEC, MessageHurtMultipart::handle);
        registrar.playToClient(RitualSyncPacket.TYPE, RitualSyncPacket.STREAM_CODEC, RitualSyncPacket::handle);
        registrar.playToClient(RitualStartResultPacket.TYPE, RitualStartResultPacket.STREAM_CODEC, RitualStartResultPacket::handle);
        registrar.playToClient(OWLevelUpPacket.TYPE, OWLevelUpPacket.STREAM_CODEC, OWLevelUpPacket::handle);
        registrar.playToClient(OWCoinsSyncPacket.TYPE, OWCoinsSyncPacket.STREAM_CODEC, OWCoinsSyncPacket::handle);
        registrar.playToClient(OWTamingXpSyncPacket.TYPE, OWTamingXpSyncPacket.STREAM_CODEC, OWTamingXpSyncPacket::handle);
        registrar.playToClient(OWXpGainPacket.TYPE, OWXpGainPacket.STREAM_CODEC, OWXpGainPacket::handle);
        registrar.playToClient(OWIndicationPacket.TYPE, OWIndicationPacket.STREAM_CODEC, OWIndicationPacket::handle);
        registrar.playToClient(SyncWaypointsPacket.TYPE, SyncWaypointsPacket.STREAM_CODEC, SyncWaypointsPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.ChameleonBalmSyncPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.ChameleonBalmSyncPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.ChameleonBalmSyncPacket::handle);
        registrar.playToServer(CinematicStatePacket.TYPE, CinematicStatePacket.STREAM_CODEC, CinematicStatePacket::handle);
        registrar.playToClient(PlayCinematicPacket.TYPE, PlayCinematicPacket.STREAM_CODEC, PlayCinematicPacket::handle);
        registrar.playToClient(StopCinematicPacket.TYPE, StopCinematicPacket.STREAM_CODEC, StopCinematicPacket::handle);
        registrar.playToClient(PlatformSyncPacket.TYPE, PlatformSyncPacket.STREAM_CODEC, PlatformSyncPacket::handle);
        registrar.playToClient(PlatformOccupantsPacket.TYPE, PlatformOccupantsPacket.STREAM_CODEC, PlatformOccupantsPacket::handle);

        // Tribu player-centric (refonte)
        registrar.playToClient(SyncPlayerTribePacket.TYPE, SyncPlayerTribePacket.STREAM_CODEC, SyncPlayerTribePacket::handle);
        registrar.playToClient(SyncTribeListPacket.TYPE, SyncTribeListPacket.STREAM_CODEC, SyncTribeListPacket::handle);
        registrar.playToClient(SyncBannerUnlocksPacket.TYPE, SyncBannerUnlocksPacket.STREAM_CODEC, SyncBannerUnlocksPacket::handle);
        registrar.playToClient(SyncArenaVenueUnlocksPacket.TYPE, SyncArenaVenueUnlocksPacket.STREAM_CODEC, SyncArenaVenueUnlocksPacket::handle);
        registrar.playToClient(ArenaChestRewardPacket.TYPE, ArenaChestRewardPacket.STREAM_CODEC, ArenaChestRewardPacket::handle);
        registrar.playToClient(SyncArenaStatePacket.TYPE, SyncArenaStatePacket.STREAM_CODEC, SyncArenaStatePacket::handle);
        registrar.playToClient(SyncChampionsPacket.TYPE, SyncChampionsPacket.STREAM_CODEC, SyncChampionsPacket::handle);
        registrar.playToClient(ArenaClashPacket.TYPE, ArenaClashPacket.STREAM_CODEC, ArenaClashPacket::handle);
        registrar.playToClient(ArenaVictoryPacket.TYPE, ArenaVictoryPacket.STREAM_CODEC, ArenaVictoryPacket::handle);
        registrar.playToClient(SyncStoryQuestsPacket.TYPE, SyncStoryQuestsPacket.STREAM_CODEC, SyncStoryQuestsPacket::handle);
        registrar.playToClient(net.tiew.operationWild.networking.packets.to_client.SyncExpeditionCrewPacket.TYPE, net.tiew.operationWild.networking.packets.to_client.SyncExpeditionCrewPacket.STREAM_CODEC, net.tiew.operationWild.networking.packets.to_client.SyncExpeditionCrewPacket::handle);
        registrar.playToClient(StoryShakePacket.TYPE, StoryShakePacket.STREAM_CODEC, StoryShakePacket::handle);
        registrar.playToClient(StoryTumblePacket.TYPE, StoryTumblePacket.STREAM_CODEC, StoryTumblePacket::handle);
        registrar.playToClient(StoryDialoguePacket.TYPE, StoryDialoguePacket.STREAM_CODEC, StoryDialoguePacket::handle);
        registrar.playToServer(StoryDialogueHeardPacket.TYPE, StoryDialogueHeardPacket.STREAM_CODEC, StoryDialogueHeardPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload packet) {
        PacketDistributor.sendToServer(packet);
    }

    public static void sendToClient(CustomPacketPayload packet, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void sendToAllClients(CustomPacketPayload packet, net.minecraft.server.level.ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            PacketDistributor.sendToPlayer(player, packet);
        }
    }
}