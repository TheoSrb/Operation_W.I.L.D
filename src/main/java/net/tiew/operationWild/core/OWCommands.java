package net.tiew.operationWild.core;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.manuscript.OWManuscriptUpgrades;
import net.tiew.operationWild.networking.packets.to_client.SyncOWTeamPacket;
import net.tiew.operationWild.team.OWTeam;
import net.tiew.operationWild.team.OWTeamInvites;

import java.util.List;

public class OWCommands {

    // ── Invitations de tribu : Accepter / Refuser ──────────────────────────────
    public static class TeamInviteAcceptCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owteamaccept").executes(TeamInviteAcceptCommand::execute));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                OWTeamInvites.Invite inv = OWTeamInvites.get(player.getUUID());
                if (inv == null) {
                    reply(player, "owteams.invite.none", 0xFF9944);
                    return 1;
                }
                OWTeam team = inv.team();
                if (team.isMember(player.getUUID())) {
                    OWTeamInvites.consume(player.getUUID());
                    reply(player, "owteams.invite.already_in", 0xFF9944);
                    return 1;
                }
                if (team.getPlayerUUIDs().size() >= team.getMaxPlayers()) {
                    OWTeamInvites.consume(player.getUUID());
                    reply(player, "owteams.invite.full", 0xFF6666);
                    return 1;
                }

                team.getPlayerUUIDs().add(player.getUUID());
                team.getPlayerNames().add(player.getName().getString());
                OWTeamInvites.consume(player.getUUID());

                SyncOWTeamPacket.resyncTeam(context.getSource().getServer(), team);

                reply(player, "owteams.invite.accepted_self", 0x7ddd73, team.getTeamName());

                ServerPlayer inviter = context.getSource().getServer().getPlayerList().getPlayer(inv.inviterUUID());
                if (inviter != null) {
                    inviter.sendSystemMessage(Component.translatable("owteams.invite.accepted_inviter",
                            player.getName().getString()).setStyle(Style.EMPTY.withColor(0x7ddd73)));
                }
            } catch (Exception ignored) {}
            return 1;
        }
    }

    public static class TeamInviteDeclineCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owteamdecline").executes(TeamInviteDeclineCommand::execute));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                OWTeamInvites.Invite inv = OWTeamInvites.consume(player.getUUID());
                if (inv == null) {
                    reply(player, "owteams.invite.none", 0xFF9944);
                    return 1;
                }
                reply(player, "owteams.invite.declined_self", 0xAAAAAA);
                ServerPlayer inviter = context.getSource().getServer().getPlayerList().getPlayer(inv.inviterUUID());
                if (inviter != null) {
                    inviter.sendSystemMessage(Component.translatable("owteams.invite.declined_inviter",
                            player.getName().getString()).setStyle(Style.EMPTY.withColor(0xdd8844)));
                }
            } catch (Exception ignored) {}
            return 1;
        }
    }

    private static void reply(ServerPlayer player, String key, int color, Object... args) {
        player.sendSystemMessage(Component.translatable(key, args).setStyle(Style.EMPTY.withColor(color)));
    }

    // ── Debug : peupler sa tribu de faux membres pour tester les permissions ──
    public static class TribeTestMembersCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owtribetestmembers").executes(TribeTestMembersCommand::add));
            dispatcher.register(Commands.literal("owtriberemovetestmembers").executes(TribeTestMembersCommand::remove));
        }

        private static final String[] FAKE = { "DevAdjoint", "DevMembre1", "DevMembre2" };

        private static java.util.UUID fakeUuid(String name) {
            return java.util.UUID.nameUUIDFromBytes(("owfake:" + name).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }

        private static int add(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                net.minecraft.server.MinecraftServer server = context.getSource().getServer();
                net.tiew.operationWild.team.OWTribesSavedData data =
                        net.tiew.operationWild.team.OWTribesSavedData.get(server);
                net.tiew.operationWild.team.OWTeam team = data.findTeamByMember(player.getUUID());
                if (team == null) {
                    player.sendSystemMessage(Component.literal("Tu n'as pas de tribu (touche T pour en créer une).")
                            .setStyle(Style.EMPTY.withColor(0xFF9944)));
                    return 1;
                }
                for (int i = 0; i < FAKE.length; i++) {
                    java.util.UUID u = fakeUuid(FAKE[i]);
                    if (!team.isMember(u)) team.addPlayerMember(u, FAKE[i]);
                    team.setDeputy(u, i == 0); // le premier = chef adjoint
                    team.setPermissions(u, i == 0
                            ? net.tiew.operationWild.team.OWTribePermission.DEPUTY_DEFAULT
                            : net.tiew.operationWild.team.OWTribePermission.MEMBER_DEFAULT);
                }
                data.putTribe(team);
                net.tiew.operationWild.team.OWTribeManager.syncTribeToOnlineMembers(server, team);
                net.tiew.operationWild.team.OWTribeManager.broadcastTribeList(server);
                player.sendSystemMessage(Component.literal("3 membres de test ajoutés (1 adjoint + 2 membres).")
                        .setStyle(Style.EMPTY.withColor(0x7ddd73)));
            } catch (Exception ignored) {}
            return 1;
        }

        private static int remove(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                net.minecraft.server.MinecraftServer server = context.getSource().getServer();
                net.tiew.operationWild.team.OWTribesSavedData data =
                        net.tiew.operationWild.team.OWTribesSavedData.get(server);
                net.tiew.operationWild.team.OWTeam team = data.findTeamByMember(player.getUUID());
                if (team == null) return 1;
                for (String name : FAKE) team.removePlayerMember(fakeUuid(name));
                data.putTribe(team);
                net.tiew.operationWild.team.OWTribeManager.syncTribeToOnlineMembers(server, team);
                net.tiew.operationWild.team.OWTribeManager.broadcastTribeList(server);
                player.sendSystemMessage(Component.literal("Membres de test retirés.")
                        .setStyle(Style.EMPTY.withColor(0xAAAAAA)));
            } catch (Exception ignored) {}
            return 1;
        }
    }

    // ── Debug : réinitialiser les achats de formes de bannière ─────────────────
    public static class ResetBannerUnlocksCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owresetbannerunlocks").executes(ResetBannerUnlocksCommand::execute));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                net.tiew.operationWild.core.OWBannerUnlocks.setMask(player, 0);
                net.tiew.operationWild.core.OWBannerUnlocks.sync(player);
                player.sendSystemMessage(Component.literal("Achats de bannières réinitialisés.")
                        .setStyle(Style.EMPTY.withColor(0x7ddd73)));
            } catch (Exception ignored) {}
            return 1;
        }
    }

    // ── Invitations player-centric (refonte) : /owtribeaccept /owtribedecline ──
    public static class TribeInviteAcceptCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owtribeaccept").executes(TribeInviteAcceptCommand::execute));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                net.minecraft.server.MinecraftServer server = context.getSource().getServer();
                net.tiew.operationWild.team.OWTribeInvites.Invite inv =
                        net.tiew.operationWild.team.OWTribeInvites.get(player.getUUID());
                if (inv == null) { reply(player, "owteams.invite.none", 0xFF9944); return 1; }

                net.tiew.operationWild.team.OWTribesSavedData data =
                        net.tiew.operationWild.team.OWTribesSavedData.get(server);
                if (data.findTeamByMember(player.getUUID()) != null) {
                    net.tiew.operationWild.team.OWTribeInvites.consume(player.getUUID());
                    reply(player, "owteams.invite.already_in", 0xFF9944);
                    return 1;
                }
                OWTeam team = data.findTeamById(inv.teamId());
                if (team == null) {
                    net.tiew.operationWild.team.OWTribeInvites.consume(player.getUUID());
                    reply(player, "owteams.invite.none", 0xFF9944);
                    return 1;
                }
                if (team.getPlayerUUIDs().size() >= team.getMaxPlayers()) {
                    net.tiew.operationWild.team.OWTribeInvites.consume(player.getUUID());
                    reply(player, "owteams.invite.full", 0xFF6666);
                    return 1;
                }

                team.addPlayerMember(player.getUUID(), player.getName().getString());
                team.setPermissions(player.getUUID(), net.tiew.operationWild.team.OWTribePermission.MEMBER_DEFAULT);
                data.putTribe(team);
                net.tiew.operationWild.team.OWTribeInvites.consume(player.getUUID());

                net.tiew.operationWild.team.OWTribeManager.refreshEntitiesOfPlayer(server, player.getUUID());
                net.tiew.operationWild.team.OWTribeManager.syncTribeToOnlineMembers(server, team);
                net.tiew.operationWild.team.OWTribeManager.broadcastTribeList(server);

                reply(player, "owteams.invite.accepted_self", 0x7ddd73, team.getTeamName());
                ServerPlayer inviter = server.getPlayerList().getPlayer(inv.inviterUUID());
                if (inviter != null) {
                    net.tiew.operationWild.manuscript.OWManuscriptLedger.announceTribe(inviter, net.tiew.operationWild.manuscript.OWManuscriptNotice.MEMBER, player.getName().getString());
                    inviter.sendSystemMessage(Component.translatable("owteams.invite.accepted_inviter",
                            player.getName().getString()).setStyle(Style.EMPTY.withColor(0x7ddd73)));
                }
            } catch (Exception ignored) {}
            return 1;
        }
    }

    // ── Demandes d'adhésion (tribu publique sans entrée directe) : /owtribeapprove /owtribereject ──
    /**
     * Base commune aux deux commandes : le chef ou un adjoint traite la demande d'un joueur nommé.
     * Le demandeur doit être en ligne — on revérifie ses conditions au moment de la validation,
     * ce qui suppose de pouvoir le mesurer.
     */
    private abstract static class TribeRequestCommand {

        /** Suggère les demandeurs en attente pour la tribu du responsable qui tape la commande. */
        static SuggestionProvider<CommandSourceStack> pendingRequesters() {
            return (context, builder) -> {
                try {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    OWTeam team = net.tiew.operationWild.team.OWTribesSavedData
                            .get(context.getSource().getServer()).findTeamByMember(player.getUUID());
                    if (team != null) {
                        for (var req : net.tiew.operationWild.team.OWTribeJoinRequests.forTeam(team.getTeamId())) {
                            builder.suggest(req.requesterName());
                        }
                    }
                } catch (Exception ignored) {}
                return builder.buildFuture();
            };
        }

        /** Tribu du joueur s'il a le droit de valider (chef ou adjoint), sinon {@code null} + message. */
        static OWTeam approverTeam(ServerPlayer player, net.minecraft.server.MinecraftServer server) {
            OWTeam team = net.tiew.operationWild.team.OWTribesSavedData.get(server).findTeamByMember(player.getUUID());
            if (team == null || (!team.isChief(player.getUUID()) && !team.isDeputy(player.getUUID()))) {
                reply(player, "owteams.request.not_allowed", 0xFF9944);
                return null;
            }
            return team;
        }
    }

    public static class TribeRequestApproveCommand extends TribeRequestCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owtribeapprove")
                    .then(Commands.argument("player", StringArgumentType.word())
                            .suggests(pendingRequesters())
                            .executes(TribeRequestApproveCommand::execute)));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer approver = context.getSource().getPlayerOrException();
                net.minecraft.server.MinecraftServer server = context.getSource().getServer();
                String name = StringArgumentType.getString(context, "player");

                OWTeam team = approverTeam(approver, server);
                if (team == null) return 1;

                net.tiew.operationWild.team.OWTribeJoinRequests.Request req =
                        net.tiew.operationWild.team.OWTribeJoinRequests.findByName(team.getTeamId(), name);
                if (req == null) { reply(approver, "owteams.request.none", 0xFF9944, name); return 1; }

                net.tiew.operationWild.team.OWTribesSavedData data =
                        net.tiew.operationWild.team.OWTribesSavedData.get(server);
                if (data.findTeamByMember(req.requesterUUID()) != null) {
                    net.tiew.operationWild.team.OWTribeJoinRequests.consume(req.requesterUUID());
                    reply(approver, "owteams.invite.target_in_tribe", 0xFF9944, req.requesterName());
                    return 1;
                }
                if (team.getPlayerUUIDs().size() >= team.getMaxPlayers()) {
                    reply(approver, "owteams.invite.full", 0xFF6666);
                    return 1;
                }

                ServerPlayer requester = server.getPlayerList().getPlayer(req.requesterUUID());
                if (requester == null) { reply(approver, "owteams.request.offline", 0xFF9944, req.requesterName()); return 1; }

                // Les conditions ont pu cesser d'être remplies depuis la demande : on remesure.
                var snapshot = net.tiew.operationWild.team.OWTribeJoinCheck.snapshot(server, requester);
                if (!net.tiew.operationWild.team.OWTribeJoinCheck.meets(snapshot, team)) {
                    net.tiew.operationWild.team.OWTribeJoinRequests.consume(req.requesterUUID());
                    reply(approver, "owteams.request.no_longer_eligible", 0xFF9944, req.requesterName());
                    return 1;
                }

                team.addPlayerMember(req.requesterUUID(), req.requesterName());
                team.setPermissions(req.requesterUUID(), net.tiew.operationWild.team.OWTribePermission.MEMBER_DEFAULT);
                data.putTribe(team);
                net.tiew.operationWild.team.OWTribeJoinRequests.consume(req.requesterUUID());

                net.tiew.operationWild.team.OWTribeManager.refreshEntitiesOfPlayer(server, req.requesterUUID());
                net.tiew.operationWild.team.OWTribeManager.syncTribeToOnlineMembers(server, team);
                net.tiew.operationWild.team.OWTribeManager.broadcastTribeList(server);

                reply(approver, "owteams.request.approved_staff", 0x7ddd73, req.requesterName());
                reply(requester, "owteams.request.approved_self", 0x7ddd73, team.getTeamName());
            } catch (Exception ignored) {}
            return 1;
        }
    }

    public static class TribeRequestRejectCommand extends TribeRequestCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owtribereject")
                    .then(Commands.argument("player", StringArgumentType.word())
                            .suggests(pendingRequesters())
                            .executes(TribeRequestRejectCommand::execute)));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer approver = context.getSource().getPlayerOrException();
                net.minecraft.server.MinecraftServer server = context.getSource().getServer();
                String name = StringArgumentType.getString(context, "player");

                OWTeam team = approverTeam(approver, server);
                if (team == null) return 1;

                net.tiew.operationWild.team.OWTribeJoinRequests.Request req =
                        net.tiew.operationWild.team.OWTribeJoinRequests.findByName(team.getTeamId(), name);
                if (req == null) { reply(approver, "owteams.request.none", 0xFF9944, name); return 1; }

                net.tiew.operationWild.team.OWTribeJoinRequests.consume(req.requesterUUID());
                reply(approver, "owteams.request.rejected_staff", 0xdd8844, req.requesterName());

                ServerPlayer requester = server.getPlayerList().getPlayer(req.requesterUUID());
                if (requester != null) {
                    reply(requester, "owteams.request.rejected_self", 0xdd8844, team.getTeamName());
                }
            } catch (Exception ignored) {}
            return 1;
        }
    }

    public static class TribeInviteDeclineCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owtribedecline").executes(TribeInviteDeclineCommand::execute));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                net.tiew.operationWild.team.OWTribeInvites.Invite inv =
                        net.tiew.operationWild.team.OWTribeInvites.consume(player.getUUID());
                if (inv == null) { reply(player, "owteams.invite.none", 0xFF9944); return 1; }
                reply(player, "owteams.invite.declined_self", 0xAAAAAA);
                net.minecraft.server.MinecraftServer server = context.getSource().getServer();
                ServerPlayer inviter = server.getPlayerList().getPlayer(inv.inviterUUID());
                if (inviter != null) {
                    inviter.sendSystemMessage(Component.translatable("owteams.invite.declined_inviter",
                            player.getName().getString()).setStyle(Style.EMPTY.withColor(0xdd8844)));
                }
            } catch (Exception ignored) {}
            return 1;
        }
    }

    public static class AddExperienceCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("addexperience")
                            .then(Commands.argument("player", EntityArgument.player())
                                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                            .executes(AddExperienceCommand::execute)))
            );
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            int amount = IntegerArgumentType.getInteger(context, "amount");
            try {
                ServerPlayer player = EntityArgument.getPlayer(context, "player");
                // Monture OU compagnon d'épaule : le panda roux est passager du joueur, jamais son
                // véhicule, et le cast sur getRootVehicle() ne l'aurait de toute façon jamais atteint.
                OWEntity target = net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity
                        .resolveControlledEntity(player);
                if (target != null && target.canLevelUp()) {
                    OWEntity.addExperienceCommand(target, amount);
                    source.sendSuccess(() -> Component.translatable("addExperienceCommandWork", amount)
                            .setStyle(Style.EMPTY.withColor(0x00FF00)), false);
                } else {
                    source.sendSuccess(() -> Component.translatable("addExperienceCommandError")
                            .setStyle(Style.EMPTY.withColor(0xFF0000)), false);
                }
            } catch (Exception ignored) {
            }
            return 1;
        }
    }

    public static class SetPrestigeCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("setprestige")
                            .then(Commands.argument("player", EntityArgument.player())
                                    .then(Commands.argument("amount", IntegerArgumentType.integer(0, 999))
                                            .executes(SetPrestigeCommand::execute)))
            );
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            int amount = IntegerArgumentType.getInteger(context, "amount");
            try {
                ServerPlayer player = EntityArgument.getPlayer(context, "player");
                // "prestige" est désormais la monnaie "Pièces Sauvages" du joueur (porte-monnaie partagé).
                OWCurrency.setWildCoins(player, amount);
                OWCurrency.syncWildCoins(player);
                source.sendSuccess(() -> Component.translatable("addPrestigeCommandWork", amount)
                        .setStyle(Style.EMPTY.withColor(0x00FF00)), false);
            } catch (Exception ignored) {
            }
            return 1;
        }
    }

    // ── Admin : reposer le décor d'arène livré avec le mod ─────────────────────
    /**
     * Repose les pièces de structure de l'arène, même si le monde les a déjà.
     *
     * <p>Indispensable pour itérer : sans elle, il faudrait incrémenter la version du décor ou
     * recréer un monde à chaque retouche de la construction.</p>
     */
    public static class RebuildArenaCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owarenarebuild")
                    .requires(s -> s.hasPermission(2))
                    .executes(RebuildArenaCommand::execute));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            net.minecraft.server.level.ServerLevel arena = source.getServer()
                    .getLevel(net.tiew.operationWild.worldgen.dimension.OWDimensions.ARENA);
            if (arena == null) {
                source.sendFailure(Component.translatable("owteams.arena.rebuild.missing_dimension"));
                return 0;
            }
            net.tiew.operationWild.worldgen.dimension.OWArenaBuilder.rebuild(arena);
            source.sendSuccess(() -> Component.translatable("owteams.arena.rebuild.done")
                    .setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            return 1;
        }
    }

    // ── Admin : exporter l'arène en pièces de structure ────────────────────────
    /**
     * Enregistre l'arène du monde en cours sous forme de pièces {@code .nbt}.
     *
     * <p>Ce que permet l'export : retoucher le bâtiment à la main en créatif, puis figer le
     * résultat. Les pièces reprennent la main sur le tracé du code, donc la reconstruction
     * suivante repose la version retouchée à l'identique.</p>
     */
    public static class ExportArenaCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owarenaexport")
                    .requires(s -> s.hasPermission(2))
                    .executes(ctx -> execute(ctx, false))
                    .then(Commands.literal("terrestrial").executes(ctx -> execute(ctx, false)))
                    .then(Commands.literal("aquatic").executes(ctx -> execute(ctx, true))));
        }

        private static int execute(CommandContext<CommandSourceStack> context, boolean aquatic) {
            CommandSourceStack source = context.getSource();
            net.minecraft.server.level.ServerLevel arena = source.getServer()
                    .getLevel(net.tiew.operationWild.worldgen.dimension.OWDimensions.ARENA);
            if (arena == null) {
                source.sendFailure(Component.translatable("owteams.arena.rebuild.missing_dimension"));
                return 0;
            }
            int written = aquatic
                    ? net.tiew.operationWild.worldgen.dimension.OWArenaBuilder.exportAquatic(arena)
                    : net.tiew.operationWild.worldgen.dimension.OWArenaBuilder.export(arena);
            int total = aquatic
                    ? net.tiew.operationWild.worldgen.dimension.OWArenaBuilder.PART_COUNT_AQ
                    : net.tiew.operationWild.worldgen.dimension.OWArenaBuilder.PART_COUNT;
            if (written == 0) {
                source.sendFailure(Component.translatable("owteams.arena.export.failed"));
                return 0;
            }
            source.sendSuccess(() -> Component.translatable("owteams.arena.export.done", written, total)
                    .setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            // Chemin absolu envoyé tel quel : un chemin de fichier ne se traduit pas, et le donner
            // évite de chercher le dossier à tâtons.
            String folder = net.tiew.operationWild.worldgen.dimension.OWArenaBuilder
                    .exportFolder(arena).toAbsolutePath().toString();
            source.sendSuccess(() -> Component.literal(folder)
                    .setStyle(Style.EMPTY.withColor(0x9AA0A6)), false);
            return written;
        }
    }

    // ── Debug : supprimer TOUTES les tribus du serveur ─────────────────────────
    public static class WipeTribesCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owtribewipe")
                    .requires(s -> s.hasPermission(2))
                    .executes(WipeTribesCommand::execute));
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            try {
                net.minecraft.server.MinecraftServer server = source.getServer();
                net.tiew.operationWild.team.OWTribesSavedData data =
                        net.tiew.operationWild.team.OWTribesSavedData.get(server);
                int count = data.clearAll();
                // Chaque joueur en ligne : plus de tribu, entités détachées, liste vidée.
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    net.tiew.operationWild.team.OWTribeManager.refreshEntitiesOfPlayer(server, p.getUUID());
                    net.tiew.operationWild.team.OWTribeManager.syncPlayerTribe(server, p);
                }
                net.tiew.operationWild.team.OWTribeManager.broadcastTribeList(server);
                source.sendSuccess(() -> Component.literal(count + " tribu(s) supprimée(s).")
                        .setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            } catch (Exception ignored) {}
            return 1;
        }
    }

    // ── Admin : forcer / réinitialiser la réputation d'une tribu ────────────────
    public static class SetTribeReputationCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("owtribereputation")
                            .requires(s -> s.hasPermission(2))
                            .then(Commands.literal("set")
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                    .executes(ctx -> apply(ctx, IntegerArgumentType.getInteger(ctx, "amount"))))))
                            .then(Commands.literal("clear")
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .executes(ctx -> apply(ctx, -1))))
            );
        }

        /** {@code value >= 0} force la réputation ; {@code -1} enlève l'override (réputation recalculée). */
        private static int apply(CommandContext<CommandSourceStack> context, int value) {
            CommandSourceStack source = context.getSource();
            try {
                ServerPlayer player = EntityArgument.getPlayer(context, "player");
                net.minecraft.server.MinecraftServer server = source.getServer();
                net.tiew.operationWild.team.OWTribesSavedData data =
                        net.tiew.operationWild.team.OWTribesSavedData.get(server);
                OWTeam team = data.findTeamByMember(player.getUUID());
                if (team == null) {
                    source.sendFailure(Component.translatable("owteams.reputation.command.no_tribe", player.getName().getString()));
                    return 0;
                }
                team.setReputationOverride(value);
                data.putTribe(team);
                net.tiew.operationWild.team.OWTribeManager.syncTribeToOnlineMembers(server, team);
                net.tiew.operationWild.team.OWTribeManager.broadcastTribeList(server);

                if (value >= 0) {
                    source.sendSuccess(() -> Component.translatable("owteams.reputation.command.set",
                            team.getTeamName(), value).setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
                } else {
                    source.sendSuccess(() -> Component.translatable("owteams.reputation.command.cleared",
                            team.getTeamName()).setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
                }
            } catch (Exception ignored) {}
            return 1;
        }
    }

    // ── Admin : points de prestige d'arène d'une tribu ─────────────────────────
    /** {@code /owarenaprestige set|add <joueur> <montant>} — sert surtout à tester les coffres. */
    public static class ArenaPrestigeCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("owarenaprestige")
                            .requires(s -> s.hasPermission(2))
                            .then(Commands.literal("set")
                                    // Forme courte : sans joueur nommé, la commande s'applique à
                                    // son auteur. Le cas de loin le plus fréquent en test.
                                    .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                            .executes(ctx -> apply(ctx, null, IntegerArgumentType.getInteger(ctx, "amount"), false)))
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                    .executes(ctx -> apply(ctx, "player", IntegerArgumentType.getInteger(ctx, "amount"), false)))))
                            .then(Commands.literal("add")
                                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                            .executes(ctx -> apply(ctx, null, IntegerArgumentType.getInteger(ctx, "amount"), true)))
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                    .executes(ctx -> apply(ctx, "player", IntegerArgumentType.getInteger(ctx, "amount"), true)))))
            );
        }

        /** {@code playerArg} vaut {@code null} pour viser l'auteur de la commande. */
        private static int apply(CommandContext<CommandSourceStack> context, String playerArg,
                                 int amount, boolean add) {
            CommandSourceStack source = context.getSource();
            try {
                ServerPlayer player = playerArg != null
                        ? EntityArgument.getPlayer(context, playerArg)
                        : source.getPlayerOrException();
                net.minecraft.server.MinecraftServer server = source.getServer();
                net.tiew.operationWild.team.OWTribesSavedData data =
                        net.tiew.operationWild.team.OWTribesSavedData.get(server);
                OWTeam team = data.findTeamByMember(player.getUUID());
                if (team == null) {
                    source.sendFailure(Component.translatable("owteams.reputation.command.no_tribe", player.getName().getString()));
                    return 0;
                }
                if (add) team.addArenaPrestige(amount); else team.setArenaPrestige(amount);
                data.putTribe(team);
                net.tiew.operationWild.team.OWTribeManager.syncTribeToOnlineMembers(server, team);

                final int total = team.getArenaPrestige();
                source.sendSuccess(() -> Component.translatable("owteams.arena.command.set",
                        team.getTeamName(), total).setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            } catch (Exception ignored) {}
            return 1;
        }
    }

    // ── Test en solo : adversaire d'entraînement ───────────────────────────────
    /**
     * {@code /owarenaspar start [combattants] [terrestrial|aquatic]} ouvre un match contre une tribu
     * fictive dont le camp est déjà composé et confirmé : il ne reste qu'à choisir son équipe et
     * lancer le combat. Le terrain vaut terre ferme par défaut ; l'adversaire fictif ne fait
     * apparaître que des espèces capables de le tenir.
     * {@code /owarenaspar stop} nettoie tout (match, créatures, tribu).
     */
    public static class ArenaSparringCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("owarenaspar")
                            .requires(s -> s.hasPermission(2))
                            .then(Commands.literal("start")
                                    .executes(ctx -> start(ctx, 4, OWArena.Terrain.TERRESTRIAL))
                                    .then(Commands.argument("fighters", IntegerArgumentType.integer(1, 5))
                                            .executes(ctx -> start(ctx, IntegerArgumentType.getInteger(ctx, "fighters"),
                                                    OWArena.Terrain.TERRESTRIAL))
                                            .then(Commands.literal("terrestrial")
                                                    .executes(ctx -> start(ctx, IntegerArgumentType.getInteger(ctx, "fighters"),
                                                            OWArena.Terrain.TERRESTRIAL)))
                                            .then(Commands.literal("aquatic")
                                                    .executes(ctx -> start(ctx, IntegerArgumentType.getInteger(ctx, "fighters"),
                                                            OWArena.Terrain.AQUATIC)))))
                            .then(Commands.literal("stop").executes(ArenaSparringCommand::stop))
            );
        }

        private static int start(CommandContext<CommandSourceStack> context, int fighters,
                                 OWArena.Terrain terrain) {
            try {
                ServerPlayer player = context.getSource().getPlayerOrException();
                net.tiew.operationWild.team.OWArenaManager.startSparring(
                        context.getSource().getServer(), player, fighters, terrain);
            } catch (Exception ignored) {}
            return 1;
        }

        private static int stop(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            try {
                int removed = net.tiew.operationWild.team.OWArenaManager.stopSparring(source.getServer());
                source.sendSuccess(() -> Component.translatable("owteams.arena.spar.stopped", removed)
                        .setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            } catch (Exception ignored) {}
            return 1;
        }
    }

    public static class ForceTameCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("forcetame")
                            .then(Commands.argument("player", EntityArgument.player())
                                    .executes(ForceTameCommand::execute))
            );
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            try {
                ServerPlayer player = EntityArgument.getPlayer(context, "player");

                Vec3 eyePos = player.getEyePosition();
                Vec3 lookVec = player.getLookAngle();
                Vec3 endPos = eyePos.add(lookVec.scale(10));

                EntityHitResult hitResult = ProjectileUtil.getEntityHitResult(
                        player.level(),
                        player,
                        eyePos,
                        endPos,
                        player.getBoundingBox().expandTowards(lookVec.scale(10)).inflate(1.0),
                        entity -> !entity.isSpectator() && entity.isPickable()
                );

                if (hitResult != null && hitResult.getEntity() instanceof OWEntity owEntity && !owEntity.isTame()) {
                    double distance = player.distanceTo(owEntity);
                    if (distance <= 10) {
                        owEntity.setTame(true, player);
                        owEntity.addTamingExperience(owEntity.getTamingExperience() / 2, player);
                        source.sendSuccess(() -> Component.translatable("forceTameCommandSuccess",
                                        owEntity.getType().getDescription())
                                .setStyle(Style.EMPTY.withColor(0x00FF00)), false);
                    } else {
                        source.sendSuccess(() -> Component.translatable("forceTameCommandTooFar")
                                .setStyle(Style.EMPTY.withColor(0xFF0000)), false);
                    }
                } else {
                    source.sendSuccess(() -> Component.translatable("forceTameCommandNoTarget")
                            .setStyle(Style.EMPTY.withColor(0xFF0000)), false);
                }
            } catch (Exception ignored) {
            }
            return 1;
        }
    }

    public static class GetTamingExperienceCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("tamingexperience").executes(GetTamingExperienceCommand::execute)
            );
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            try {
                ServerPlayer player = source.getPlayerOrException();
                player.sendSystemMessage(Component.translatable(String.valueOf(OWTamingXp.getTamingXp(player))));
            } catch (Exception ignored) {
            }
            return 1;
        }
    }

    public static class SetTamingExperienceCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("owtamingexperience")
                            .requires(s -> s.hasPermission(2))
                            .then(Commands.argument("player", EntityArgument.player())
                                    .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0))
                                            .executes(SetTamingExperienceCommand::execute)))
            );
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            try {
                ServerPlayer player = EntityArgument.getPlayer(context, "player");
                double amount = DoubleArgumentType.getDouble(context, "amount");

                OWTamingXp.setTamingXp(player, amount);
                OWSaddlerUnlocks.rebuild(player);
                OWTamingXp.syncTamingXp(player);

                source.sendSuccess(() -> Component.translatable("owtamingexperience.command.set",
                                player.getName().getString(), Math.round(amount))
                        .setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            } catch (Exception ignored) {}
            return 1;
        }
    }

    public static class VehicleUpgradeCommand {
        private static final SuggestionProvider<CommandSourceStack> UPGRADES = (context, builder) ->
                SharedSuggestionProvider.suggestResource(OWManuscriptUpgrades.all().stream().map(OWManuscriptUpgrades::id), builder);

        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owvehicleupgrade")
                    .requires(source -> source.hasPermission(2))
                    .then(branch("give", true))
                    .then(branch("take", false)));
        }

        private static LiteralArgumentBuilder<CommandSourceStack> branch(String name, boolean known) {
            return Commands.literal(name).then(Commands.argument("player", EntityArgument.player())
                    .then(Commands.literal("all").executes(context -> {
                        ServerPlayer player = EntityArgument.getPlayer(context, "player");
                        OWManuscriptLedger.get(player.server).setUpgrades(player, OWManuscriptUpgrades.all(), known);
                        return confirm(context, player, known, Component.translatable("ow.manuscript.vehicle_upgrades"));
                    }))
                    .then(Commands.argument("upgrade", ResourceLocationArgument.id()).suggests(UPGRADES).executes(context -> {
                        ServerPlayer player = EntityArgument.getPlayer(context, "player");
                        ResourceLocation id = ResourceLocationArgument.getId(context, "upgrade");
                        Item upgrade = OWManuscriptUpgrades.byId(id);
                        if (upgrade == null) {
                            context.getSource().sendFailure(Component.translatable("owvehicleupgrade.command.unknown", id.toString()));
                            return 0;
                        }
                        OWManuscriptLedger ledger = OWManuscriptLedger.get(player.server);
                        if (known) ledger.discoverUpgrade(player, upgrade);
                        else ledger.setUpgrades(player, List.of(upgrade), false);
                        return confirm(context, player, known, upgrade.getDescription());
                    })));
        }

        private static int confirm(CommandContext<CommandSourceStack> context, ServerPlayer player, boolean known, Component subject) {
            context.getSource().sendSuccess(() -> Component.translatable(known ? "owvehicleupgrade.command.give" : "owvehicleupgrade.command.take",
                    player.getName(), subject).setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            return 1;
        }
    }

    public static class ManuscriptCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("owmanuscript")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands.literal("unlock")
                            .executes(context -> unlock(context, context.getSource().getPlayerOrException()))
                            .then(Commands.argument("player", EntityArgument.player())
                                    .executes(context -> unlock(context, EntityArgument.getPlayer(context, "player"))))));
        }

        private static int unlock(CommandContext<CommandSourceStack> context, ServerPlayer player) {
            OWManuscriptLedger.get(player.server).unlockAll(player);
            context.getSource().sendSuccess(() -> Component.translatable("owmanuscript.command.unlock", player.getName())
                    .setStyle(Style.EMPTY.withColor(0x7ddd73)), true);
            return 1;
        }
    }

    public static class GameRuleNoEffortCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(
                    Commands.literal("gamerule")
                            .then(Commands.literal("OWAnimalsNoEffort")
                                    .then(Commands.argument("value", BoolArgumentType.bool())
                                            .executes(GameRuleNoEffortCommand::execute))
                                    .executes(GameRuleNoEffortCommand::query))
            );
        }

        private static int execute(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            boolean value = BoolArgumentType.getBool(context, "value");
            try {
                source.getLevel().getGameRules()
                        .getRule(OWGameRules.ANIMALS_NO_EFFORT)
                        .set(value, source.getServer());
                source.sendSuccess(() -> Component.translatable("gamerule.OWAnimalsNoEffort.set", value)
                        .setStyle(Style.EMPTY.withColor(0x00FF00)), true);
            } catch (Exception ignored) {}
            return 1;
        }

        private static int query(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            try {
                boolean value = source.getLevel().getGameRules()
                        .getBoolean(OWGameRules.ANIMALS_NO_EFFORT);
                source.sendSuccess(() -> Component.translatable("gamerule.OWAnimalsNoEffort.query", value)
                        .setStyle(Style.EMPTY.withColor(0xFFFFFF)), false);
            } catch (Exception ignored) {}
            return 1;
        }
    }
}