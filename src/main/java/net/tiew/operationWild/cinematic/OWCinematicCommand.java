package net.tiew.operationWild.cinematic;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.List;

public final class OWCinematicCommand {

    private OWCinematicCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("owcinematic").requires(source -> source.hasPermission(2))
                .then(Commands.literal("play").then(Commands.argument("name", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(OWCinematics.names(), builder))
                        .executes(context -> play(context, List.of(context.getSource().getPlayerOrException()), null))
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(context -> play(context, EntityArgument.getPlayers(context, "players"), null))
                                .then(Commands.literal("around").then(Commands.argument("center", EntityArgument.entity())
                                        .executes(context -> play(context, EntityArgument.getPlayers(context, "players"), EntityArgument.getEntity(context, "center"))))))))
                .then(Commands.literal("stop")
                        .executes(context -> stop(context, List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(context -> stop(context, EntityArgument.getPlayers(context, "players"))))));
    }

    private static int play(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players, Entity center) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        OWCinematic cinematic = OWCinematics.get(name);
        if (cinematic == null) {
            context.getSource().sendFailure(Component.literal("Cinématique inconnue : " + name));
            return 0;
        }
        for (ServerPlayer player : players) {
            if (center == null) OWCinematics.play(player, cinematic);
            else OWCinematics.playAround(player, cinematic, center);
        }
        return players.size();
    }

    private static int stop(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players) {
        players.forEach(OWCinematics::stop);
        return players.size();
    }
}
