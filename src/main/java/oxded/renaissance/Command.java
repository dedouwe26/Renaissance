package oxded.renaissance;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

public final class Command {
    private static LiteralArgumentBuilder<CommandSourceStack> arguments = Commands.literal(Renaissance.MOD_ID)
            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
            .then(Commands.literal("enterlimbo")
                    .then(Commands.argument("player", StringArgumentType.string())
                            .suggests(new PlayerSuggestionProvider())
                            .executes(Command::enterLimbo)))
            .then(Commands.literal("exitlimbo")
                    .then(Commands.argument("player", StringArgumentType.string())
                            .suggests(new PlayerSuggestionProvider())
                            .executes(Command::exitLimbo)))
            .then(Commands.literal("banish")
                    .then(Commands.argument("player", StringArgumentType.string())
                            .suggests(new PlayerSuggestionProvider())
                            .executes(Command::banish)))
            .then(Commands.literal("revive")
                    .then(Commands.argument("player", StringArgumentType.string())
                            .suggests(new PlayerSuggestionProvider())
                            .executes(Command::revive)))
            .then(Commands.literal("view")
                    .then(Commands.argument("player", StringArgumentType.string())
                            .suggests(new PlayerSuggestionProvider())
                            .executes(Command::view)))
            .then(Commands.literal("set")
                    .then(Commands.argument("player", StringArgumentType.string())
                            .suggests(new PlayerSuggestionProvider())
                            .then(Commands.argument("amount", IntegerArgumentType.integer(-1, Config.MAX_LIVES))
                                    .executes(Command::set))));

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(arguments);
        });
    }

    private static ServerPlayer getPlayer(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "player");
        return context.getSource().getServer().getPlayerList().getPlayer(name);
    }

    private static int enterLimbo(CommandContext<CommandSourceStack> context) {
        var player = getPlayer(context);

        context.getSource().sendSuccess(() -> Component.literal("Pushing ").append(player.getName()).append(" into limbo."), false);
        LimboSystem.enter(player);

        return SINGLE_SUCCESS;
    }
    private static int exitLimbo(CommandContext<CommandSourceStack> context) {
        var player = getPlayer(context);

        context.getSource().sendSuccess(() -> Component.literal("Pulling ").append(player.getName()).append(" out of limbo."), false);
        LimboSystem.exit(player);

        return SINGLE_SUCCESS;
    }
    private static int banish(CommandContext<CommandSourceStack> context) {
        var player = getPlayer(context);

        context.getSource().sendSuccess(() -> Component.literal("Banishing ").append(player.getName()).append("."), false);
        LiveSystem.banish(player, false);

        return SINGLE_SUCCESS;
    }
    private static int revive(CommandContext<CommandSourceStack> context) {
        var player = getPlayer(context);
        var requester = context.getSource().getPlayer();
        if (requester == null) return -1;
        context.getSource().sendSuccess(() -> Component.literal("Reviving ").append(player.getName()).append("."), false);
        LiveSystem.revive(requester, player, context.getSource().getLevel(), requester.blockPosition(), requester.yHeadRot);

        return SINGLE_SUCCESS;
    }
    private static int view(CommandContext<CommandSourceStack> context) {
        var player = getPlayer(context);

        int lives = LiveSystem.getLives(player);
        context.getSource().sendSuccess(() -> Component.empty().append(player.getName()).append(String.format(" has %d lives.", lives)), false);

        return SINGLE_SUCCESS;
    }
    private static int set(CommandContext<CommandSourceStack> context) {
        var player = getPlayer(context);
        int amount = IntegerArgumentType.getInteger(context, "amount");

        context.getSource().sendSuccess(() -> Component.literal("Setting lives for ").append(player.getName()).append(String.format(" to %d.", amount)), false);
        LiveSystem.setLives(player, amount);

        return SINGLE_SUCCESS;
    }

    public static class PlayerSuggestionProvider implements SuggestionProvider<CommandSourceStack> {
        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
            CommandSourceStack source = context.getSource();

            Collection<String> playerNames = source.getOnlinePlayerNames();

            for (String playerName : playerNames) {
                builder.suggest(playerName);
            }

            return builder.buildFuture();
        }
    }
}
