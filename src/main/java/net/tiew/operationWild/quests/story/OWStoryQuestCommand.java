package net.tiew.operationWild.quests.story;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

public final class OWStoryQuestCommand {

    private OWStoryQuestCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("owquest")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("advance").executes(context -> advance(context.getSource())))
                .then(Commands.literal("reset").executes(context -> reset(context.getSource())))
                .then(Commands.literal("complete")
                        .then(Commands.argument("quest", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(OWStoryQuest.values()).map(OWStoryQuest::getSerializedName), builder))
                                .executes(context -> complete(context.getSource(), StringArgumentType.getString(context, "quest"))))));
    }

    private static int advance(CommandSourceStack source) throws CommandSyntaxException {
        if (OWExpeditionManager.advance(source.getPlayerOrException())) return 1;
        source.sendFailure(Component.translatable("owquests.command.not_inside"));
        return 0;
    }

    private static int reset(CommandSourceStack source) throws CommandSyntaxException {
        OWExpeditionManager.reset(source.getPlayerOrException());
        source.sendSuccess(() -> Component.translatable("owquests.command.reset"), true);
        return 1;
    }

    private static int complete(CommandSourceStack source, String id) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        for (OWStoryQuest quest : OWStoryQuest.values()) {
            if (!quest.getSerializedName().equals(id)) continue;
            OWExpeditionManager.complete(player, quest);
            source.sendSuccess(() -> Component.translatable("owquests.command.completed", quest.title()), true);
            return 1;
        }
        source.sendFailure(Component.translatable("owquests.command.unknown", id));
        return 0;
    }
}
